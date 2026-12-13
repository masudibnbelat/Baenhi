package com.example.baenhi.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CaltapeDao {
    @Query("SELECT * FROM caltape_items ORDER BY stepIndex ASC, id ASC")
    fun getAllTapeItems(): Flow<List<CaltapeEntity>>

    @Query("SELECT * FROM caltape_items ORDER BY stepIndex ASC, id ASC")
    suspend fun getAllTapeItemsList(): List<CaltapeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: CaltapeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CaltapeEntity>)

    @Update
    suspend fun updateItem(item: CaltapeEntity)

    @Delete
    suspend fun deleteItem(item: CaltapeEntity)

    @Query("DELETE FROM caltape_items WHERE id = :id")
    suspend fun deleteItemById(id: Long)

    @Query("DELETE FROM caltape_items")
    suspend fun clearTape()
}
