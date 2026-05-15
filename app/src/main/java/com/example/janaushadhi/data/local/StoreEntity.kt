package com.example.janaushadhi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.janaushadhi.domain.model.Store

@Entity(tableName = "stores")
data class StoreEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val locality: String,
    val phone: String,
    val latitude: Double,
    val longitude: Double,
    val openingTime: String,
    val closingTime: String,
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val type: String = "Pharmacy",
    val isSaved: Boolean = false,
    val topReview: String? = null
) {
    fun toStore(): Store = Store(
        id = id,
        name = name,
        address = address,
        locality = locality,
        phone = phone,
        latitude = latitude,
        longitude = longitude,
        openingTime = openingTime,
        closingTime = closingTime,
        rating = rating,
        reviewCount = reviewCount,
        type = type,
        isSaved = isSaved,
        topReview = topReview
    )
    
    companion object {
        fun fromStore(store: Store): StoreEntity = StoreEntity(
            id = store.id,
            name = store.name,
            address = store.address,
            locality = store.locality,
            phone = store.phone,
            latitude = store.latitude,
            longitude = store.longitude,
            openingTime = store.openingTime,
            closingTime = store.closingTime,
            rating = store.rating,
            reviewCount = store.reviewCount,
            type = store.type,
            isSaved = store.isSaved,
            topReview = store.topReview
        )
    }
}
