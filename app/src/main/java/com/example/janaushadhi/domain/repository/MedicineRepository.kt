package com.example.janaushadhi.domain.repository

import androidx.paging.PagingData
import com.example.janaushadhi.domain.model.Medicine
import kotlinx.coroutines.flow.Flow

interface MedicineRepository {
    fun getAllMedicinesPaged(): Flow<PagingData<Medicine>>
    fun getAllMedicines(): Flow<List<Medicine>>
    fun searchMedicines(query: String): Flow<List<Medicine>>
    suspend fun getMedicineById(id: String): Medicine?
    suspend fun getSuggestions(query: String): List<Medicine>
    suspend fun toggleFavorite(id: String, isFavorite: Boolean)
    fun getFavoriteMedicines(): Flow<List<Medicine>>
    fun getPopularMedicines(): Flow<List<Medicine>>
    fun getMedicinesByCategory(category: String): Flow<List<Medicine>>
    suspend fun refreshMedicines()
}
