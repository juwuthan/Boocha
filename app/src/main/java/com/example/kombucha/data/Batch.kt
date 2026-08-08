package com.example.kombucha.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "batches")
data class Batch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val totalVolumeMl: Int,
    val waterMl: Int,
    val starterMl: Int,
    val sugarGrams: Int,
    val teaGrams: Int,
    val phase: String, // "F1 (Erstfermentation)", "F2 (Zweitfermentation)", "DONE"
    val startDate: Long,
    val estimatedEndDate: Long,
    val f2StartDate: Long? = null,
    val temperature: Float? = null,
    val flavorNotes: String? = null,
    val isFizzy: Boolean? = null
)
