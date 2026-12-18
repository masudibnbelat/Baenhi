package com.example.baenhi.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Digital tasbih state, stored in SQLite (Room) — fully offline. */
@Entity(tableName = "tasbih_state")
data class TasbihStateEntity(
    @PrimaryKey val id: Int = 1,
    val currentCount: Int = 0,
    val totalCount: Int = 0,
    val lapCount: Int = 0,
    val presetIndex: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
