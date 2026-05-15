package com.example.janaushadhi.di

import android.content.Context
import androidx.room.Room
import com.example.janaushadhi.data.local.AppDatabase
import com.example.janaushadhi.data.local.MedicineDao
import com.example.janaushadhi.data.local.ReminderDao
import com.example.janaushadhi.data.local.StoreDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "janaushadhi_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideMedicineDao(db: AppDatabase): MedicineDao = db.medicineDao()

    @Provides
    fun provideStoreDao(db: AppDatabase): StoreDao = db.storeDao()

    @Provides
    fun provideReminderDao(db: AppDatabase): ReminderDao = db.reminderDao()

    @Provides
    fun provideStockDao(db: AppDatabase): com.example.janaushadhi.data.local.StockDao = db.stockDao()
}
