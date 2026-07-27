package com.example.fifatracker.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fifatracker.data.entity.PlayerEntity
import com.example.fifatracker.data.entity.PriceHistoryEntity

@Database(
    entities = [PlayerEntity::class, PriceHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PlayersDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayersDao
}