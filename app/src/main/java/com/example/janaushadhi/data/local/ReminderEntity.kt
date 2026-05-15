package com.example.janaushadhi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.janaushadhi.domain.model.Reminder

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicineName: String,
    val time: String,
    val days: String, // Comma separated days
    val isEnabled: Boolean = true,
    val isRefillReminder: Boolean = false,
    val remainingStock: Int = 0
) {
    fun toReminder(): Reminder = Reminder(
        id = id,
        medicineName = medicineName,
        time = time,
        days = days.split(",").filter { it.isNotBlank() },
        isEnabled = isEnabled,
        isRefillReminder = isRefillReminder,
        remainingStock = remainingStock
    )
}
