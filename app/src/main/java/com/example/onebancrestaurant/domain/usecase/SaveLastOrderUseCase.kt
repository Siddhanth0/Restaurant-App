package com.example.onebancrestaurant.domain.usecase

import com.example.onebancrestaurant.domain.model.OrderItem
import com.example.onebancrestaurant.domain.repository.RestaurantRepository

class SaveLastOrderUseCase(
    private val repository: RestaurantRepository
) {
    suspend operator fun invoke(orderItems: List<OrderItem>, totalAmount: Double, txnId: String) {
        repository.saveLastOrder(orderItems, totalAmount, txnId)
    }
}