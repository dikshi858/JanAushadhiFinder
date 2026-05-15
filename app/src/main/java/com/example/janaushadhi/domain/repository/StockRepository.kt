package com.example.janaushadhi.domain.repository

import com.example.janaushadhi.data.local.MedicineStockEntity
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun getStockForMedicine(medicineId: String): Flow<List<MedicineStockEntity>>
    suspend fun requestStock(medicineId: String, medicineName: String, storeId: String, storeName: String)
    fun getAllStock(): Flow<List<MedicineStockEntity>>
}
