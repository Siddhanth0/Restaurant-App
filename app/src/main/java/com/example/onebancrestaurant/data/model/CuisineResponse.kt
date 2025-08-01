package com.example.onebancrestaurant.data.model

data class CuisineResponse(
    val response_code: Int,
    val outcome_code: Int,
    val response_message: String,
    val page: Int? = null,
    val count: Int? = null,
    val total_pages: Int? = null,
    val total_items: Int? = null,
    val cuisines: List<Cuisine>
)
