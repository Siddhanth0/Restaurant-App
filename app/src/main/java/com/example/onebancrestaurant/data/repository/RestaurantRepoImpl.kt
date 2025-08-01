package com.example.onebancrestaurant.data.repository

import com.example.onebancrestaurant.core.util.Resource
import com.example.onebancrestaurant.data.model.CuisineResponse
import com.example.onebancrestaurant.data.model.ItemDetailResponse
import com.example.onebancrestaurant.data.model.PaymentResponse
import com.example.onebancrestaurant.data.remote.ApiService
import com.example.onebancrestaurant.domain.model.LastOrder
import com.example.onebancrestaurant.domain.model.OrderItem
import com.example.onebancrestaurant.domain.repository.RestaurantRepository
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class RestaurantRepoImpl @Inject constructor(
    private val apiService: ApiService
) : RestaurantRepository {

    override suspend fun getItemList(page: Int, count: Int): Resource<CuisineResponse> {
        return try {
            val response = apiService.getItemList(mapOf("page" to page, "count" to count))
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error("Failed: ${response.message()}", response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Network error: ${e.localizedMessage}")
        } catch (e: HttpException) {
            Resource.Error("HTTP error: ${e.localizedMessage}")
        } catch (e: Exception) {
            Resource.Error("Unknown error: ${e.localizedMessage}")
        }
    }

    override suspend fun getItemById(itemId: Int): Resource<ItemDetailResponse> {
        return try {
            val response = apiService.getItemById(mapOf("item_id" to itemId))
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error("Failed: ${response.message()}", response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Network error: ${e.localizedMessage}")
        } catch (e: HttpException) {
            Resource.Error("HTTP error: ${e.localizedMessage}")
        } catch (e: Exception) {
            Resource.Error("Unknown error: ${e.localizedMessage}")
        }
    }

    override suspend fun makePayment(
        totalAmount: String,
        totalItems: Int,
        items: List<Map<String, Any>>
    ): PaymentResponse {
        val body = mapOf(
            "total_amount" to totalAmount,
            "total_items" to totalItems,
            "data" to items
        )

        val response = apiService.makePayment(body)
        if (response.isSuccessful && response.body() != null) {
            return response.body()!!
        } else {
            throw HttpException(response)
        }
    }

    private var lastOrder: LastOrder? = null
    private val allOrders = mutableListOf<LastOrder>() // NEW

    override suspend fun saveLastOrder(
        items: List<OrderItem>,
        totalAmount: Double,
        txnId: String
    ) {
        val timestamp = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        val order = LastOrder(items, totalAmount, txnId, timestamp)
        lastOrder = order
        allOrders.add(order)
    }

    override suspend fun getAllOrders(): List<LastOrder> {
        return allOrders.toList()
    }
}