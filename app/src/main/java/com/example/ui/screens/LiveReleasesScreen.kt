package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Movie
import com.example.data.model.TmdbFeedCategory
import com.example.data.remote.LiveFeedState
import com.example.ui.CineNexusViewModel
import com.example.ui.components.CineNexusCard
import com.example.ui.components.LocalPosterReflectionController
import com.example.ui.components.PosterReflectionSlot
import com.example.ui.components.toReflectionSlot
import com.example.ui.theme.EmeraldLive

@Composable
fun LiveReleasesScreen(
    viewModel: CineNexusViewModel,
    onOpenMovie: (Movie) -> Unit,
    onOpenSettings: () -> Unit
) {
    val activeCategory by viewModel.liveCategory.collectAsStateWithLifecycle()
    val feedState by viewModel.liveFeedState.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val watchlistIds = remember(watchlist) { watchlist.map { it.movieId }.toSet() }
    val listState = rememberLazyListState()
    val reflectionController = LocalPosterReflectionController.current

    val displayedMovies = remember(feedState) {
        when (val s = feedState) {
            is LiveFeedState.Live -> s.movies
            is LiveFeedState.OfflineFallback -> s.cachedMovies
            is LiveFeedState.Unconfigured -> s.sampleMovies
            is LiveFeedState.Loading -> emptyList()
        }
    }
    val rowMap = remember(displayedMovies) {
        displayedMovies.chunked(2).associateBy { c -> c.joinToString("_") { it.id } }
    }

    LaunchedEffect(rowMap, listState) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val vh = (layout.viewportEndOffset - layout.viewportStartOffset).coerceAtLeast(1)
            val focalY = layout.viewportEndOffset - vh * 0.22f
            val best = layout.visibleItemsInfo.mapNotNull { info ->
                val pair = rowMap[info.key as? String ?: return@mapNotNull null] ?: return@mapNotNull null
                val cy = info.offset + info.size * 0.5f
                val distNorm = kotlin.math.abs(cy - focalY) / (vh * 0.65f)
                Triple(pair, distNorm, ((cy - focalY) / (vh * 0.5f)).coerceIn(-1f, 1f))
            }.minByOrNull { it.second }
            if (best == null) {
                emptyList<PosterReflectionSlot>() to 0f
            } else {
                val weight = (1f - best.second * 0.55f).coerceIn(0.45f, 1f)
                best.first.mapIndexed { idx, m ->
                    val xFrac = if (best.first.size == 1) 0.5f else if (idx == 0) 0.28f else 0.72f
                    m.toReflectionSlot(xFrac, weight)
                } to best.third
            }
        }.distinctUntilChanged().collect { (slots, shift) ->
            if (slots.isEmpty()) reflectionController.clearSlots()
            else reflectionController.updateSlots(slots, shift)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("live_releases_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("CineNexus Live", style = MaterialTheme.typography.headlineMedium)
                        val isLive = feedState is LiveFeedState.Live
                        Surface(
                            shape = CircleShape,
                            color = if (isLive) EmeraldLive else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(10.dp)
                        ) {}
                    }
                    Text(
                        text = "Global & Indian theatrical feeds via TMDB v3",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { viewModel.loadLiveFeed(activeCategory, 1) },
                    modifier = Modifier.testTag("live_refresh_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", modifier = Modifier.size(16.dp))
                }
            }
        }

        // Category pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TmdbFeedCategory.entries) { category ->
                    FilterChip(
                        selected = category == activeCategory,
                        onClick = { viewModel.loadLiveFeed(category, 1) },
                        label = { Text(category.label) },
                        modifier = Modifier.testTag("live_cat_${category.id}")
                    )
                }
            }
        }

        when (val state = feedState) {
            is LiveFeedState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator()
                            Text("Loading ${activeCategory.label}...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            is LiveFeedState.Unconfigured -> {
                item {
                    CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("TMDB Live Feed Setup Required", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                text = "Add your TMDB API Key or Read Access Token in Settings (encrypted via Android Keystore) to unlock live global releases, trailers, and streaming providers. Showing curated sample titles below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("live_open_settings_button")
                            ) {
                                Text("Configure TMDB in Settings")
                            }
                        }
                    }
                }
                val rows = state.sampleMovies.chunked(2)
                items(rows, key = { c -> c.joinToString("_") { it.id } }) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { movie ->
                            MovieGridCard(
                                movie = movie,
                                rating = movie.effectiveRating(),
                                inWatchlist = movie.id in watchlistIds,
                                onClick = { onOpenMovie(movie) },
                                onToggleWatchlist = { viewModel.toggleWatchlist(movie) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            is LiveFeedState.OfflineFallback -> {
                item {
                    CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Text("Offline / Fallback Mode", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedButton(onClick = { viewModel.loadLiveFeed(activeCategory, 1) }) {
                                Text("Retry Live Sync")
                            }
                        }
                    }
                }
                val rows = state.cachedMovies.chunked(2)
                items(rows, key = { c -> c.joinToString("_") { it.id } }) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { movie ->
                            MovieGridCard(
                                movie = movie,
                                rating = movie.effectiveRating(),
                                inWatchlist = movie.id in watchlistIds,
                                onClick = { onOpenMovie(movie) },
                                onToggleWatchlist = { viewModel.toggleWatchlist(movie) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            is LiveFeedState.Live -> {
                val rows = state.movies.chunked(2)
                items(rows, key = { c -> c.joinToString("_") { it.id } }) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { movie ->
                            MovieGridCard(
                                movie = movie,
                                rating = movie.effectiveRating(),
                                inWatchlist = movie.id in watchlistIds,
                                onClick = { onOpenMovie(movie) },
                                onToggleWatchlist = { viewModel.toggleWatchlist(movie) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                if (state.hasMore) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            OutlinedButton(
                                onClick = { viewModel.loadLiveFeed(activeCategory, state.page + 1) },
                                modifier = Modifier.testTag("live_load_more_button")
                            ) {
                                Text("Load More Releases")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
