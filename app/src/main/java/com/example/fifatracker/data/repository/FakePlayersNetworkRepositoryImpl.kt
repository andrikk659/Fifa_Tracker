package com.example.fifatracker.data.repository

import com.example.fifatracker.data.model.Player
import com.example.fifatracker.data.model.Players
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.roundToLong
import kotlin.random.Random

internal class FakePlayersNetworkRepositoryImpl : PlayersNetworkRepository {
    override suspend fun fetchPlayers(): Players {
        return Players(
            listOf(
                Player("mbappe-gold", "Kylian Mbappé", 91, "ST", "Real Madrid", 1_250_000),
                Player("haaland-gold", "Erling Haaland", 90, "ST", "Manchester City", 180_000),
                Player("bellingham-gold", "Jude Bellingham", 90, "CAM", "Real Madrid", 210_000),
                Player("vinicius-gold", "Vini Jr.", 89, "LW", "Real Madrid", 325_000),
                Player("rodri-gold", "Rodri", 91, "CDM", "Manchester City", 64_000),
                Player("bonmati-gold", "Aitana Bonmatí", 91, "CM", "FC Barcelona", 72_000),
                Player("salah-gold", "Mohamed Salah", 89, "RW", "Liverpool", 88_000),
                Player("yamal-gold", "Lamine Yamal", 86, "RW", "FC Barcelona", 95_000)
            )
        )
    }

    override suspend fun getPlayerPrice(playerId: String, currentPrice: Long): Long {
        delay(120)
        val multiplier = 1.0 + Random.nextDouble(from = -0.03, until = 0.03)
        val raw = max(200L, (currentPrice * multiplier).roundToLong())
        return roundToMarketStep(raw)
    }

    private fun roundToMarketStep(price: Long): Long {
        val step = when {
            price >= 100_000 -> 1_000L
            price >= 10_000 -> 250L
            price >= 1_000 -> 100L
            else -> 50L
        }
        return ((price + step / 2) / step) * step
    }
}