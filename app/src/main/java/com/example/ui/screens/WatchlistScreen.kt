package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.CuratedCatalogData
import com.example.data.model.PosterTheme
import com.example.data.model.WatchlistEntry
import com.example.ui.CineNexusViewModel
import com.example.ui.components.CardMorphKind
import com.example.ui.components.CinemaFormatters
import com.example.ui.components.CineNexusCard
import com.example.ui.components.EditorialPoster
import com.example.ui.components.LocalCardMorphController
import com.example.ui.components.LocalPosterReflectionController
import com.example.ui.components.PosterReflectionSlot
import com.example.ui.components.RatingPill
import com.example.ui.components.morphOriginCard
import com.example.ui.components.toReflectionSlot
import com.example.ui.theme.EmeraldLive

@Composable
fun WatchlistScreen(
    viewModel: CineNexusViewModel,
    onOpenMovieById: (String) -> Unit
) {
    val context = LocalContext.current
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val account by viewModel.account.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val enrichedMovies by viewModel.enrichedMovieCache.collectAsStateWithLifecycle()

    var groupedView by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val reflectionController = LocalPosterReflectionController.current

    val entryById = remember(watchlist) { watchlist.associateBy { it.movieId } }
    LaunchedEffect(entryById, enrichedMovies, listState) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val vh = (layout.viewportEndOffset - layout.viewportStartOffset).coerceAtLeast(1)
            val focalY = layout.viewportEndOffset - vh * 0.22f
            val visibleEntries = layout.visibleItemsInfo.mapNotNull { info ->
                val rawKey = (info.key as? String)?.removePrefix("grp_") ?: return@mapNotNull null
                val entry = entryById[rawKey] ?: return@mapNotNull null
                val cy = info.offset + info.size * 0.5f
                val distNorm = kotlin.math.abs(cy - focalY) / (vh * 0.65f)
                Triple(entry, distNorm, ((cy - focalY) / (vh * 0.5f)).coerceIn(-1f, 1f))
            }.sortedBy { it.second }.take(3)

            if (visibleEntries.isEmpty()) {
                emptyList<PosterReflectionSlot>() to 0f
            } else {
                val slots = visibleEntries.mapIndexed { idx, (entry, distNorm, _) ->
                    val curated = CuratedCatalogData.getMovieById(entry.movieId)
                    val theme = curated?.posterTheme ?: PosterTheme(0xFFFEE2E2, 0xFFFECACA, 0xFFBE123C, 0xFF7F1D1D, "cinema")
                    val resolvedPoster = entry.posterUrl.ifBlank { enrichedMovies[entry.movieId]?.posterUrl ?: "" }
                    val weight = (1f - distNorm * 0.55f).coerceIn(0.40f, 1f)
                    val xFrac = if (visibleEntries.size == 1) 0.5f else idx.toFloat() / (visibleEntries.size - 1)
                    entry.toReflectionSlot(theme, resolvedPoster, xFrac, weight)
                }
                slots to visibleEntries.first().third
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
            .testTag("watchlist_screen"),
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
                    Text("My Watchlist", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${watchlist.size} saved title${if (watchlist.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !groupedView,
                        onClick = { groupedView = false },
                        label = { Text("Flat") },
                        leadingIcon = { Icon(Icons.Default.GridView, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("watchlist_flat_toggle")
                    )
                    FilterChip(
                        selected = groupedView,
                        onClick = { groupedView = true },
                        label = { Text("Groups") },
                        leadingIcon = { Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("watchlist_grouped_toggle")
                    )
                }
            }
        }

        // Cloud Sync / Guest Banner
        item {
            CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (account != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, tint = EmeraldLive)
                            Column {
                                Text("Cloud Sync Active", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Synced with ${account?.email?.ifBlank { account?.displayName } ?: "Google"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Guest Mode (Stored Locally)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Sign in with Google to back up your watchlist & reviews to Firebase Firestore.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.signInWithGoogle(context) },
                            enabled = !authBusy,
                            modifier = Modifier.testTag("watchlist_google_signin_button")
                        ) {
                            Text("Sign In")
                        }
                    }
                }
            }
        }

        if (watchlist.isEmpty()) {
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("Your watchlist is empty", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Tap the bookmark icon on any curated or live movie to save it here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (!groupedView) {
            items(watchlist, key = { it.movieId }) { entry ->
                val resolvedPoster = entry.posterUrl.ifBlank { enrichedMovies[entry.movieId]?.posterUrl ?: "" }
                WatchlistRowCard(
                    entry = entry.copy(posterUrl = resolvedPoster),
                    onClick = { onOpenMovieById(entry.movieId) },
                    onRemove = { viewModel.removeFromWatchlist(entry.movieId) }
                )
            }
        } else {
            val grouped = watchlist.groupBy { CinemaFormatters.smartGroupForWatchlist(it) }
            grouped.forEach { (groupTitle, itemsInGroup) ->
                item(key = "header_$groupTitle") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(groupTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "${itemsInGroup.size}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                items(itemsInGroup, key = { "grp_${it.movieId}" }) { entry ->
                    val resolvedPoster = entry.posterUrl.ifBlank { enrichedMovies[entry.movieId]?.posterUrl ?: "" }
                    WatchlistRowCard(
                        entry = entry.copy(posterUrl = resolvedPoster),
                        onClick = { onOpenMovieById(entry.movieId) },
                        onRemove = { viewModel.removeFromWatchlist(entry.movieId) }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun WatchlistRowCard(
    entry: WatchlistEntry,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val curated = remember(entry.movieId) { CuratedCatalogData.getMovieById(entry.movieId) }
    val posterTheme = curated?.posterTheme ?: PosterTheme(0xFFFEE2E2, 0xFFFECACA, 0xFFBE123C, 0xFF7F1D1D, "cinema")
    val morphController = LocalCardMorphController.current

    CineNexusCard(
        modifier = Modifier
            .fillMaxWidth()
            .morphOriginCard(morphController, CardMorphKind.MOVIE, entry.movieId)
            .testTag("watchlist_item_${entry.movieId}"),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorialPoster(
                title = entry.title,
                year = entry.year,
                language = entry.language,
                posterUrl = entry.posterUrl,
                posterTheme = posterTheme,
                modifier = Modifier.width(56.dp),
                cornerRadius = 8.dp
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(entry.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${entry.year} • ${entry.language} • ${entry.genres.take(2).joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                RatingPill(entry.rating)
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("watchlist_remove_${entry.movieId}")
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove from watchlist")
            }
        }
    }
}
