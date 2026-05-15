package com.example.janaushadhi.domain.model

data class Store(
    val id: String,
    val name: String,
    val address: String,
    val locality: String,
    val phone: String,
    val latitude: Double,
    val longitude: Double,
    val openingTime: String = "09:00",
    val closingTime: String = "20:00",
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val type: String = "Pharmacy",
    val isSaved: Boolean = false,
    val topReview: String? = null
) {
    fun isOpen(currentHour: Int, currentMinute: Int): Boolean {
        val openParts = openingTime.split(":")
        val closeParts = closingTime.split(":")
        if (openParts.size != 2 || closeParts.size != 2) return true
        
        val openVal = openParts[0].toInt() * 60 + openParts[1].toInt()
        val closeVal = closeParts[0].toInt() * 60 + closeParts[1].toInt()
        val currentVal = currentHour * 60 + currentMinute
        
        return currentVal in openVal..closeVal
    }
}
