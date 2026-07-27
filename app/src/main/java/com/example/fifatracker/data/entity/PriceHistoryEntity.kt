package com.example.fifatracker.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "price_history",
    foreignKeys = [
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class PriceHistoryEntity(
    @PrimaryKey(autoGenerate = true) val historyId: Long = 0,
    val playerId: String,
    val price: Long,
    val recordedAt: Long
)
