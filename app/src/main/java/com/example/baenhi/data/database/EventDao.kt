package com.example.baenhi.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM calendar_events WHERE dateString = :date ORDER BY timeString ASC, id ASC")
    fun getEventsForDate(date: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM calendar_events ORDER BY dateString ASC, timeString ASC")
    fun getAllEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM calendar_events ORDER BY dateString ASC, timeString ASC")
    suspend fun getAllEventsList(): List<EventEntity>

    @Query("SELECT DISTINCT dateString FROM calendar_events")
    fun getDatesWithEvents(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity): Long

    @Update
    suspend fun updateEvent(event: EventEntity)

    @Delete
    suspend fun deleteEvent(event: EventEntity)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteEventById(id: Long)

    @Query("DELETE FROM calendar_events")
    suspend fun clearAllEvents()
}
