package com.example.fifatracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fifatracker.data.model.Player
import com.example.fifatracker.data.repository.PlayersNetworkRepository
import com.example.fifatracker.data.repository.PlayersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

internal sealed interface UiState {
    object InProgress : UiState
    data class Success(
        val players: List<Player>,
        val watchedCount: Int = 0,
        val isRefreshing: Boolean,
    ) : UiState

    data class Error(val message: String) : UiState
}

internal sealed interface LoadState {
    object InProgress : LoadState
    object Success : LoadState
    data class Error(val message: String) : LoadState
}

@HiltViewModel
internal class FifaTackerViewModel @Inject constructor(
    private val playersRepository: PlayersRepository,
    private val playersNetworkRepository: PlayersNetworkRepository,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val loadState = MutableStateFlow<LoadState>(LoadState.InProgress)

    private val _message = MutableSharedFlow<String>()
    val message: SharedFlow<String> = _message

    val uiState: StateFlow<UiState> = combine(
        playersRepository.players(),
        loadState,
        isRefreshing,
        transform = { players, loadState, isRefreshing ->
            when (loadState) {
                is LoadState.InProgress -> UiState.InProgress
                is LoadState.Success -> UiState.Success(
                    players = players,
                    watchedCount = players.filter { it.isWatched }.size,
                    isRefreshing = isRefreshing,
                )

                is LoadState.Error -> UiState.Error(
                    message = loadState.message
                )
            }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = UiState.InProgress
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                loadState.value = LoadState.InProgress
                val players = playersNetworkRepository.fetchPlayers()
                playersRepository.savePlayers(players.players)
                loadState.value = LoadState.Success
            } catch (e: Exception) {
                loadState.value = LoadState.Error(e.message.orEmpty())
            }
        }
    }

    fun toggleWatched(playerId: String) {
        viewModelScope.launch {
            playersRepository.toggleWatched(playerId)
        }
    }

    fun refreshNow() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                val watchedPlayers = playersRepository.getWatchedPlayers()
                if (watchedPlayers.isNotEmpty()) {
                    watchedPlayers.forEach {
                        val newPrice = playersNetworkRepository.getPlayerPrice(
                            it.id,
                            it.price
                        )
                        playersRepository.refreshWatchedPrice(it.id, newPrice)
                    }
                    _message.emit("Refreshed ${watchedPlayers.size} players")
                } else {
                    _message.emit("Select at least one player")
                }
            } catch (_: Exception) {
                _message.emit("Unable to refresh price")
            }
            isRefreshing.value = false
        }
    }
}