package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.CuratedCatalogData
import com.example.data.model.Movie
import com.example.data.notifications.UpcomingNotificationHelper
import com.example.ui.CineNexusViewModel
import com.example.ui.components.CinemaFormatters
import com.example.ui.components.CineNexusCard
import com.example.ui.theme.EmeraldLive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingAlertsScreen(
    viewModel: CineNexusViewModel,
    onBack: () -> Unit,
    onOpenMovie: (Movie) -> Unit,
    onOpenMovieById: (String) -> Unit
) {
    val context = LocalContext.current
    val alerts by viewModel.upcomingAlerts.collectAsStateWithLifecycle()
    val checking by viewModel.checkingAlerts.collectAsStateWithLifecycle()
    val creds by viewModel.credentialsStatus.collectAsStateWithLifecycle()

    var hasNotifPermission by remember {
        mutableStateOf(UpcomingNotificationHelper.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            viewModel.postBanner("Android notifications enabled for live release updates.")
        } else {
            viewModel.postBanner("Notification permission declined. Release countdowns remain visible inside this screen.")
        }
    }

    val upcomingCatalog = remember { CuratedCatalogData.curatedMovies.filter { it.isUpcoming } }
    val trackedIds = remember(alerts) { alerts.map { it.movieId }.toSet() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("upcoming_alerts_screen")
    ) {
        TopAppBar(
            title = { Text("Upcoming Release Alerts") },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("alerts_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Notification Permission & Live Check Controls
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (hasNotifPermission) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = if (hasNotifPermission) EmeraldLive else MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = if (hasNotifPermission) "Android Notifications Ready" else "Enable Android Notifications (Optional)",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Text(
                            text = if (creds.hasTmdbKeyOrToken) {
                                "Notifications are dispatched only when a live TMDB check detects a new trailer, streaming listing, or updated release date."
                            } else {
                                "Release countdowns work offline. Configure TMDB credentials in Settings to enable live trailer & OTT update checks."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                OutlinedButton(
                                    onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    modifier = Modifier.testTag("request_notifications_button")
                                ) {
                                    Text("Allow Notifications")
                                }
                            }
                            Button(
                                onClick = { viewModel.checkLiveUpcomingUpdates() },
                                enabled = !checking && alerts.isNotEmpty(),
                                modifier = Modifier.testTag("check_live_updates_button")
                            ) {
                                if (checking) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                    Spacer(Modifier.width(6.dp))
                                } else {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text("Check Live Updates")
                            }
                        }
                    }
                }
            }

            // Tracked Releases
            item {
                Text("Tracked Releases (${alerts.size})", style = MaterialTheme.typography.titleMedium)
            }

            if (alerts.isEmpty()) {
                item {
                    CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("No films tracked yet", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Tap Track on any anticipated film below or tap the bell icon on a movie's detail page.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(alerts, key = { it.movieId }) { alert ->
                    CineNexusCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tracked_alert_${alert.movieId}"),
                        onClick = { onOpenMovieById(alert.movieId) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(alert.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = CinemaFormatters.countdownLabel(alert.releaseDate),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusChip(label = if (alert.hasTrailer) "Trailer Live" else "Awaiting Trailer", active = alert.hasTrailer)
                                    StatusChip(label = if (alert.hasStreaming) "Streaming Live" else "Awaiting OTT", active = alert.hasStreaming)
                                }
                            }
                            IconButton(onClick = {
                                val m = CuratedCatalogData.getMovieById(alert.movieId) ?: Movie(
                                    id = alert.movieId,
                                    title = alert.title,
                                    year = 2027,
                                    language = alert.language,
                                    genres = listOf("Upcoming")
                                )
                                viewModel.toggleUpcomingAlert(m)
                            }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove alert")
                            }
                        }
                    }
                }
            }

            // Anticipated Catalog Movies to Track
            item {
                Text("Anticipated Slate (2026–2028)", style = MaterialTheme.typography.titleMedium)
            }

            items(upcomingCatalog, key = { "slate_${it.id}" }) { movie ->
                val isTracked = movie.id in trackedIds
                CineNexusCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenMovie(movie) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(movie.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${movie.language} • ${CinemaFormatters.countdownLabel(movie.releaseDate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        if (isTracked) {
                            OutlinedButton(onClick = { viewModel.toggleUpcomingAlert(movie) }) {
                                Text("Tracking")
                            }
                        } else {
                            Button(
                                onClick = { viewModel.toggleUpcomingAlert(movie) },
                                modifier = Modifier.testTag("track_movie_${movie.id}")
                            ) {
                                Text("Notify Me")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun StatusChip(label: String, active: Boolean) {
    Surface(
        color = if (active) EmeraldLive.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) EmeraldLive else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
