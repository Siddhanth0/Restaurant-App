package com.example.onebancrestaurant.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onebancrestaurant.core.util.Resource
import com.example.onebancrestaurant.data.model.MenuItem
import com.example.onebancrestaurant.data.model.PaymentResponse
import com.example.onebancrestaurant.domain.model.LastOrder
import com.example.onebancrestaurant.domain.model.OrderItem
import com.example.onebancrestaurant.domain.repository.CartRepository
import com.example.onebancrestaurant.domain.usecase.RestaurantUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class CuisineDetailViewModel @Inject constructor(
    private val useCase: RestaurantUseCases,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _cartItems = MutableStateFlow<List<OrderItem>>(emptyList())
    val cartItems: StateFlow<List<OrderItem>> = _cartItems

    private val _latestPlacedOrder = MutableStateFlow<List<OrderItem>>(emptyList())
    val latestPlacedOrder: StateFlow<List<OrderItem>> = _latestPlacedOrder

    private val _lastOrder = MutableStateFlow<LastOrder?>(null)
    val lastOrder: StateFlow<LastOrder?> = _lastOrder

    init {
        viewModelScope.launch {
            cartRepository.getCartItems().collect {
                _cartItems.value = it
            }
        }
    }

    fun addToCart(item: MenuItem) {
        viewModelScope.launch {
            val currentQuantity = _cartItems.value.find { it.id == item.id }?.quantity ?: 0
            val orderItem = OrderItem(
                id = item.id,
                name = item.name,
                price = item.price,
                quantity = currentQuantity + 1,
                cuisineId = item.id,
                image_url = item.image_url
            )
            cartRepository.addToCart(orderItem)
        }
    }

    fun addNewItemOnce(item: MenuItem, onAlreadyInCart: () -> Unit, onAdded: () -> Unit) {
        viewModelScope.launch {
            val current = _cartItems.value.find { it.id == item.id }
            if (current == null) {
                cartRepository.addToCart(
                    OrderItem(item.id, item.name, item.price, 1, item.id, item.image_url)
                )
                onAdded()
            } else {
                onAlreadyInCart()
            }
        }
    }

    fun removeFromCart(item: MenuItem) {
        viewModelScope.launch {
            val current = _cartItems.value.find { it.id == item.id }
            if (current != null) {
                if (current.quantity > 1) {
                    cartRepository.addToCart(current.copy(quantity = current.quantity - 1))
                } else {
                    cartRepository.removeFromCart(current)
                }
            }
        }
    }

    private val _paymentState = MutableStateFlow<Resource<PaymentResponse>?>(null)
    val paymentState: StateFlow<Resource<PaymentResponse>?> = _paymentState

    fun makePayment(
        onSuccess: () -> Unit = {},
        onFailure: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val items = _cartItems.value.map {
                mapOf(
                    "cuisine_id" to it.cuisineId.toInt(),
                    "item_id" to it.id.toInt(),
                    "item_price" to it.price.toInt(),
                    "item_quantity" to it.quantity
                )
            }

            val subtotal = _cartItems.value.sumOf {
                it.price.toInt() * it.quantity
            }

            val cgst = (subtotal * 0.025)
            val sgst = (subtotal * 0.025)
            val totalAmount = ((subtotal + cgst + sgst) * 100).roundToInt() / 100.0

            val totalItems = _cartItems.value.sumOf { it.quantity }

            _paymentState.value = Resource.Loading
            val result = useCase.makePayment(
                totalAmount = String.format("%.2f", totalAmount),
                totalItems = totalItems,
                items = items
            )
            _paymentState.value = result

            if (result is Resource.Success) {
                val response = result.data
                val orderItems = _cartItems.value
                val txnId = response.txn_ref_no
                useCase.saveLastOrderUseCase(orderItems, totalAmount, txnId)
                _latestPlacedOrder.value = orderItems
                cartRepository.clearCart()
                onSuccess()
            } else if (result is Resource.Error) {
                onFailure()
            }
        }
    }

    fun resetPaymentState() {
        _paymentState.value = null
    }
}