package com.example.janaushadhi.data.local

import androidx.paging.PagingSource
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines ORDER BY name ASC")
    fun getAllMedicinesPaged(): PagingSource<Int, MedicineEntity>

    @Query("SELECT * FROM medicines")
    fun getAllMedicines(): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM medicines WHERE id = :id")
    suspend fun getMedicineById(id: String): MedicineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicines(medicines: List<MedicineEntity>)

    @Query("UPDATE medicines SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    @Query("SELECT * FROM medicines WHERE isFavorite = 1")
    fun getFavoriteMedicines(): Flow<List<MedicineEntity>>

    @Query("""
        SELECT medicines.* FROM medicines
        JOIN medicines_fts ON medicines.rowid = medicines_fts.docid
        WHERE medicines_fts MATCH :query
    """)
    fun searchMedicines(query: String): Flow<List<MedicineEntity>>

    @Query("""
        SELECT * FROM medicines 
        WHERE name LIKE '%' || :query || '%' 
        OR genericName LIKE '%' || :query || '%'
        OR nameHi LIKE '%' || :query || '%'
        OR nameKn LIKE '%' || :query || '%'
        OR nameTe LIKE '%' || :query || '%'
        OR nameTa LIKE '%' || :query || '%'
    """)
    fun searchMedicinesLike(query: String): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM medicines WHERE name LIKE :query || '%' LIMIT 10")
    suspend fun getSuggestions(query: String): List<MedicineEntity>

    @Query("SELECT * FROM medicines WHERE isPopular = 1")
    fun getPopularMedicines(): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM medicines WHERE category = :category")
    fun getMedicinesByCategory(category: String): Flow<List<MedicineEntity>>

    @Query("SELECT COUNT(*) FROM medicines")
    suspend fun getCount(): Int
}
