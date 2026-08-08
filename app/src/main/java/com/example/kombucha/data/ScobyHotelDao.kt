package com.example.kombucha.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScobyHotelDao {
    @Query("SELECT * FROM scoby_hotels ORDER BY creationDate DESC")
    fun getAllScobyHotels(): Flow<List<ScobyHotel>>

    @Query("SELECT * FROM scoby_hotels WHERE id = :id LIMIT 1")
    fun getScobyHotelById(id: Int): Flow<ScobyHotel?>

    @Insert
    suspend fun insertScobyHotel(hotel: ScobyHotel)

    @Update
    suspend fun updateScobyHotel(hotel: ScobyHotel)

    @Delete
    suspend fun deleteScobyHotel(hotel: ScobyHotel)
}
