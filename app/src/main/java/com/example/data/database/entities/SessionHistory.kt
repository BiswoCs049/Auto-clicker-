package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "session_history")
data class SessionHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileName: String,
    val mode: String = "SINGLE",
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long = System.currentTimeMillis(),
    val totalClicks: Long = 0L,
    val totalDurationMs: Long = 0L,
    val sessionStatus: String = "COMPLETED" // COMPLETED, STOPPED, ERROR
)
