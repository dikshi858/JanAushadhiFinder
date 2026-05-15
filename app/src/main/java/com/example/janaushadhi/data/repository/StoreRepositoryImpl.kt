package com.example.janaushadhi.data.repository

import android.location.Location
import com.example.janaushadhi.data.local.StoreDao
import com.example.janaushadhi.data.local.StoreEntity
import com.example.janaushadhi.data.remote.ApiService
import com.example.janaushadhi.domain.model.Store
import com.example.janaushadhi.domain.repository.StoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import kotlin.random.Random

class StoreRepositoryImpl @Inject constructor(
    private val dao: StoreDao,
    private val api: ApiService
) : StoreRepository {

    override fun getAllStores(): Flow<List<Store>> =
        dao.getAllStores().map { entities -> entities.map { it.toStore() } }

    override fun getNearbyStores(lat: Double, lng: Double): Flow<List<Store>> =
        dao.getAllStores().map { entities -> 
            entities.map { it.toStore() }
                .filter { calculateDistance(lat, lng, it.latitude, it.longitude) < 50000 } // Within 50km
        }

    override suspend fun checkStock(storeId: String, medicineId: String): Boolean {
        return Random.nextBoolean()
    }

    override suspend fun refreshStores() {
        if (dao.getCount() == 0) {
            val dummyStores = listOf(
                StoreEntity(
                    id = UUID.randomUUID().toString(),
                    name = "Bhartiya Jan aushadhi Kendra yarandahalli",
                    address = "Yarandahalli, Bengaluru, Karnataka 560099",
                    locality = "Yarandahalli, Karnataka",
                    phone = "080-12345671",
                    latitude = 12.7916,
                    longitude = 77.6916,
                    openingTime = "09:00",
                    closingTime = "21:00",
                    rating = 0.0,
                    reviewCount = 0,
                    type = "Pharmacy"
                ),
                StoreEntity(
                    id = UUID.randomUUID().toString(),
                    name = "Pradhan mantri Bhartiya Jan aushadhi Kendra yarandahalli",
                    address = "Near Bus Stand, Yarandahalli, Karnataka",
                    locality = "Yarandahalli, Karnataka",
                    phone = "080-12345672",
                    latitude = 12.7930,
                    longitude = 77.6930,
                    openingTime = "08:30",
                    closingTime = "22:00",
                    rating = 0.0,
                    reviewCount = 0,
                    type = "Pharmacy"
                ),
                StoreEntity(
                    id = UUID.randomUUID().toString(),
                    name = "Pradhan Mantri Bhartiya Jan Aushadhi Kendra",
                    address = "Hebbagodi, Bengaluru, Karnataka 560099",
                    locality = "Hebbagodi, Karnataka",
                    phone = "080-12345673",
                    latitude = 12.8183,
                    longitude = 77.6858,
                    openingTime = "09:30",
                    closingTime = "21:30",
                    rating = 4.4,
                    reviewCount = 73,
                    type = "Pharmacy",
                    topReview = "Nice medical store good staff and low rate best medicine"
                ),
                StoreEntity(
                    id = UUID.randomUUID().toString(),
                    name = "Pradhan Mantri Bhartiya Janaushadhi kendra",
                    address = "Maragondanahalli, Bengaluru, Karnataka",
                    locality = "Bengaluru, Maragondanahalli, Karnataka",
                    phone = "080-12345674",
                    latitude = 12.8400,
                    longitude = 77.6700,
                    openingTime = "12:00",
                    closingTime = "23:00",
                    rating = 4.9,
                    reviewCount = 43,
                    type = "Medical supply store"
                ),
                StoreEntity(
                    id = UUID.randomUUID().toString(),
                    name = "Jan Aushadhi Kendra - Chandapura",
                    address = "Chandapura Circle, Bengaluru, Karnataka",
                    locality = "Chandapura",
                    phone = "080-11112222",
                    latitude = 12.7917,
                    longitude = 77.7011,
                    openingTime = "09:00",
                    closingTime = "20:00",
                    rating = 4.2,
                    reviewCount = 120,
                    type = "Pharmacy"
                ),
                StoreEntity(
                    id = UUID.randomUUID().toString(),
                    name = "Jan Aushadhi Kendra - Attibele",
                    address = "Attibele Main Road, Karnataka",
                    locality = "Attibele",
                    phone = "080-22223333",
                    latitude = 12.7781,
                    longitude = 77.7711,
                    openingTime = "09:00",
                    closingTime = "21:00",
                    rating = 4.5,
                    reviewCount = 85,
                    type = "Pharmacy"
                ),
                StoreEntity(
                    id = UUID.randomUUID().toString(),
                    name = "Jan Aushadhi Kendra - Anekal",
                    address = "Thali Road, Anekal, Karnataka",
                    locality = "Anekal",
                    phone = "080-44445555",
                    latitude = 12.7061,
                    longitude = 77.6974,
                    openingTime = "08:00",
                    closingTime = "20:00",
                    rating = 4.0,
                    reviewCount = 56,
                    type = "Pharmacy"
                ),
                StoreEntity(
                    id = UUID.randomUUID().toString(),
                    name = "Jan Aushadhi Kendra - Electronic City",
                    address = "Phase 1, Electronic City, Bengaluru",
                    locality = "Electronic City",
                    phone = "080-66667777",
                    latitude = 12.8452,
                    longitude = 77.6632,
                    openingTime = "09:00",
                    closingTime = "22:00",
                    rating = 4.7,
                    reviewCount = 210,
                    type = "Medical supply store"
                )
            )
            dao.insertStores(dummyStores)
        }
    }

    override fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0]
    }
}
