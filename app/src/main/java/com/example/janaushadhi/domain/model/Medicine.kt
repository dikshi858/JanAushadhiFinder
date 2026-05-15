package com.example.janaushadhi.domain.model

data class Medicine(
    val id: String,
    val name: String,
    val nameHi: String,
    val nameKn: String,
    val nameTe: String,
    val nameTa: String,
    val genericName: String,
    val genericNameHi: String,
    val genericNameKn: String,
    val genericNameTe: String,
    val genericNameTa: String,
    val type: String,
    val strength: String,
    val price: Double,
    val brandedPrice: Double,
    val manufacturer: String,
    val usage: String,
    val usageHi: String,
    val usageKn: String,
    val usageTe: String,
    val usageTa: String,
    val dosage: String,
    val sideEffects: String,
    val category: String,
    val isFavorite: Boolean = false,
    val availability: String = "In Stock",
    val isPopular: Boolean = false
) {
    fun getLocalizedName(lang: String): String = when(lang) {
        "hi" -> nameHi
        "kn" -> nameKn
        "te" -> nameTe
        "ta" -> nameTa
        else -> name
    }

    fun getLocalizedGenericName(lang: String): String = when(lang) {
        "hi" -> genericNameHi
        "kn" -> genericNameKn
        "te" -> genericNameTe
        "ta" -> genericNameTa
        else -> genericName
    }

    fun getLocalizedUsage(lang: String): String = when(lang) {
        "hi" -> usageHi
        "kn" -> usageKn
        "te" -> usageTe
        "ta" -> usageTa
        else -> usage
    }

    val savings: Double
        get() = brandedPrice - price

    val savingsPercentage: Int
        get() = if (brandedPrice > 0) ((savings / brandedPrice) * 100).toInt() else 0
}
