package com.example.onebancrestaurant.data.model
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Cuisine(
    val cuisine_id: String,
    val cuisine_name: String,
    val cuisine_image_url: String,
    val items: List<MenuItem>
): Parcelable
