package com.example.onebancrestaurant.domain.usecase

import com.example.onebancrestaurant.domain.repository.RestaurantRepository
import javax.inject.Inject

class GetItemListUseCase @Inject constructor(
    private val repository: RestaurantRepository
) {
    suspend operator fun invoke(page: Int = 1, count: Int = 10) =
        repository.getItemList(page, count)
}