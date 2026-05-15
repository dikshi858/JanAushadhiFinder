package com.example.janaushadhi.data.repository

import com.example.janaushadhi.data.local.MedicineStockEntity
import com.example.janaushadhi.data.local.StockDao
import com.example.janaushadhi.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import kotlin.random.Random

class StockRepositoryImpl @Inject constructor(
    private val stockDao: StockDao
) : StockRepository {
    override fun getStockForMedicine(medicineId: String): Flow<List<MedicineStockEntity>> {
        return stockDao.getStockForMedicine(medicineId)
    }

    override suspend fun requestStock(medicineId: String, medicineName: String, storeId: String, storeName: String) {
        val statuses = listOf("In Stock", "Limited Stock", "Out of Stock", "Available Tomorrow")
        val randomStatus = statuses[Random.nextInt(statuses.size)]
        val randomQty = Random.nextInt(0, 100)
        
        val stock = MedicineStockEntity(
            medicineId = medicineId,
            medicineName = medicineName,
            storeId = storeId,
            storeName = storeName,
            stockStatus = randomStatus,
            quantity = randomQty
        )
        stockDao.insertStock(stock)
    }

    override fun getAllStock(): Flow<List<MedicineStockEntity>> {
        return stockDao.getAllStock()
    }
}
