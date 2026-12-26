package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "automation_profiles")
data class AutomationProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileName: String,
    val clickInterval: Long = 100L,       // Milliseconds between actions
    val clickDuration: Long = 50L,        // Milliseconds touch down duration
    val repeatCount: Int = 10,            // Number of cycles if not infinite
    val infiniteMode: Boolean = true,     // Run indefinitely until user stops
    val randomInterval: Boolean = false,  // Add +/- randomized jitter
    val randomRadius: Int = 0,            // Randomize position within radius in px
    val startDelay: Long = 0L,            // Milliseconds before starting
    val mode: String = "SINGLE",          // SINGLE, MULTI, SWIPE, MACRO
    val createdAt: Long = System.currentTimeMillis()
)
