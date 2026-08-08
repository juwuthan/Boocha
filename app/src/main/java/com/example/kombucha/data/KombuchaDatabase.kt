package com.example.kombucha.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Batch::class, PhMeasurement::class, ScobyHotel::class, ScobyFeedingEvent::class], version = 5, exportSchema = true)
abstract class KombuchaDatabase : RoomDatabase() {
    abstract fun batchDao(): BatchDao
    abstract fun phMeasurementDao(): PhMeasurementDao
    abstract fun scobyHotelDao(): ScobyHotelDao
    abstract fun scobyFeedingEventDao(): ScobyFeedingEventDao

    companion object {
        @Volatile
        private var INSTANCE: KombuchaDatabase? = null

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Empty migration: We just bumped the version to 5 to generate the schema 
                // and establish the migration path. No structural changes yet.
            }
        }

        fun getDatabase(context: Context): KombuchaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KombuchaDatabase::class.java,
                    "kombucha_database"
                )
                .addMigrations(MIGRATION_4_5)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
