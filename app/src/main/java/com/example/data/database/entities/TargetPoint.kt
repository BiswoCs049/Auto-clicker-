package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "target_points",
    foreignKeys = [
        ForeignKey(
            entity = AutomationProfile::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("profileId")]
)
data class TargetPoint(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileId: Long,
    val xCoordinate: Float,
    val yCoordinate: Float,
    val targetOrder: Int,
    val targetType: String = "TAP",       // TAP, LONG_PRESS, SWIPE_START, SWIPE_END
    val clickInterval: Long = 0L,         // Specific interval override (0 = default)
    val clickDuration: Long = 0L          // Specific duration override (0 = default)
)
