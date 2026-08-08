package com.example.kombucha.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PhMeasurementDao {
    @Query("SELECT * FROM ph_measurements WHERE batchId = :batchId ORDER BY timestamp ASC")
    fun getMeasurementsForBatch(batchId: Int): Flow<List<PhMeasurement>>

    @Insert
    suspend fun insertMeasurement(measurement: PhMeasurement)

    @Delete
    suspend fun deleteMeasurement(measurement: PhMeasurement)
}
