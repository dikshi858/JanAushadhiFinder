package com.example.janaushadhi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicine_stock")
data class MedicineStockEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicineId: String,
    val medicineName: String,
    val storeId: String,
    val storeName: String,
    val stockStatus: String, // "In Stock", "Limited Stock", "Out of Stock", "Available Tomorrow"
    val quantity: Int,
    val updatedTime: Long = System.currentTimeMillis()
)
