package com.example.onebancrestaurant.domain.usecase

import com.example.onebancrestaurant.domain.repository.RestaurantRepository
import javax.inject.Inject

class GetItemByIdUseCase @Inject constructor(
    private val repository: RestaurantRepository
) {
    suspend operator fun invoke(itemId: Int) =
        repository.getItemById(itemId)
}