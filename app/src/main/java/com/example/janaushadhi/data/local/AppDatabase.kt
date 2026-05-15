package com.example.janaushadhi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        MedicineEntity::class, 
        MedicineFtsEntity::class, 
        StoreEntity::class, 
        ReminderEntity::class,
        MedicineStockEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun storeDao(): StoreDao
    abstract fun reminderDao(): ReminderDao
    abstract fun stockDao(): StockDao
}
