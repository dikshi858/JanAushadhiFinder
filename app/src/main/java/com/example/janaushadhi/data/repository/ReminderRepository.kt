package com.example.janaushadhi.data.repository

import com.example.janaushadhi.data.local.ReminderDao
import com.example.janaushadhi.data.local.ReminderEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepository @Inject constructor(private val reminderDao: ReminderDao) {
    val allReminders: Flow<List<ReminderEntity>> = reminderDao.getAllReminders()

    suspend fun insert(reminder: ReminderEntity): Long = reminderDao.insertReminder(reminder)
    suspend fun update(reminder: ReminderEntity) = reminderDao.updateReminder(reminder)
    suspend fun delete(reminder: ReminderEntity) = reminderDao.deleteReminder(reminder)
    suspend fun getReminderById(id: Int) = reminderDao.getReminderById(id)
}
