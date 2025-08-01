package com.example.onebancrestaurant.presentation.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.example.onebancrestaurant.data.model.Cuisine
import com.example.onebancrestaurant.data.model.MenuItem
import com.example.onebancrestaurant.presentation.viewmodel.CuisineDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuisineDetailScreen(
    cuisine: Cuisine,
    onBackClick: () -> Unit,
    onCartClick: () -> Unit,
    viewModel: CuisineDetailViewModel = hiltViewModel()
) {
    val cartItems by viewModel.cartItems.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(cuisine.cuisine_name) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onCartClick) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            items(cuisine.items) { item ->
                val quantity = cartItems.find { it.id == item.id }?.quantity ?: 0
                DishCard(
                    item = item,
                    quantity = quantity,
                    onAdd = { viewModel.addToCart(item) },
                    onRemove = { viewModel.removeFromCart(item) },
                    viewModel
                )
            }
        }
    }
}

@Composable
fun DishCard(
    item: MenuItem,
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    viewModel: CuisineDetailViewModel
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Price at start
                        Text(
                            text = "₹${item.price}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )

                        // Quantity Controls at end
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (quantity > 1) {
                                Text(
                                    text = "-",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp)
                                        .clickable { onRemove() }
                                )
                            } else if (quantity == 1) {
                                IconButton(onClick = onRemove) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        modifier = Modifier.size(16.dp),
                                        contentDescription = "Delete"
                                    )
                                }
                            }

                            Text(
                                text = "$quantity",
                                fontSize = 16.sp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Text(
                                text = "+",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .clickable { onAdd() }
                            )
                        }
                    }
                    val context = LocalContext.current
                    // Add to Cart Button (always visible)
                    Text(
                        text = "Add to Cart",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(top = 8.dp)
                            .clickable {
                                viewModel.addNewItemOnce(
                                    item = item,
                                    onAlreadyInCart = {
                                        Toast.makeText(
                                            context,
                                            "Item already in cart",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onAdded = {
                                        Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT)
                                            .show()
                                    }
                                )
                            }
                    )
                }
            }
        }
    }
}