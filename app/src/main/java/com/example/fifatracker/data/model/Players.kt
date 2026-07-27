package com.example.fifatracker.data.model

import kotlinx.serialization.Serializable

@Serializable
internal data class Players(
    val players: List<Player>,
) {
}