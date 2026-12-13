package com.example.baenhi.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "caltape_items")
data class CaltapeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stepIndex: Int,
    val operator: String, // "+", "-", "×", "÷", "%", "="
    val operand: Double,
    val runningTotal: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
