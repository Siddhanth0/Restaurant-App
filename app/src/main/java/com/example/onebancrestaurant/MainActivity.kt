package com.example.onebancrestaurant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.onebancrestaurant.data.model.Cuisine
import com.example.onebancrestaurant.presentation.ui.CartScreen
import com.example.onebancrestaurant.presentation.ui.CuisineDetailScreen
import com.example.onebancrestaurant.presentation.ui.HomeScreen
import com.example.onebancrestaurant.presentation.viewmodel.CuisineDetailViewModel
import com.example.onebancrestaurant.ui.theme.OneBancRestaurantTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OneBancRestaurantTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val viewModel: CuisineDetailViewModel = hiltViewModel()
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                onCuisineClick = { cuisine ->
                                    navController.currentBackStackEntry
                                        ?.savedStateHandle
                                        ?.set("cuisine", cuisine)
                                    navController.navigate("cuisine")
                                },
                                onCartClick = {
                                    navController.navigate("cart")
                                }
                            )
                        }

                        composable("cart") {
                            CartScreen(
                                navController = navController,
                                onBackClick = { navController.popBackStack() },
                                onPlaceOrder = { viewModel.makePayment() },
                                viewModel = viewModel
                            )
                        }

                        composable("cuisine") {
                            val cuisine =
                                navController.previousBackStackEntry
                                    ?.savedStateHandle
                                    ?.get<Cuisine>("cuisine")

                            cuisine?.let {
                                CuisineDetailScreen(
                                    cuisine = it,
                                    onBackClick = { navController.popBackStack() },
                                    onCartClick = { navController.navigate("cart") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
