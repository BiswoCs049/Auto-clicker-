package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "macros")
data class Macro(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val macroName: String,
    val actionsJson: String,              // JSON-serialized list of MacroAction
    val playbackSpeed: Float = 1.0f,      // Speed multiplier: 0.5x, 1.0x, 2.0x, 5.0x
    val loopCount: Int = 1,               // Number of loops
    val infiniteLoop: Boolean = false,    // Loop forever
    val createdAt: Long = System.currentTimeMillis()
)
