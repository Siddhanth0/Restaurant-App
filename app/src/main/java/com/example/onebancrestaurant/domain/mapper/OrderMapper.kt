package com.example.onebancrestaurant.domain.mapper

import com.example.onebancrestaurant.data.local.OrderEntity
import com.example.onebancrestaurant.data.model.MenuItem
import com.example.onebancrestaurant.domain.model.OrderItem

fun OrderEntity.toDomain(): OrderItem {
    return OrderItem(
        id = itemId,
        name = itemName,
        price = itemPrice,
        quantity = itemQuantity,
        cuisineId = cuisineId,
        image_url = imageUrl
    )
}

fun OrderItem.toEntity(): OrderEntity {
    return OrderEntity(
        itemId = id,
        itemName = name,
        itemPrice = price,
        itemQuantity = quantity,
        cuisineId = cuisineId,
        timestamp = System.currentTimeMillis(),
        imageUrl = image_url
    )
}

fun OrderItem.toMenuItem(): MenuItem {
    return MenuItem(
        id = this.id,
        name = this.name,
        image_url = this.image_url,
        price = this.price,
        rating = "0.0"
    )
}