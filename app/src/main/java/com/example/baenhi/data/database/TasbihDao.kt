package com.example.baenhi.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_state WHERE id = 1")
    suspend fun getState(): TasbihStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveState(state: TasbihStateEntity)
}
