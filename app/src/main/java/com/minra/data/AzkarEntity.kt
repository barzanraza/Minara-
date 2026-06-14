package com.minra.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "azkar_table")
data class AzkarEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "morning", "evening", "night", "custom"
    val textAr: String,
    val textKu: String,
    val textEn: String,
    val translationAr: String = "",
    val translationKu: String = "",
    val translationEn: String = "",
    val targetCount: Int = 3,
    val currentCount: Int = 0,
    val isCompletedToday: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis(),
    val favorite: Boolean = false
)
