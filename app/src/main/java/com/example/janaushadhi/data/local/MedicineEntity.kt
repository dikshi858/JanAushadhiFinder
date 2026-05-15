package com.example.janaushadhi.data.local

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.PrimaryKey
import com.example.janaushadhi.domain.model.Medicine

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey val id: String,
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
    fun toMedicine(): Medicine = Medicine(
        id = id,
        name = name,
        nameHi = nameHi,
        nameKn = nameKn,
        nameTe = nameTe,
        nameTa = nameTa,
        genericName = genericName,
        genericNameHi = genericNameHi,
        genericNameKn = genericNameKn,
        genericNameTe = genericNameTe,
        genericNameTa = genericNameTa,
        type = type,
        strength = strength,
        price = price,
        brandedPrice = brandedPrice,
        manufacturer = manufacturer,
        usage = usage,
        usageHi = usageHi,
        usageKn = usageKn,
        usageTe = usageTe,
        usageTa = usageTa,
        dosage = dosage,
        sideEffects = sideEffects,
        category = category,
        isFavorite = isFavorite,
        availability = availability,
        isPopular = isPopular
    )
}

@Fts4(contentEntity = MedicineEntity::class)
@Entity(tableName = "medicines_fts")
data class MedicineFtsEntity(
    val name: String,
    val genericName: String,
    val category: String
)
