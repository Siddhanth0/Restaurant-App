package com.example.onebancrestaurant.domain.repository

import com.example.onebancrestaurant.core.util.Resource
import com.example.onebancrestaurant.data.model.CuisineResponse
import com.example.onebancrestaurant.data.model.ItemDetailResponse
import com.example.onebancrestaurant.data.model.PaymentResponse
import com.example.onebancrestaurant.domain.model.LastOrder
import com.example.onebancrestaurant.domain.model.OrderItem

interface RestaurantRepository {
    suspend fun getItemList(page: Int, count: Int): Resource<CuisineResponse>
    suspend fun getItemById(itemId: Int): Resource<ItemDetailResponse>
    suspend fun makePayment(
        totalAmount: String,
        totalItems: Int,
        items: List<Map<String, Any>>
    ): PaymentResponse

    suspend fun saveLastOrder(items: List<OrderItem>, totalAmount: Double, txnId: String)
    suspend fun getAllOrders(): List<LastOrder>
}