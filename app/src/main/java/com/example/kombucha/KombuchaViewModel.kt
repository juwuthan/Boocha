package com.example.kombucha

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kombucha.data.Batch
import com.example.kombucha.data.KombuchaDatabase
import com.example.kombucha.data.PhMeasurement
import com.example.kombucha.data.ScobyHotel
import com.example.kombucha.data.ScobyFeedingEvent
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class KombuchaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = KombuchaDatabase.getDatabase(application)
    private val batchDao = db.batchDao()
    private val phDao = db.phMeasurementDao()
    private val scobyDao = db.scobyHotelDao()
    private val feedingEventDao = db.scobyFeedingEventDao()

    val batches: StateFlow<List<Batch>> = batchDao.getAllBatches()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
    val scobyHotels: StateFlow<List<ScobyHotel>> = scobyDao.getAllScobyHotels()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Batch operations
    fun getBatchById(id: Int) = batchDao.getBatchById(id)

    fun addBatch(batch: Batch) {
        viewModelScope.launch { batchDao.insertBatch(batch) }
    }
    
    fun updateBatch(batch: Batch) {
        viewModelScope.launch { batchDao.updateBatch(batch) }
    }
    
    fun deleteBatch(batch: Batch) {
        viewModelScope.launch { batchDao.deleteBatch(batch) }
    }

    // Scoby Hotel operations
    fun getScobyHotelById(id: Int) = scobyDao.getScobyHotelById(id)
    
    fun addScobyHotel(hotel: ScobyHotel) {
        viewModelScope.launch { scobyDao.insertScobyHotel(hotel) }
    }
    
    fun updateScobyHotel(hotel: ScobyHotel) {
        viewModelScope.launch { scobyDao.updateScobyHotel(hotel) }
    }
    
    fun deleteScobyHotel(hotel: ScobyHotel) {
        viewModelScope.launch { scobyDao.deleteScobyHotel(hotel) }
    }

    // pH Measurement operations
    fun getPhMeasurementsForBatch(batchId: Int) = phDao.getMeasurementsForBatch(batchId)
    
    fun addPhMeasurement(measurement: PhMeasurement) {
        viewModelScope.launch { phDao.insertMeasurement(measurement) }
    }
    
    fun deletePhMeasurement(measurement: PhMeasurement) {
        viewModelScope.launch { phDao.deleteMeasurement(measurement) }
    }

    // Scoby Feeding Event operations
    fun getFeedingEventsForHotel(hotelId: Int) = feedingEventDao.getFeedingEventsForHotel(hotelId)
    
    fun addScobyFeedingEvent(event: ScobyFeedingEvent) = viewModelScope.launch {
        feedingEventDao.insertEvent(event)
    }

    fun clearDatabase() = viewModelScope.launch(Dispatchers.IO) {
        db.clearAllTables()
    }
}
