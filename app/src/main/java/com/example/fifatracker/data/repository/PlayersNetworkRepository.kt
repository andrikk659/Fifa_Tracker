package com.example.fifatracker.data.repository

import com.example.fifatracker.data.model.Players

internal interface PlayersNetworkRepository {
    suspend fun fetchPlayers(): Players
    suspend fun getPlayerPrice(playerId: String, currentPrice: Long): Long
}