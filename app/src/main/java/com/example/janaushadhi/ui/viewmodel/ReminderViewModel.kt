package com.example.janaushadhi.ui.viewmodel

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.janaushadhi.data.local.ReminderEntity
import com.example.janaushadhi.domain.model.Medicine
import com.example.janaushadhi.domain.repository.MedicineRepository
import com.example.janaushadhi.data.repository.ReminderRepository
import com.example.janaushadhi.receiver.ReminderReceiver
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ReminderViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: ReminderRepository,
    private val medicineRepository: MedicineRepository
) : ViewModel() {
    
    val allReminders: StateFlow<List<ReminderEntity>> = repository.allReminders.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _medicineQuery = MutableStateFlow("")
    val medicineQuery: StateFlow<String> = _medicineQuery

    @OptIn(FlowPreview::class)
    val medicineSuggestions: StateFlow<List<Medicine>> = _medicineQuery
        .debounce(200)
        .flatMapLatest { query ->
            if (query.length < 2) flowOf(emptyList<Medicine>())
            else medicineRepository.searchMedicines(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onMedicineQueryChange(query: String) {
        _medicineQuery.value = query
    }

    fun addReminder(medicineName: String, time: String) {
        viewModelScope.launch {
            val reminder = ReminderEntity(medicineName = medicineName, time = time, days = "Daily")
            val id = repository.insert(reminder)
            if (reminder.isEnabled) {
                scheduleAlarm(reminder.copy(id = id.toInt()))
            }
        }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            val updated = reminder.copy(isEnabled = !reminder.isEnabled)
            repository.update(updated)
            if (updated.isEnabled) {
                scheduleAlarm(updated)
            } else {
                cancelAlarm(updated)
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            cancelAlarm(reminder)
            repository.delete(reminder)
        }
    }

    private fun scheduleAlarm(reminder: ReminderEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        // On Android 12+, we need to check if we can schedule exact alarms
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                // If not, we might want to fall back to setAndAllowWhileIdle or just return
                // For simplicity in this fix, we use setAndAllowWhileIdle
                setInexactAlarm(reminder, alarmManager)
                return
            }
        }
        
        setExactAlarm(reminder, alarmManager)
    }

    private fun setExactAlarm(reminder: ReminderEntity, alarmManager: AlarmManager) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("MEDICINE_NAME", reminder.medicineName)
            putExtra("REMINDER_ID", reminder.id)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeParts = reminder.time.split(":")
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, timeParts[0].toInt())
            set(Calendar.MINUTE, timeParts[1].toInt())
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1)
            }
        }

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } catch (e: SecurityException) {
            setInexactAlarm(reminder, alarmManager)
        }
    }

    private fun setInexactAlarm(reminder: ReminderEntity, alarmManager: AlarmManager) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("MEDICINE_NAME", reminder.medicineName)
            putExtra("REMINDER_ID", reminder.id)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeParts = reminder.time.split(":")
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, timeParts[0].toInt())
            set(Calendar.MINUTE, timeParts[1].toInt())
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1)
            }
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }

    private fun cancelAlarm(reminder: ReminderEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
