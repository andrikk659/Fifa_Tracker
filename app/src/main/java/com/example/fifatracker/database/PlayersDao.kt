package com.example.fifatracker.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.fifatracker.data.entity.PlayerEntity
import com.example.fifatracker.data.entity.PriceHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayersDao {
    @Query("SELECT * FROM players ORDER BY isWatched DESC, rating DESC, name ASC")
    fun players(): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE isWatched = 1 ORDER BY rating DESC")
    suspend fun getWatchedPlayers(): List<PlayerEntity>

    @Query("SELECT COUNT(*) FROM players")
    suspend fun countPlayers(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun savePlayers(players: List<PlayerEntity>)

    @Query("UPDATE players SET isWatched = CASE WHEN isWatched = 1 THEN 0 ELSE 1 END WHERE id = :playerId")
    suspend fun toggleWatched(playerId: String)

    @Query(
        """
        UPDATE players
        SET previousPrice = currentPrice,
            currentPrice = :newPrice,
            updatedAt = :updatedAt
        WHERE id = :playerId
        """
    )
    suspend fun updatePrice(playerId: String, newPrice: Long, updatedAt: Long)

    @Insert
    suspend fun insertHistory(history: PriceHistoryEntity)

    @Transaction
    suspend fun savePrice(playerId: String, newPrice: Long, updatedAt: Long) {
        updatePrice(playerId, newPrice, updatedAt)
        insertHistory(
            PriceHistoryEntity(
                playerId = playerId,
                price = newPrice,
                recordedAt = updatedAt
            )
        )
    }
}