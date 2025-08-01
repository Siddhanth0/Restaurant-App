package com.example.onebancrestaurant.presentation.ui


import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.example.onebancrestaurant.R
import com.example.onebancrestaurant.core.util.Resource
import com.example.onebancrestaurant.data.model.Cuisine
import com.example.onebancrestaurant.data.model.MenuItem
import com.example.onebancrestaurant.domain.model.OrderItem
import com.example.onebancrestaurant.presentation.viewmodel.CuisineDetailViewModel
import com.example.onebancrestaurant.presentation.viewmodel.HomeViewModel
import com.example.onebancrestaurant.ui.theme.Orange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onCuisineClick: (Cuisine) -> Unit,
    onCartClick: () -> Unit
) {
    val state by viewModel.homeState.collectAsState()
    val cuisineViewModel: CuisineDetailViewModel = hiltViewModel()
    val cartItems by cuisineViewModel.cartItems.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchAllOrders()
    }

    when (state) {
        is Resource.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is Resource.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val errorMessage = (state as Resource.Error).message ?: "Something went wrong"
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = errorMessage,
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.loadHomeScreen() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Retry")
                    }
                }
            }
        }

        is Resource.Success -> {
            val cuisines = (state as Resource.Success).data.cuisines
            val topDishes = cuisines.flatMap { it.items }.sortedByDescending { it.rating }.take(3)
            val listState = rememberLazyListState(initialFirstVisibleItemIndex = cuisines.size)
            val fling =
                rememberSnapFlingBehavior(snapLayoutInfoProvider = SnapLayoutInfoProvider(listState))
            val context = LocalContext.current
            val language = viewModel.language
            var showDialog by remember { mutableStateOf(false) }
            var selectedLanguage by remember { mutableStateOf(language.value) }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 16.dp)
            ) {
                TopAppBar(
                    title = { Text("Home") },
                    actions = {
                        IconButton(onClick = { showDialog = true }) {
                            Icon(
                                painter = painterResource(R.drawable.language),
                                modifier = Modifier.size(24.dp),
                                contentDescription = "Toggle Language"
                            )
                        }
                        IconButton(onClick = onCartClick) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (showDialog) {
                    AlertDialog(
                        onDismissRequest = { showDialog = false },
                        title = { Text("Select Language") },
                        text = {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        selectedLanguage = "English"
                                    }
                                ) {
                                    RadioButton(
                                        selected = selectedLanguage == "English",
                                        onClick = { selectedLanguage = "English" }
                                    )
                                    Text("English")
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        selectedLanguage = "Hindi"
                                    }
                                ) {
                                    RadioButton(
                                        selected = selectedLanguage == "Hindi",
                                        onClick = { selectedLanguage = "Hindi" }
                                    )
                                    Text("Hindi")
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.setLanguage(selectedLanguage)
                                showDialog = false
                                Toast.makeText(
                                    context,
                                    "Language changed to $selectedLanguage",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }) {
                                Text("Apply", color = MaterialTheme.colorScheme.onBackground)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDialog = false }) {
                                Text("Cancel", color = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    item {
                        LazyRow(
                            state = listState,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            flingBehavior = fling,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        ) {
                            items(
                                count = if (cuisines.isNotEmpty()) Int.MAX_VALUE else 0
                            ) { index ->
                                val cuisine = cuisines[index % cuisines.size]
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .height(220.dp)
                                ) {
                                    Box(Modifier.fillMaxSize()) {
                                        Image(
                                            painter = rememberAsyncImagePainter(cuisine.cuisine_image_url),
                                            contentDescription = cuisine.cuisine_name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clickable { onCuisineClick(cuisine) }
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    brush = Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color.Transparent,
                                                            Color.Black.copy(alpha = 0.6f)
                                                        ),
                                                        startY = 300f,
                                                    )
                                                )
                                        )
                                        Text(
                                            text = cuisine.cuisine_name,
                                            color = Color.White,
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(8.dp),
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    item {
                        Text(
                            text = "Top Dishes",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(topDishes.size) { index ->
                        val dish = topDishes[index]
                        val quantity = cartItems.find { it.id == dish.id }?.quantity ?: 0

                        DishTile(
                            item = dish,
                            quantityInCart = quantity,
                            onAddToCart = {
                                cuisineViewModel.addToCart(dish)
                            },
                            onIncrease = {
                                cuisineViewModel.addToCart(dish)
                            },
                            onDecrease = {
                                cuisineViewModel.removeFromCart(dish)
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Previous Order",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        val allOrders = viewModel.allOrders.collectAsState().value

                        if (allOrders.isNotEmpty()) {
                            allOrders.forEach { order ->
                                PreviousOrderCard(
                                    dateTime = order.timestamp,
                                    txnId = order.txnId,
                                    totalAmount = order.totalAmount,
                                    orderItems = order.items
                                )
                            }
                        } else {
                            Text("No previous orders.")
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun PreviousOrderCard(
    dateTime: String,
    txnId: String,
    totalAmount: Double,
    orderItems: List<OrderItem>,
) {
    var showDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        dateTime,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "Order ID: ",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text("#${txnId.take(20)}", fontWeight = FontWeight.SemiBold)
                }
                Column {
                    Text("₹${String.format("%.2f", totalAmount)}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = { showDialog = true }) {
                        Text("View order", color = Orange)
                    }
                }
            }

        }
    }

    if (showDialog) {
        OrderDialog(
            onDismiss = { showDialog = false },
            orderItems = orderItems
        )
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun OrderDialog(
    onDismiss: () -> Unit,
    orderItems: List<OrderItem>
) {
    val subtotal = remember(orderItems) {
        orderItems.sumOf { it.price.toDoubleOrNull()?.times(it.quantity) ?: 0.0 }
    }
    val cgst = subtotal * 0.025
    val sgst = subtotal * 0.025
    val total = subtotal + cgst + sgst
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.onBackground)
            }
        },
        title = {
            Text("Order Details")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .verticalScroll(scrollState)
            ) {
                orderItems.forEach { item ->
                    val price = item.price.toDoubleOrNull() ?: 0.0
                    val totalPerItem = price * item.quantity

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${item.name} x ${item.quantity}")
                        Text("₹${String.format("%.2f", totalPerItem)}")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()

                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("Subtotal")
                    Text("₹${String.format("%.2f", subtotal)}")
                }
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("CGST (2.5%)")
                    Text("₹${String.format("%.2f", cgst)}")
                }
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("SGST (2.5%)")
                    Text("₹${String.format("%.2f", sgst)}")
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("Total", fontWeight = FontWeight.Bold)
                    Text("₹${String.format("%.2f", total)}", fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

@Composable
fun DishTile(
    item: MenuItem,
    quantityInCart: Int,
    onAddToCart: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .height(120.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(item.image_url),
                contentDescription = item.name,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(text = item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = "₹${item.price}", fontSize = 14.sp)
                Text(text = "⭐ ${item.rating}", fontSize = 12.sp)
            }

            if (quantityInCart > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { onDecrease() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (quantityInCart > 1) {
                            Text(
                                text = "-",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Remove",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = quantityInCart.toString(),
                        fontSize = 22.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { onIncrease() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Button(
                    onClick = onIncrease,
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Text("Add", fontSize = 12.sp)
                }
            }
        }
    }
}