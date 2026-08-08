package com.example.kombucha.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scoby_hotels")
data class ScobyHotel(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val creationDate: Long,
    val lastFedDate: Long,
    val lastCleanedDate: Long,
    val feedingIntervalDays: Int,
    val cleaningIntervalDays: Int
)
