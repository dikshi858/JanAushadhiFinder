package com.example.janaushadhi.domain.repository

import com.example.janaushadhi.domain.model.Store
import kotlinx.coroutines.flow.Flow

interface StoreRepository {
    fun getAllStores(): Flow<List<Store>>
    fun getNearbyStores(lat: Double, lng: Double): Flow<List<Store>>
    suspend fun checkStock(storeId: String, medicineId: String): Boolean
    suspend fun refreshStores()
    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float
}
