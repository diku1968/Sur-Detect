package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.PracticeRecordEntity
import com.example.data.model.UserProfileEntity

@Database(entities = [PracticeRecordEntity::class, UserProfileEntity::class], version = 1, exportSchema = false)
abstract class SurDetectDatabase : RoomDatabase() {
    abstract fun surDetectDao(): SurDetectDao

    companion object {
        @Volatile
        private var INSTANCE: SurDetectDatabase? = null

        fun getDatabase(context: Context): SurDetectDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SurDetectDatabase::class.java,
                    "surdetect_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
