package com.example.onebancrestaurant.domain.model

data class OrderItem(
    val id: String,
    val name: String,
    val price: String,
    val quantity: Int,
    val cuisineId: String,
    val image_url: String
)
