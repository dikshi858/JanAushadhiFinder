package com.example.janaushadhi.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {
    @Query("SELECT * FROM medicine_stock WHERE medicineId = :medicineId AND storeId = :storeId")
    suspend fun getStock(medicineId: String, storeId: String): MedicineStockEntity?

    @Query("SELECT * FROM medicine_stock WHERE medicineId = :medicineId")
    fun getStockForMedicine(medicineId: String): Flow<List<MedicineStockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: MedicineStockEntity)

    @Query("SELECT * FROM medicine_stock")
    fun getAllStock(): Flow<List<MedicineStockEntity>>
}
