package com.example.onebancrestaurant.data.local

import androidx.room.Database
import androidx.room.RoomDatabase


@Database(
    entities = [OrderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class OrderDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao
}