package com.example.onebancrestaurant.di

import android.app.Application
import androidx.room.Room
import com.example.onebancrestaurant.data.local.OrderDao
import com.example.onebancrestaurant.data.local.OrderDatabase
import com.example.onebancrestaurant.data.remote.ApiService
import com.example.onebancrestaurant.data.remote.RetrofitClient
import com.example.onebancrestaurant.data.repository.CartRepositoryImpl
import com.example.onebancrestaurant.data.repository.RestaurantRepoImpl
import com.example.onebancrestaurant.domain.repository.CartRepository
import com.example.onebancrestaurant.domain.repository.RestaurantRepository
import com.example.onebancrestaurant.domain.usecase.GetItemByIdUseCase
import com.example.onebancrestaurant.domain.usecase.GetItemListUseCase
import com.example.onebancrestaurant.domain.usecase.LoadAllOrdersUseCase
import com.example.onebancrestaurant.domain.usecase.MakePaymentUseCase
import com.example.onebancrestaurant.domain.usecase.RestaurantUseCases
import com.example.onebancrestaurant.domain.usecase.SaveLastOrderUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideApiService(): ApiService = RetrofitClient.apiService

    @Provides
    @Singleton
    fun provideDatabase(app: Application): OrderDatabase {
        return Room.databaseBuilder(
                app,
                OrderDatabase::class.java,
                "orders_db"
            ).build()
    }

    @Provides
    @Singleton
    fun provideOrderDao(db: OrderDatabase): OrderDao = db.orderDao()

    @Provides
    @Singleton
    fun provideFoodRepository(apiService: ApiService): RestaurantRepository {
        return RestaurantRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideFoodUseCases(repository: RestaurantRepository): RestaurantUseCases {
        return RestaurantUseCases(
            getItemList = GetItemListUseCase(repository),
            getItemById = GetItemByIdUseCase(repository),
            makePayment = MakePaymentUseCase(repository),
            saveLastOrderUseCase = SaveLastOrderUseCase(repository),
            loadAllOrdersUseCase = LoadAllOrdersUseCase(repository)
        )
    }

    @Provides
    @Singleton
    fun provideCartRepository(orderDao: OrderDao): CartRepository {
        return CartRepositoryImpl(orderDao)
    }
}