package com.example.onebancrestaurant.presentation.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.onebancrestaurant.core.util.Resource
import com.example.onebancrestaurant.domain.mapper.toMenuItem
import com.example.onebancrestaurant.domain.model.OrderItem
import com.example.onebancrestaurant.presentation.viewmodel.CuisineDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    navController: NavController,
    onBackClick: () -> Unit,
    onPlaceOrder: () -> Unit = {},
    viewModel: CuisineDetailViewModel
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val context = LocalContext.current
    val paymentState by viewModel.paymentState.collectAsState()
    val netTotal = cartItems.sumOf { it.price.toDouble() * it.quantity }
    val cgst = netTotal * 0.025
    val sgst = netTotal * 0.025
    val grandTotal = netTotal + cgst + sgst

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Cart") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (cartItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Your cart is empty.")
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(cartItems) { item ->
                        CartItemCard(
                            item = item,
                            onAdd = { viewModel.addToCart(item.toMenuItem()) },
                            onRemove = { viewModel.removeFromCart(item.toMenuItem()) }
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                PriceRow(label = "Net Total", amount = netTotal)
                PriceRow(label = "CGST (2.5%)", amount = cgst)
                PriceRow(label = "SGST (2.5%)", amount = sgst)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                PriceRow(label = "Grand Total", amount = grandTotal, bold = true)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onPlaceOrder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("Place Order")
            }
        }
    }
    LaunchedEffect(paymentState) {
        when (val state = paymentState) {
            is Resource.Success -> {
                val ref = state.data?.txn_ref_no ?: "N/A"
                Toast.makeText(
                    context,
                    "Order Placed! Ref: $ref",
                    Toast.LENGTH_LONG
                ).show()

                viewModel.resetPaymentState()

                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set("order_placed", true)

                navController.popBackStack()
            }

            is Resource.Error -> {
                Toast.makeText(context, "Payment failed: ${state.message}", Toast.LENGTH_SHORT)
                    .show()
            }

            else -> {}
        }
    }
}


@Composable
fun CartItemCard(
    item: OrderItem,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(item.image_url),
                contentDescription = item.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = "₹${item.price}", fontSize = 14.sp)

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onRemove, enabled = item.quantity > 0) {
                        if (item.quantity > 1) {
                            Text(text = "-", fontSize = 22.sp)
                        } else {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Remove",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(text = item.quantity.toString(), fontSize = 22.sp)

                    IconButton(onClick = onAdd) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PriceRow(label: String, amount: Double, bold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = "₹%.2f".format(amount),
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
    }
}
