package com.example.janaushadhi.domain.model

data class Reminder(
    val id: Int = 0,
    val medicineName: String,
    val time: String, // HH:mm
    val days: List<String> = listOf("Daily"),
    val isEnabled: Boolean = true,
    val isRefillReminder: Boolean = false,
    val remainingStock: Int = 0 // For refill tracking
)
