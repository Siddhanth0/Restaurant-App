package com.example.onebancrestaurant.domain.usecase

data class RestaurantUseCases(
    val getItemList: GetItemListUseCase,
    val getItemById: GetItemByIdUseCase,
    val makePayment: MakePaymentUseCase,
    val saveLastOrderUseCase: SaveLastOrderUseCase,
    val loadAllOrdersUseCase: LoadAllOrdersUseCase
)
