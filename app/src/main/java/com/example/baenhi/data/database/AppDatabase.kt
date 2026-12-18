package com.example.baenhi.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        EventEntity::class,
        CaltapeEntity::class,
        CalculationHistoryEntity::class,
        TasbihStateEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun caltapeDao(): CaltapeDao
    abstract fun calculationHistoryDao(): CalculationHistoryDao
    abstract fun tasbihDao(): TasbihDao

    companion object {
        // v2: event reminder offset. Additive only — existing events kept.
        // v3: tasbih state table (SQLite, fully offline).
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS tasbih_state (" +
                        "id INTEGER NOT NULL PRIMARY KEY, " +
                        "currentCount INTEGER NOT NULL, " +
                        "totalCount INTEGER NOT NULL, " +
                        "lapCount INTEGER NOT NULL, " +
                        "presetIndex INTEGER NOT NULL, " +
                        "updatedAt INTEGER NOT NULL)"
                )
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE calendar_events ADD COLUMN reminderMinutesBefore INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE?.let { return@synchronized it }
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "baenhi_database"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
