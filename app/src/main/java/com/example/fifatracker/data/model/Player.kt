package com.example.fifatracker.data.model

import com.example.fifatracker.data.entity.PlayerEntity
import kotlinx.serialization.Serializable

@Serializable
internal data class Player(
    val id: String,
    val name: String,
    val rating: Int,
    val position: String,
    val club: String,
    val price: Long,
    val previousPrice: Long? = null,
    val isWatched: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
}

internal fun PlayerEntity.toPlayer(): Player {
    return Player(
        id = id,
        name = name,
        rating = rating,
        position = position,
        club = club,
        price = currentPrice,
        previousPrice = previousPrice,
        isWatched = isWatched,
        updatedAt = updatedAt
    )
}

internal fun Player.toEntity(): PlayerEntity {
    return PlayerEntity(
        id = id,
        name = name,
        rating = rating,
        position = position,
        club = club,
        currentPrice = price,
    )
}