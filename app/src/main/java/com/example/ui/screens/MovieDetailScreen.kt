package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.VideoTrailer
import com.example.ui.CineNexusViewModel
import com.example.ui.components.CinemaFormatters
import com.example.ui.components.CineNexusCard
import com.example.ui.components.EditorialPoster
import com.example.ui.components.InAppYouTubePlayerModal
import com.example.ui.components.PersonAvatar
import com.example.ui.components.RatingPill
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    viewModel: CineNexusViewModel,
    onBack: () -> Unit,
    onOpenPerson: (personId: String, name: String, role: String, profileUrl: String) -> Unit
) {
    val context = LocalContext.current
    val movie by viewModel.selectedMovie.collectAsStateWithLifecycle()
    val detailLoading by viewModel.movieDetailLoading.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val alerts by viewModel.upcomingAlerts.collectAsStateWithLifecycle()
    val allUserReviews by viewModel.userReviews.collectAsStateWithLifecycle()
    val helpfulIds by viewModel.helpfulVoteIds.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val account by viewModel.account.collectAsStateWithLifecycle()
    val aiConsensus by viewModel.aiConsensusText.collectAsStateWithLifecycle()
    val aiConsensusLoading by viewModel.aiConsensusLoading.collectAsStateWithLifecycle()
    val aiDraftLoading by viewModel.aiDraftReviewLoading.collectAsStateWithLifecycle()

    var lightboxImageUrl by remember { mutableStateOf<String?>(null) }
    var activeTrailer by remember { mutableStateOf<VideoTrailer?>(null) }
    var draftRating by remember { mutableFloatStateOf(9f) }
    var draftAuthor by remember { mutableStateOf("") }
    var draftText by remember { mutableStateOf("") }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    val currentMovie = movie
    if (currentMovie == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (detailLoading) CircularProgressIndicator() else Text("Select a movie to view details.")
        }
        return
    }

    val inWatchlist = watchlist.any { it.movieId == currentMovie.id }
    val isTracked = alerts.any { it.movieId == currentMovie.id }
    val movieUserReviews = allUserReviews.filter { it.movieId == currentMovie.id }
    val allReviews = movieUserReviews + currentMovie.reviews
    val effectiveRating = currentMovie.effectiveRating(movieUserReviews)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("movie_detail_screen")
    ) {
        TopAppBar(
            title = { Text(currentMovie.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("movie_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(
                    onClick = { viewModel.toggleUpcomingAlert(currentMovie) },
                    modifier = Modifier.testTag("movie_detail_alert_toggle")
                ) {
                    Icon(
                        imageVector = if (isTracked) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                        contentDescription = if (isTracked) "Stop tracking release" else "Track release alerts",
                        tint = if (isTracked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleWatchlist(currentMovie) },
                    modifier = Modifier.testTag("movie_detail_watchlist_toggle")
                ) {
                    Icon(
                        imageVector = if (inWatchlist) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (inWatchlist) "Remove from watchlist" else "Add to watchlist",
                        tint = if (inWatchlist) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Poster & Core Metadata
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        EditorialPoster(
                            title = currentMovie.title,
                            year = currentMovie.year,
                            language = currentMovie.language,
                            posterUrl = currentMovie.posterUrl,
                            posterTheme = currentMovie.posterTheme,
                            modifier = Modifier
                                .width(124.dp)
                                .clickable {
                                    if (currentMovie.posterUrl.isNotBlank()) lightboxImageUrl = currentMovie.posterUrl
                                },
                            cornerRadius = 14.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RatingPill(effectiveRating)
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = currentMovie.releaseStatus,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(currentMovie.title, style = MaterialTheme.typography.headlineSmall)
                            if (currentMovie.tagline.isNotBlank()) {
                                Text(
                                    text = "\"${currentMovie.tagline}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "${currentMovie.year} • ${currentMovie.runtime} • ${currentMovie.language}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (currentMovie.isUpcoming && currentMovie.releaseDate.isNotBlank()) {
                                Text(
                                    text = CinemaFormatters.countdownLabel(currentMovie.releaseDate),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }

                    // Genres strip
                    LazyRow(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(currentMovie.genres) { genre ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = genre,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Synopsis
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Synopsis", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = currentMovie.synopsis.ifBlank { "No synopsis available yet." },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Scene Gallery (when TMDB backdrops exist)
            if (currentMovie.galleryUrls.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Scene Gallery", style = MaterialTheme.typography.titleMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(currentMovie.galleryUrls) { url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Film still",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(220.dp)
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { lightboxImageUrl = url }
                                )
                            }
                        }
                    }
                }
            }

            // Trailers & Clips
            if (currentMovie.trailers.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Official Trailers & Clips", style = MaterialTheme.typography.titleMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(currentMovie.trailers, key = { it.key }) { trailer ->
                                CineNexusCard(
                                    onClick = {
                                        activeTrailer = trailer
                                    },
                                    modifier = Modifier
                                        .width(220.dp)
                                        .testTag("trailer_card_${trailer.key}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                    ) {
                                        AsyncImage(
                                            model = trailer.thumbnailUrl,
                                            contentDescription = trailer.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            modifier = Modifier.align(Alignment.Center),
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color.Black.copy(alpha = 0.65f)
                                        ) {
                                            Icon(
                                                Icons.Default.PlayArrow,
                                                contentDescription = "Play trailer",
                                                tint = Color.White,
                                                modifier = Modifier.padding(10.dp).size(26.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(trailer.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(trailer.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Where to Watch (OTT Providers)
            currentMovie.watchProviders?.takeIf { it.hasAny }?.let { wp ->
                item {
                    CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Where to Watch (${wp.region})", style = MaterialTheme.typography.titleMedium)
                                Text("Change region in Settings", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (wp.stream.isNotEmpty()) {
                                Text("Stream", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(wp.stream, key = { "${it.providerId}_${it.name}" }) { p ->
                                        AssistChip(onClick = {}, label = { Text(p.name) })
                                    }
                                }
                            }
                            if (wp.rent.isNotEmpty() || wp.buy.isNotEmpty()) {
                                Text("Rent / Buy", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items((wp.rent + wp.buy).distinctBy { it.name }) { p ->
                                        AssistChip(onClick = {}, label = { Text(p.name) })
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Box Office & Production Dossier with USD / INR Toggle
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Box Office & Production", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = prefs.currency == "USD",
                                    onClick = { viewModel.setCurrency("USD") },
                                    label = { Text("USD $") }
                                )
                                FilterChip(
                                    selected = prefs.currency == "INR",
                                    onClick = { viewModel.setCurrency("INR") },
                                    label = { Text("INR ₹") }
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricTile(
                                label = "Budget",
                                value = CinemaFormatters.formatMoney(currentMovie.budget, prefs.currency),
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = "Worldwide Gross",
                                value = CinemaFormatters.formatMoney(currentMovie.revenue, prefs.currency),
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = "ROI",
                                value = CinemaFormatters.formatRoi(currentMovie.budget, currentMovie.revenue),
                                modifier = Modifier.weight(0.75f)
                            )
                        }

                        if (currentMovie.studios.isNotEmpty()) {
                            Text(
                                text = "Studios: ${currentMovie.studios.joinToString(", ") { it.name }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (currentMovie.productionCountries.isNotEmpty()) {
                            Text(
                                text = "Countries: ${currentMovie.productionCountries.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Director, Producers & Cast
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Director, Producers & Cast", style = MaterialTheme.typography.titleMedium)
                    if (currentMovie.directorName.isNotBlank()) {
                        CineNexusCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onOpenPerson(
                                    currentMovie.directorId ?: "dir_${currentMovie.directorName}",
                                    currentMovie.directorName,
                                    "Director",
                                    ""
                                )
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PersonAvatar(name = currentMovie.directorName, profileUrl = "", size = 46.dp)
                                Column {
                                    Text("DIRECTOR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(currentMovie.directorName, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }

                    if (currentMovie.producers.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(currentMovie.producers, key = { "${it.personId}_${it.name}" }) { prod ->
                                AssistChip(
                                    onClick = { onOpenPerson(prod.personId, prod.name, "Producer", prod.profileUrl) },
                                    label = { Text("${prod.name} (Producer)") }
                                )
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(currentMovie.cast, key = { "${it.personId}_${it.name}" }) { member ->
                            CineNexusCard(
                                modifier = Modifier.width(136.dp),
                                onClick = { onOpenPerson(member.personId, member.name, "Actor", member.profileUrl) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PersonAvatar(name = member.name, profileUrl = member.profileUrl, size = 56.dp)
                                    Text(member.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(member.character, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            // AI Review Consensus Card
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text("AI Critic Consensus", style = MaterialTheme.typography.titleMedium)
                            }
                            if (!aiConsensus.isNullOrBlank()) {
                                IconButton(onClick = {
                                    tts?.speak(aiConsensus, TextToSpeech.QUEUE_FLUSH, null, "consensus")
                                }) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Listen to consensus")
                                }
                            }
                        }
                        if (aiConsensusLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("Synthesizing audience & critic sentiment...", style = MaterialTheme.typography.bodySmall)
                            }
                        } else if (!aiConsensus.isNullOrBlank()) {
                            Text(aiConsensus ?: "", style = MaterialTheme.typography.bodyMedium)
                        } else {
                            OutlinedButton(
                                onClick = { viewModel.generateMovieConsensus(currentMovie) },
                                modifier = Modifier.testTag("generate_consensus_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Generate AI Consensus")
                            }
                        }
                    }
                }
            }

            // Rating Distribution & Write a Review
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Ratings & Write a Review", style = MaterialTheme.typography.titleMedium)

                        if (allReviews.isNotEmpty()) {
                            val total = allReviews.size.toFloat()
                            val buckets = listOf(
                                "9–10 ★" to allReviews.count { it.rating >= 9 },
                                "7–8 ★" to allReviews.count { it.rating in 7..8 },
                                "5–6 ★" to allReviews.count { it.rating in 5..6 },
                                "1–4 ★" to allReviews.count { it.rating <= 4 }
                            )
                            buckets.forEach { (label, count) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(46.dp))
                                    LinearProgressIndicator(
                                        progress = { if (total > 0f) count / total else 0f },
                                        modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(4.dp))
                                    )
                                    Text(count.toString(), style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(24.dp))
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "Your Score: ${draftRating.roundToInt()} / 10",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Slider(
                                value = draftRating,
                                onValueChange = { draftRating = it },
                                valueRange = 1f..10f,
                                steps = 8
                            )
                        }

                        if (account == null) {
                            OutlinedTextField(
                                value = draftAuthor,
                                onValueChange = { draftAuthor = it },
                                label = { Text("Your Name (Guest Mode)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = draftText,
                            onValueChange = { draftText = it },
                            label = { Text("Your review or brief notes for AI Co-Writer") },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("review_comment_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.draftReviewWithAi(
                                        movie = currentMovie,
                                        rating = draftRating.roundToInt(),
                                        notes = draftText
                                    ) { drafted -> draftText = drafted }
                                },
                                enabled = !aiDraftLoading,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_draft_review_button")
                            ) {
                                if (aiDraftLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("AI Co-Writer")
                                }
                            }
                            Button(
                                onClick = {
                                    viewModel.submitReview(currentMovie, draftRating.roundToInt(), draftText, draftAuthor)
                                    draftText = ""
                                },
                                enabled = draftText.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("submit_review_button")
                            ) {
                                Text("Publish Review")
                            }
                        }
                    }
                }
            }

            // Reviews List
            item {
                Text("Reviews (${allReviews.size})", style = MaterialTheme.typography.titleMedium)
            }

            if (allReviews.isEmpty()) {
                item {
                    Text(
                        text = "No reviews yet. Be the first to rate and review ${currentMovie.title}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(allReviews, key = { it.id }) { rev ->
                    val voted = rev.id in helpfulIds
                    CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rev.author, style = MaterialTheme.typography.titleSmall)
                                    Text(rev.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                RatingPill(rev.rating.toDouble())
                            }
                            if (rev.headline.isNotBlank()) {
                                Text(rev.headline, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Text(rev.text, style = MaterialTheme.typography.bodyMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { viewModel.toggleHelpful(rev.id, currentMovie.id) },
                                    modifier = Modifier.testTag("helpful_button_${rev.id}")
                                ) {
                                    Icon(
                                        Icons.Default.ThumbUp,
                                        contentDescription = "Mark helpful",
                                        modifier = Modifier.size(16.dp),
                                        tint = if (voted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    val count = rev.helpful + if (voted) 1 else 0
                                    Text(if (voted) "Helpful ($count)" else "Helpful ($count)")
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    // Full-screen Lightbox Dialog
    lightboxImageUrl?.let { url ->
        Dialog(onDismissRequest = { lightboxImageUrl = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
                    .clickable { lightboxImageUrl = null }
            ) {
                AsyncImage(
                    model = url,
                    contentDescription = "Full screen film image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // In-App YouTube Trailer Player Modal (keeps playback inside CineNexus)
    activeTrailer?.let { trailer ->
        InAppYouTubePlayerModal(
            trailers = currentMovie.trailers,
            initialTrailer = trailer,
            onDismiss = { activeTrailer = null }
        )
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
