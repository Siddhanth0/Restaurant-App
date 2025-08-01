package com.example.onebancrestaurant.data.model
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MenuItem(
    val id: String,
    val name: String,
    val image_url: String,
    val price: String,
    val rating: String
): Parcelable
