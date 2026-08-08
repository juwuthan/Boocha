package com.example.kombucha.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scoby_feeding_events")
data class ScobyFeedingEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hotelId: Int,
    val timestamp: Long,
    val volumeMl: Int
)
