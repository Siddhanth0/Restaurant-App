package com.example.onebancrestaurant.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onebancrestaurant.core.util.Resource
import com.example.onebancrestaurant.data.model.Cuisine
import com.example.onebancrestaurant.data.model.CuisineResponse
import com.example.onebancrestaurant.domain.model.LastOrder
import com.example.onebancrestaurant.domain.repository.CartRepository
import com.example.onebancrestaurant.domain.usecase.RestaurantUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val useCase: RestaurantUseCases,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _homeState = MutableStateFlow<Resource<CuisineResponse>>(Resource.Loading)
    val homeState: StateFlow<Resource<CuisineResponse>> = _homeState

    private val _language = MutableStateFlow("English")
    val language: StateFlow<String> = _language.asStateFlow()

    init {
        loadCuisines()
    }

    fun toggleLanguage() {
        _language.value = if (_language.value == "Hindi") "English" else "Hindi"
    }

    private fun loadCuisines() {
        viewModelScope.launch {
            _homeState.value = Resource.Loading
            val uniqueCuisinesMap = mutableMapOf<String, Cuisine>()
            var page = 1
            var totalPages: Int
            do {
                val result = useCase.getItemList(page = page, count = 10)
                if (result is Resource.Success) {
                    result.data.cuisines.forEach { cuisine ->
                        uniqueCuisinesMap[cuisine.cuisine_id] = cuisine
                    }
                    totalPages = result.data.total_pages ?: 1
                    page++
                } else {
                    _homeState.value = result // Error or loading passed through
                    return@launch
                }
            } while (page <= totalPages)
            _homeState.value = Resource.Success(
                CuisineResponse(
                    response_code = 200,
                    outcome_code = 1,
                    response_message = "Success",
                    cuisines = uniqueCuisinesMap.values.toList()
                )
            )
        }
    }

    private val _allOrders = MutableStateFlow<List<LastOrder>>(emptyList())
    val allOrders: StateFlow<List<LastOrder>> = _allOrders

    fun fetchAllOrders() {
        viewModelScope.launch {
            _allOrders.value = useCase.loadAllOrdersUseCase()
        }
    }

    fun loadHomeScreen() {
        loadCuisines()
        fetchAllOrders()
    }
}