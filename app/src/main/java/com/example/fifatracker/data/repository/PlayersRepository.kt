package com.example.fifatracker.data.repository

import com.example.fifatracker.data.model.Player
import kotlinx.coroutines.flow.Flow

internal interface PlayersRepository {
    fun players(): Flow<List<Player>>
    suspend fun getWatchedPlayers(): List<Player>
    suspend fun savePlayers(players: List<Player>)
    suspend fun toggleWatched(playerId: String)
    suspend fun refreshWatchedPrice(
        playerId: String,
        newPrice: Long,
    )
}