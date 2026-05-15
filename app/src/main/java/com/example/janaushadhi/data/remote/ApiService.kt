package com.example.janaushadhi.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("medicines")
    suspend fun getMedicines(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): List<MedicineDto>

    @GET("stores")
    suspend fun getNearbyStores(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radius") radius: Int = 10000
    ): List<StoreDto>
}

data class StoreDto(
    val id: String,
    val name: String,
    val address: String,
    val phone: String,
    val latitude: Double,
    val longitude: Double
)
