package com.example.onebancrestaurant.domain.model

data class LastOrder(
    val items: List<OrderItem>,
    val totalAmount: Double,
    val txnId: String,
    val timestamp: String
)
