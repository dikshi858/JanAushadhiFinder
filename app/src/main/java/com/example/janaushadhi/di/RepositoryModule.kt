package com.example.janaushadhi.di

import com.example.janaushadhi.data.repository.AuthRepositoryImpl
import com.example.janaushadhi.data.repository.MedicineRepositoryImpl
import com.example.janaushadhi.data.repository.StoreRepositoryImpl
import com.example.janaushadhi.domain.repository.AuthRepository
import com.example.janaushadhi.domain.repository.MedicineRepository
import com.example.janaushadhi.domain.repository.StoreRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMedicineRepository(
        medicineRepositoryImpl: MedicineRepositoryImpl
    ): MedicineRepository

    @Binds
    @Singleton
    abstract fun bindStoreRepository(
        storeRepositoryImpl: StoreRepositoryImpl
    ): StoreRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindStockRepository(
        stockRepositoryImpl: com.example.janaushadhi.data.repository.StockRepositoryImpl
    ): com.example.janaushadhi.domain.repository.StockRepository
}
