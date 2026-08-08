package com.example.kombucha.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScobyFeedingEventDao {
    @Query("SELECT * FROM scoby_feeding_events WHERE hotelId = :hotelId ORDER BY timestamp ASC")
    fun getFeedingEventsForHotel(hotelId: Int): Flow<List<ScobyFeedingEvent>>

    @Insert
    suspend fun insertEvent(event: ScobyFeedingEvent)
}
