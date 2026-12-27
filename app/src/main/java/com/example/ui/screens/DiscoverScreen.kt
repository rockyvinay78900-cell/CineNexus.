package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.CuratedCatalogData
import com.example.data.model.Movie
import com.example.data.model.Person
import com.example.data.model.SortOption
import com.example.ui.CineNexusViewModel
import com.example.ui.components.CardMorphKind
import com.example.ui.components.CineNexusCard
import com.example.ui.components.EditorialPoster
import com.example.ui.components.LocalCardMorphController
import com.example.ui.components.LocalPosterReflectionController
import com.example.ui.components.PersonAvatar
import com.example.ui.components.RatingPill
import com.example.ui.components.morphOriginCard
import com.example.ui.components.toReflectionSlot

@Composable
fun DiscoverScreen(
    viewModel: CineNexusViewModel,
    onOpenMovie: (Movie) -> Unit,
    onOpenPerson: (Person) -> Unit,
    onOpenUpcomingAlerts: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAiStudio: () -> Unit
) {
    val filter by viewModel.discoverFilter.collectAsStateWithLifecycle()
    val movies by viewModel.filteredCuratedMovies.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val alerts by viewModel.upcomingAlerts.collectAsStateWithLifecycle()
    val smartFilters by viewModel.savedSmartFilters.collectAsStateWithLifecycle()
    val globalSearch by viewModel.globalSearchResult.collectAsStateWithLifecycle()
    val aiStudio by viewModel.aiStudio.collectAsStateWithLifecycle()
    val userReviews by viewModel.userReviews.collectAsStateWithLifecycle()
    val enrichedMovies by viewModel.enrichedMovieCache.collectAsStateWithLifecycle()
    val creds by viewModel.credentialsStatus.collectAsStateWithLifecycle()
    val artworkHydrating by viewModel.artworkHydrating.collectAsStateWithLifecycle()
    val artworkHydratedCount by viewModel.artworkHydratedCount.collectAsStateWithLifecycle()

    val watchlistIds = remember(watchlist) { watchlist.map { it.movieId }.toSet() }
    val featuredMovies = remember(enrichedMovies) {
        CuratedCatalogData.curatedMovies
            .filter { it.featured }
            .map { m -> enrichedMovies[m.id] ?: m }
    }
    val movieByRowKey = remember(movies) {
        movies.chunked(2).associateBy { chunk -> chunk.joinToString("_") { it.id } }
    }
    val listState = rememberLazyListState()
    val heroRowState = rememberLazyListState()
    val reflectionController = LocalPosterReflectionController.current

    // Sync active Hero Spotlight poster palette & artwork into the floating tab bar glow
    LaunchedEffect(featuredMovies, heroRowState) {
        if (featuredMovies.isNotEmpty()) {
            reflectionController.updateHero(featuredMovies.first())
        }
        snapshotFlow {
            val layout = heroRowState.layoutInfo
            val targetX = layout.viewportStartOffset + (layout.viewportEndOffset - layout.viewportStartOffset) * 0.35f
            layout.visibleItemsInfo.minByOrNull { item ->
                kotlin.math.abs((item.offset + item.size * 0.5f) - targetX)
            }?.index ?: 0
        }.distinctUntilChanged().collect { idx ->
            featuredMovies.getOrNull(idx)?.let { reflectionController.updateHero(it) }
        }
    }

    // Track visible movie poster rows crossing the lower focal band above the floating tab bar
    LaunchedEffect(movieByRowKey, listState) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val viewportHeight = (layout.viewportEndOffset - layout.viewportStartOffset).coerceAtLeast(1)
            val focalY = layout.viewportEndOffset - viewportHeight * 0.22f
            val rowCandidates = layout.visibleItemsInfo.mapNotNull { info ->
                val rowMovies = movieByRowKey[info.key as? String ?: return@mapNotNull null] ?: return@mapNotNull null
                val centerY = info.offset + info.size * 0.5f
                val distNorm = kotlin.math.abs(centerY - focalY) / (viewportHeight * 0.65f)
                Triple(rowMovies, distNorm, ((centerY - focalY) / (viewportHeight * 0.5f)).coerceIn(-1f, 1f))
            }.sortedBy { it.second }

            val best = rowCandidates.firstOrNull()
            if (best == null) {
                emptyList<com.example.ui.components.PosterReflectionSlot>() to 0f
            } else {
                val (rowMovies, distNorm, shiftFrac) = best
                val weight = (1f - distNorm * 0.55f).coerceIn(0.42f, 1f)
                val slots = rowMovies.mapIndexed { idx, movie ->
                    val xFrac = if (rowMovies.size == 1) 0.5f else if (idx == 0) 0.28f else 0.72f
                    movie.toReflectionSlot(centerXFraction = xFrac, weight = weight)
                }
                slots to shiftFrac
            }
        }.distinctUntilChanged().collect { (slots, shiftFrac) ->
            if (slots.isEmpty()) {
                reflectionController.clearSlots()
            } else {
                reflectionController.updateSlots(slots, shiftFrac)
            }
        }
    }

    var sortMenuExpanded by remember { mutableStateOf(false) }
    var langMenuExpanded by remember { mutableStateOf(false) }
    var selectedMood by remember { mutableStateOf("Epic Action") }

    val voiceSearchLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.updateSearchQuery(spoken)
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("discover_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Masthead Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Cine",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Nexus",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "Editorial Cinema Archive • Ratings & Cast",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onOpenUpcomingAlerts,
                        modifier = Modifier.testTag("header_alerts_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (alerts.isNotEmpty()) {
                                    Badge { Text(alerts.size.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Upcoming Alerts")
                        }
                    }
                    IconButton(
                        onClick = onOpenAiStudio,
                        modifier = Modifier.testTag("header_ai_button")
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = "Open AI Studio",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("header_settings_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            }
        }

        // TMDB Poster Setup / Hydration Status Banner
        if (!creds.hasTmdbKeyOrToken) {
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.Key,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Showing Editorial Art Posters",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Add your TMDB key in Settings to auto-load real movie posters & cast photos.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onOpenSettings,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("discover_configure_tmdb_button")
                        ) {
                            Text("Add Key", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        } else if (artworkHydrating) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text(
                        text = "Loading TMDB posters ($artworkHydratedCount / ${CuratedCatalogData.curatedMovies.size})...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Global Search + AI Smart Search + Voice Search
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = filter.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input"),
                    placeholder = {
                        Text("Search movies, cast, or ask AI (e.g. tense thriller)...", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (filter.searchQuery.isNotBlank()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                            IconButton(
                                onClick = {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Search CineNexus movies or cast")
                                    }
                                    runCatching { voiceSearchLauncher.launch(intent) }
                                        .onFailure { viewModel.postBanner("Voice search recognizer unavailable on this device.") }
                                },
                                modifier = Modifier.testTag("discover_voice_search_button")
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = "Voice search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                // AI Smart Search action row when query typed
                if (filter.searchQuery.trim().length >= 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { viewModel.runAiSmartSearch(filter.searchQuery, saveShortcut = false) },
                            enabled = !filter.smartSearchLoading,
                            modifier = Modifier.testTag("ai_smart_search_button")
                        ) {
                            if (filter.smartSearchLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(Modifier.width(6.dp))
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                            }
                            Text("AI Smart Filter")
                        }
                        OutlinedButton(
                            onClick = { viewModel.runAiSmartSearch(filter.searchQuery, saveShortcut = true) },
                            enabled = !filter.smartSearchLoading,
                            modifier = Modifier.testTag("save_smart_filter_button")
                        ) {
                            Text("Save Shortcut")
                        }
                    }
                }

                // Active AI Smart Filter banner or error
                filter.activeSmartFilter?.let { active ->
                    CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI Smart Filter: ${active.label}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = listOfNotNull(
                                        active.genre.takeIf { it != "All" },
                                        active.language.takeIf { it != "All" },
                                        active.minRating.takeIf { it > 0.0 }?.let { "Rating ≥ $it" },
                                        active.maxRuntime.takeIf { it > 0 }?.let { "≤ ${it}m" }
                                    ).joinToString(" • ").ifBlank { "All criteria active" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { viewModel.clearActiveSmartFilter() }) {
                                Text("Clear")
                            }
                        }
                    }
                }

                filter.smartSearchError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // Saved Smart Filter Shortcuts
                if (smartFilters.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(smartFilters, key = { it.filterId }) { sf ->
                            AssistChip(
                                onClick = { viewModel.applySavedSmartFilter(sf) },
                                label = { Text(sf.label) },
                                leadingIcon = {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Delete shortcut",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { viewModel.deleteSmartFilter(sf.filterId) }
                                    )
                                }
                            )
                        }
                    }
                }

                // Instant Search Results Card when searching
                val searchRes = globalSearch
                if (searchRes != null && filter.searchQuery.trim().length >= 2 && filter.activeSmartFilter == null) {
                    CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (searchRes.isLive) "Live Global Matches" else "Curated Matches",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${searchRes.movies.size} films • ${searchRes.people.size} people",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            searchRes.statusMessage?.let { msg ->
                                Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            searchRes.movies.take(4).forEach { m ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenMovie(m) }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    EditorialPoster(
                                        title = m.title,
                                        year = m.year,
                                        language = m.language,
                                        posterUrl = m.posterUrl,
                                        posterTheme = m.posterTheme,
                                        modifier = Modifier.width(42.dp),
                                        cornerRadius = 8.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${m.year} • ${m.language} • ${m.genres.take(2).joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    RatingPill(m.effectiveRating())
                                }
                            }
                            if (searchRes.people.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(searchRes.people.take(5), key = { it.id }) { person ->
                                        AssistChip(
                                            onClick = { onOpenPerson(person) },
                                            label = { Text(person.name) },
                                            leadingIcon = {
                                                PersonAvatar(name = person.name, profileUrl = person.profileUrl, size = 22.dp)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Spotlight Carousel
        if (filter.searchQuery.isBlank() && filter.activeSmartFilter == null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Featured Spotlight",
                        style = MaterialTheme.typography.titleLarge
                    )
                    LazyRow(
                        state = heroRowState,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(featuredMovies, key = { it.id }) { movie ->
                            FeaturedSpotlightCard(
                                movie = movie,
                                rating = movie.effectiveRating(userReviews.filter { it.movieId == movie.id }),
                                inWatchlist = movie.id in watchlistIds,
                                onClick = { onOpenMovie(movie) },
                                onToggleWatchlist = { viewModel.toggleWatchlist(movie) }
                            )
                        }
                    }
                }
            }

            // Inline AI Picks For You Shelf
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text("AI Picks For You", style = MaterialTheme.typography.titleMedium)
                            }
                            TextButton(onClick = onOpenAiStudio) {
                                Text("Open Studio")
                            }
                        }

                        val moods = listOf("Epic Action", "Mind-Bending Sci-Fi", "Heartfelt & Cozy", "Gripping Thriller")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(moods) { mood ->
                                FilterChip(
                                    selected = selectedMood == mood,
                                    onClick = {
                                        selectedMood = mood
                                        viewModel.requestMoodRecommendations(mood, "All", 0)
                                    },
                                    label = { Text(mood) }
                                )
                            }
                        }

                        if (aiStudio.moodLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("Curating mood picks with AI...", style = MaterialTheme.typography.bodySmall)
                            }
                        } else if (aiStudio.moodError != null) {
                            Text(
                                text = aiStudio.moodError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else if (aiStudio.moodPicks.isEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tap any mood above to generate tailored recommendations.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = { viewModel.requestMoodRecommendations(selectedMood, "All", 0) },
                                    modifier = Modifier.testTag("discover_generate_mood_picks_button")
                                ) {
                                    Text("Generate")
                                }
                            }
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(aiStudio.moodPicks, key = { it.movieId }) { pick ->
                                    val movie = CuratedCatalogData.getMovieById(pick.movieId)
                                    Surface(
                                        modifier = Modifier
                                            .width(210.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { movie?.let(onOpenMovie) },
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(pick.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                Text("${pick.matchScore}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            }
                                            Text(pick.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Catalog Controls: Heading, Language, Sort, Genre Pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Curated Catalog", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Showing ${movies.size} of ${CuratedCatalogData.curatedMovies.size} films",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box {
                            OutlinedButton(
                                onClick = { langMenuExpanded = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("language_filter_button")
                            ) {
                                Text(if (filter.selectedLanguage == "All") "Language" else filter.selectedLanguage, style = MaterialTheme.typography.labelMedium)
                            }
                            DropdownMenu(expanded = langMenuExpanded, onDismissRequest = { langMenuExpanded = false }) {
                                CuratedCatalogData.allLanguages.forEach { lang ->
                                    DropdownMenuItem(
                                        text = { Text(lang) },
                                        onClick = {
                                            viewModel.selectLanguage(lang)
                                            langMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Box {
                            OutlinedButton(
                                onClick = { sortMenuExpanded = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("sort_filter_button")
                            ) {
                                Icon(Icons.Default.Sort, contentDescription = "Sort", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sort", style = MaterialTheme.typography.labelMedium)
                            }
                            DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                                SortOption.entries.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text(opt.label) },
                                        onClick = {
                                            viewModel.selectSort(opt)
                                            sortMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CuratedCatalogData.allGenres) { genre ->
                        FilterChip(
                            selected = filter.selectedGenre == genre,
                            onClick = { viewModel.selectGenre(genre) },
                            label = { Text(genre) }
                        )
                    }
                }
            }
        }

        // Empty state or 2-column movie grid
        if (movies.isEmpty()) {
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No films match these filters", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Try clearing a genre, language, or AI Smart Filter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = {
                            viewModel.selectGenre("All")
                            viewModel.selectLanguage("All")
                            viewModel.updateSearchQuery("")
                        }) {
                            Text("Reset Filters")
                        }
                    }
                }
            }
        } else {
            val rows = movies.chunked(2)
            items(rows, key = { chunk -> chunk.joinToString("_") { it.id } }) { rowMovies ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowMovies.forEach { movie ->
                        MovieGridCard(
                            movie = movie,
                            rating = movie.effectiveRating(userReviews.filter { it.movieId == movie.id }),
                            inWatchlist = movie.id in watchlistIds,
                            onClick = { onOpenMovie(movie) },
                            onToggleWatchlist = { viewModel.toggleWatchlist(movie) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowMovies.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun FeaturedSpotlightCard(
    movie: Movie,
    rating: Double,
    inWatchlist: Boolean,
    onClick: () -> Unit,
    onToggleWatchlist: () -> Unit
) {
    val morphController = LocalCardMorphController.current
    CineNexusCard(
        modifier = Modifier
            .width(305.dp)
            .morphOriginCard(morphController, CardMorphKind.MOVIE, movie.id)
            .testTag("featured_card_${movie.id}"),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorialPoster(
                title = movie.title,
                year = movie.year,
                language = movie.language,
                posterUrl = movie.posterUrl,
                posterTheme = movie.posterTheme,
                modifier = Modifier.width(102.dp),
                cornerRadius = 12.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = if (movie.isUpcoming) "UPCOMING" else movie.language.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    RatingPill(rating)
                }
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = movie.tagline.ifBlank { movie.synopsis },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${movie.year} • ${movie.runtime}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconButton(onClick = onToggleWatchlist, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (inWatchlist) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Toggle watchlist",
                            tint = if (inWatchlist) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MovieGridCard(
    movie: Movie,
    rating: Double,
    inWatchlist: Boolean,
    onClick: () -> Unit,
    onToggleWatchlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val morphController = LocalCardMorphController.current
    CineNexusCard(
        modifier = modifier
            .morphOriginCard(morphController, CardMorphKind.MOVIE, movie.id)
            .testTag("movie_card_${movie.id}"),
        onClick = onClick
    ) {
        Box {
            EditorialPoster(
                title = movie.title,
                year = movie.year,
                language = movie.language,
                posterUrl = movie.posterUrl,
                posterTheme = movie.posterTheme,
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 0.dp
            )
            Surface(
                onClick = onToggleWatchlist,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(36.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (inWatchlist) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (inWatchlist) "Remove from watchlist" else "Add to watchlist",
                        tint = if (inWatchlist) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${movie.year} • ${movie.language}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = movie.genres.firstOrNull() ?: "Cinema",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                RatingPill(rating)
            }
        }
    }
}
