package com.example.fifatracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val rating: Int,
    val position: String,
    val club: String,
    val currentPrice: Long,
    val previousPrice: Long? = null,
    val isWatched: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
