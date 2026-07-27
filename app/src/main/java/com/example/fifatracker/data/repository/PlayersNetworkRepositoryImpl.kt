package com.example.fifatracker.data.repository

import com.example.fifatracker.data.api.FifaApi
import com.example.fifatracker.data.model.Players

internal class PlayersNetworkRepositoryImpl(
    private val fifaApi: FifaApi,
) : PlayersNetworkRepository {
    override suspend fun fetchPlayers(): Players {
        return fifaApi.getPlayers()
    }

    override suspend fun getPlayerPrice(
        playerId: String,
        currentPrice: Long
    ): Long {
        return fifaApi.getPlayerPrice(playerId, currentPrice)
    }
}