package com.example.fifatracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.fifatracker.R
import com.example.fifatracker.data.model.Player
import com.example.fifatracker.formatter.PriceFormatter
import com.example.fifatracker.formatter.TimeFormatter
import java.util.Locale
import kotlin.math.abs

private enum class PlayerFilter { ALL, WATCHED }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FifaTackerScreen(viewModel: FifaTackerViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.message.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(title = {
                Text(stringResource(R.string.fifa_players_title))
            })
        }
    ) { padding ->
        when (val state = uiState) {
            is UiState.InProgress -> CircularProgressIndicator()
            is UiState.Success -> {
                SuccessState(
                    state, padding,
                    refreshNow = viewModel::refreshNow,
                    toggleWatched = viewModel::toggleWatched
                )
            }

            is UiState.Error -> {
                // TODO add error state
            }
        }
    }
}

@Composable
private fun SuccessState(
    state: UiState.Success,
    padding: PaddingValues,
    refreshNow: () -> Unit,
    toggleWatched: (playerId: String) -> Unit
) {
    var filter by rememberSaveable { mutableStateOf(PlayerFilter.ALL) }
    val visiblePlayers = when (filter) {
        PlayerFilter.ALL -> state.players
        PlayerFilter.WATCHED -> state.players.filter { it.isWatched }
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StatusPanel(
                watchedCount = state.watchedCount,
                isRefreshing = state.isRefreshing,
                refreshNow = refreshNow
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filter == PlayerFilter.ALL,
                    onClick = { filter = PlayerFilter.ALL },
                    label = { Text("All") }
                )
                FilterChip(
                    selected = filter == PlayerFilter.WATCHED,
                    onClick = { filter = PlayerFilter.WATCHED },
                    label = { Text("Watched (${state.watchedCount})") }
                )
            }
        }
        if (visiblePlayers.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No watched players")
                }
            }
        } else {
            items(visiblePlayers, key = Player::id) { player ->
                PlayerCard(
                    player = player,
                    onToggleWatched = { toggleWatched(player.id) }
                )
            }
        }
    }
}

@Composable
private fun StatusPanel(
    watchedCount: Int,
    isRefreshing: Boolean,
    refreshNow: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Tracked players: $watchedCount")
            Button(
                onClick = refreshNow,
                enabled = !isRefreshing
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 4.dp))
                    Text("Refresh now")
                }
            }
        }
    }
}

@Composable
private fun PlayerCard(
    player: Player,
    onToggleWatched: () -> Unit
) {
    val change = PriceFormatter.percentChange(
        player.price,
        player.previousPrice
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = player.rating.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Column {
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${player.position} • ${player.club}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = PriceFormatter.format(player.price),
                    style = MaterialTheme.typography.titleMedium
                )

                if (change != null) {
                    val sign = if (change >= 0) "+" else "−"
                    Text(
                        text = "$sign${
                            String.format(
                                Locale.US,
                                "%.1f",
                                abs(change)
                            )
                        }% from previous price",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (change >= 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }

                Text(
                    text = "Updated: ${TimeFormatter.formatTimestamp(player.updatedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onToggleWatched) {
                Icon(
                    imageVector = if (player.isWatched) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (player.isWatched) {
                        "Stop watching"
                    } else {
                        "Watch"
                    },
                    tint = if (player.isWatched) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
