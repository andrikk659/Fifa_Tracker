package com.example.fifatracker.data.api

import com.example.fifatracker.data.model.Players
import retrofit2.http.GET
import retrofit2.http.Query

internal interface FifaApi {

    @GET("get-players")
    suspend fun getPlayers(): Players


    @GET("get-player-price")
    suspend fun getPlayerPrice(
        @Query("id") id: String,
        @Query("current_price") currentPrice: Long,
    ): Long
}