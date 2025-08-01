package com.example.onebancrestaurant.data.repository

import com.example.onebancrestaurant.data.local.OrderDao
import com.example.onebancrestaurant.data.local.OrderEntity
import com.example.onebancrestaurant.domain.mapper.toDomain
import com.example.onebancrestaurant.domain.mapper.toEntity
import com.example.onebancrestaurant.domain.model.OrderItem
import com.example.onebancrestaurant.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val dao: OrderDao
) : CartRepository {

    override suspend fun addToCart(order: OrderItem) {
        dao.insertOrder(order.toEntity())
    }

    override suspend fun removeFromCart(order: OrderItem) {
        dao.deleteOrderById(order.cuisineId)
    }

    override suspend fun getLatestOrder(): OrderEntity? {
        return dao.getLatestOrder()
    }

    override suspend fun clearCart() {
        dao.clearCart()
    }

    override fun getCartItems(): Flow<List<OrderItem>> {
        return dao.getAllOrders().map { list -> list.map { it.toDomain() } }
    }
}