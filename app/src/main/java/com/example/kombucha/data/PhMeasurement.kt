package com.example.kombucha.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ph_measurements")
data class PhMeasurement(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val batchId: Int,
    val phValue: Float,
    val timestamp: Long
)
