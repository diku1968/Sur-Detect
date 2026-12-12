package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.PracticeRecordEntity
import com.example.data.model.SongAnalysisEntity
import com.example.data.model.SwarPracticeStatEntity
import com.example.data.model.UserProfileEntity

@Database(entities = [PracticeRecordEntity::class, UserProfileEntity::class, SongAnalysisEntity::class, SwarPracticeStatEntity::class, com.example.data.model.RagaPracticeAttemptEntity::class, com.example.data.model.AlankarPracticeAttemptEntity::class, com.example.data.model.SongRiyazPlanEntity::class, com.example.data.model.VocalExpressionAttemptEntity::class], version = 7, exportSchema = false)
abstract class SurDetectDatabase : RoomDatabase() {
    abstract fun surDetectDao(): SurDetectDao

    companion object {
        @Volatile
        private var INSTANCE: SurDetectDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `swar_practice_stats` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `swarName` TEXT NOT NULL, `swarCategory` TEXT NOT NULL, `tonicHz` REAL NOT NULL, `deviationCents` INTEGER NOT NULL, `classification` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `raga_practice_attempts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `ragaId` TEXT NOT NULL, `ragaVersion` TEXT NOT NULL, `tonicHz` REAL NOT NULL, `practiceTimestamp` INTEGER NOT NULL, `scaleComplianceScore` REAL NOT NULL, `phraseComplianceScore` REAL NOT NULL, `pakadMatchConfidence` REAL NOT NULL, `overallAssessment` TEXT NOT NULL)"
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `alankar_practice_attempts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `alankarId` TEXT NOT NULL, `alankarTitle` TEXT NOT NULL, `tonicHz` REAL NOT NULL, `practiceTimestamp` INTEGER NOT NULL, `overallScore` REAL NOT NULL, `sequenceAccuracyScore` REAL NOT NULL, `swarPitchAccuracyScore` REAL NOT NULL, `pitchStabilityScore` REAL NOT NULL, `averageCentsDeviation` REAL NOT NULL)"
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `song_riyaz_plans` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `songTitle` TEXT NOT NULL, `summary` TEXT NOT NULL, `weakSwaras` TEXT NOT NULL, `recommendedAlankar` TEXT NOT NULL, `recommendedRaga` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)"
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `vocal_expression_attempts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `overallExpressionScore` REAL NOT NULL, `sustainedStabilityScore` REAL NOT NULL, `meendSmoothnessScore` REAL NOT NULL, `gamakRegularityScore` REAL NOT NULL, `vibratoStabilityScore` REAL NOT NULL, `timestamp` INTEGER NOT NULL)"
                )
            }
        }

        fun getDatabase(context: Context): SurDetectDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SurDetectDatabase::class.java,
                    "surdetect_database"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
