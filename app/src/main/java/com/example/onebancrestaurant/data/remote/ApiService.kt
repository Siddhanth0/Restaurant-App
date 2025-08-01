package com.example.onebancrestaurant.data.remote

import com.example.onebancrestaurant.data.model.CuisineResponse
import com.example.onebancrestaurant.data.model.ItemDetailResponse
import com.example.onebancrestaurant.data.model.PaymentResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("/emulator/interview/get_item_list")
    suspend fun getItemList(
        @Body body: Map<String, Int>
    ): Response<CuisineResponse>

    @POST("/emulator/interview/get_item_by_id")
    suspend fun getItemById(
        @Body body: Map<String, Int>
    ): Response<ItemDetailResponse>

    @POST("emulator/interview/make_payment")
    suspend fun makePayment(
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<PaymentResponse>
}