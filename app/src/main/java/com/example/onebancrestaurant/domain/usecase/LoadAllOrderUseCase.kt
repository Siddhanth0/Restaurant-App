package com.example.onebancrestaurant.domain.usecase

import com.example.onebancrestaurant.domain.model.LastOrder
import com.example.onebancrestaurant.domain.repository.RestaurantRepository

class LoadAllOrdersUseCase(
    private val repository: RestaurantRepository
) {
    suspend operator fun invoke(): List<LastOrder> {
        return repository.getAllOrders()
    }
}