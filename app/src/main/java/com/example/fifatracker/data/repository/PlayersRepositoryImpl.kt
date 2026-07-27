package com.example.fifatracker.data.repository

import com.example.fifatracker.data.model.Player
import com.example.fifatracker.data.model.toEntity
import com.example.fifatracker.data.model.toPlayer
import com.example.fifatracker.database.PlayersDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class PlayersRepositoryImpl(
    private val playersDatabase: PlayersDatabase,
) : PlayersRepository {

    val playerDao = playersDatabase.playerDao()

    override fun players(): Flow<List<Player>> {
        return playerDao.players().map { entities ->
            entities.map { it.toPlayer() }
        }
    }

    override suspend fun getWatchedPlayers(): List<Player> {
        return playerDao.getWatchedPlayers().map { it.toPlayer() }
    }

    override suspend fun savePlayers(players: List<Player>) {
        playerDao.savePlayers(players = players.map {
            it.toEntity()
        })
    }

    override suspend fun toggleWatched(playerId: String) {
        playerDao.toggleWatched(playerId)
    }

    override suspend fun refreshWatchedPrice(playerId: String, newPrice: Long) {
        val updatedAt = System.currentTimeMillis()
        playerDao.savePrice(playerId, newPrice, updatedAt)
    }
}