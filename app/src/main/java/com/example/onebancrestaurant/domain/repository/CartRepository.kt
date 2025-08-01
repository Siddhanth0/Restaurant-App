package com.example.onebancrestaurant.domain.repository

import com.example.onebancrestaurant.data.local.OrderEntity
import com.example.onebancrestaurant.domain.model.OrderItem
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    suspend fun addToCart(order: OrderItem)
    suspend fun removeFromCart(order: OrderItem)
    suspend fun clearCart()
    fun getCartItems(): Flow<List<OrderItem>>
    suspend fun getLatestOrder(): OrderEntity?
}