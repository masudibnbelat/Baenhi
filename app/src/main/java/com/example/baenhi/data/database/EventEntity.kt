package com.example.baenhi.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calendar_events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // YYYY-MM-DD
    val title: String,
    val description: String = "",
    val timeString: String = "", // HH:mm or empty
    val reminderMinutesBefore: Int = 0, // -1 = reminder off, 0 = at event time
    val createdAt: Long = System.currentTimeMillis()
)
