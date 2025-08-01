package com.example.onebancrestaurant.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    val id: Int = 0,
    @PrimaryKey(autoGenerate = false)  val itemId: String,
    val itemName: String,
    val itemPrice: String,
    val itemQuantity: Int,
    val imageUrl: String,
    val cuisineId: String,
    val timestamp: Long = System.currentTimeMillis()
)