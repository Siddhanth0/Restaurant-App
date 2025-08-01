package com.example.onebancrestaurant.domain.usecase

import com.example.onebancrestaurant.core.util.Resource
import com.example.onebancrestaurant.data.model.PaymentResponse
import com.example.onebancrestaurant.domain.repository.RestaurantRepository
import javax.inject.Inject

class MakePaymentUseCase @Inject constructor(
    private val repository: RestaurantRepository
) {
    suspend operator fun invoke(
        totalAmount: String,
        totalItems: Int,
        items: List<Map<String, Any>>
    ): Resource<PaymentResponse> {
        return try {
            val response = repository.makePayment(totalAmount, totalItems, items)
            if (response.response_code == 200) {
                Resource.Success(response)
            } else {
                Resource.Error("Payment failed: ${response.response_message}")
            }
        } catch (e: Exception) {
            Resource.Error("Exception: ${e.message}")
        }
    }
}