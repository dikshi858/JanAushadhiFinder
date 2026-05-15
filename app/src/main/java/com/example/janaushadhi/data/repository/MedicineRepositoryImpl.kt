package com.example.janaushadhi.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.janaushadhi.data.MedicineDataGenerator
import com.example.janaushadhi.data.local.MedicineDao
import com.example.janaushadhi.data.remote.ApiService
import com.example.janaushadhi.domain.model.Medicine
import com.example.janaushadhi.domain.repository.MedicineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MedicineRepositoryImpl @Inject constructor(
    private val dao: MedicineDao,
    private val api: ApiService
) : MedicineRepository {

    override fun getAllMedicinesPaged(): Flow<PagingData<Medicine>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { dao.getAllMedicinesPaged() }
        ).flow.map { pagingData ->
            pagingData.map { it.toMedicine() }
        }
    }

    override fun getAllMedicines(): Flow<List<Medicine>> = 
        dao.getAllMedicines().map { entities -> entities.map { it.toMedicine() } }

    override fun searchMedicines(query: String): Flow<List<Medicine>> {
        val cleanQuery = query.trim()
        return if (cleanQuery.length >= 3) {
            // Try FTS first, fallback to LIKE for better fuzzy matching of small typos
            dao.searchMedicinesLike(cleanQuery).map { entities -> 
                entities.map { it.toMedicine() } 
            }
        } else {
            dao.searchMedicines("*$cleanQuery*").map { entities -> 
                entities.map { it.toMedicine() } 
            }
        }
    }

    override suspend fun getMedicineById(id: String): Medicine? =
        dao.getMedicineById(id)?.toMedicine()

    override suspend fun getSuggestions(query: String): List<Medicine> =
        dao.getSuggestions(query).map { it.toMedicine() }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        dao.updateFavorite(id, isFavorite)
    }

    override fun getFavoriteMedicines(): Flow<List<Medicine>> =
        dao.getFavoriteMedicines().map { entities -> entities.map { it.toMedicine() } }

    override fun getPopularMedicines(): Flow<List<Medicine>> =
        dao.getPopularMedicines().map { entities -> entities.map { it.toMedicine() } }

    override fun getMedicinesByCategory(category: String): Flow<List<Medicine>> =
        dao.getMedicinesByCategory(category).map { entities -> entities.map { it.toMedicine() } }

    override suspend fun refreshMedicines() {
        try {
            if (dao.getCount() == 0) {
                val medicines = MedicineDataGenerator.generate1000Medicines()
                dao.insertMedicines(medicines)
                android.util.Log.d("MedicineRepository", "Successfully inserted 1000 medicines")
            }
        } catch (e: Exception) {
            android.util.Log.e("MedicineRepository", "Failed to refresh medicines", e)
        }
    }
}
