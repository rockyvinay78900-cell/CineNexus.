package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.catalog.CuratedCatalogData
import com.example.data.model.Movie
import com.example.data.model.Person
import com.example.ui.CineNexusViewModel
import com.example.ui.components.CardMorphKind
import com.example.ui.components.CineNexusCard
import com.example.ui.components.EditorialPoster
import com.example.ui.components.LocalCardMorphController
import com.example.ui.components.PersonAvatar
import com.example.ui.components.RatingPill
import com.example.ui.components.morphOriginCard

@Composable
fun CastDirectoryScreen(
    viewModel: CineNexusViewModel,
    onOpenPerson: (Person) -> Unit
) {
    val hydratedPeople by viewModel.hydratedPeople.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("All") }

    val roles = listOf("All", "Actor", "Director", "Producer")
    val filteredPeople = remember(query, selectedRole, hydratedPeople) {
        CuratedCatalogData.castDirectory
            .map { base -> hydratedPeople[base.id] ?: base }
            .filter { p ->
                val roleOk = selectedRole == "All" || p.role.equals(selectedRole, ignoreCase = true)
                val qOk = query.isBlank() ||
                    p.name.contains(query.trim(), ignoreCase = true) ||
                    p.nationality.contains(query.trim(), ignoreCase = true) ||
                    p.bio.contains(query.trim(), ignoreCase = true)
                roleOk && qOk
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cast_directory_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Cast & Filmmakers", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "${filteredPeople.size} actors, directors & producers in the archive",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cast_search_input"),
                placeholder = { Text("Search actors, directors, or producers...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear cast search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(roles) { role ->
                    FilterChip(
                        selected = selectedRole == role,
                        onClick = { selectedRole = role },
                        label = { Text(role) }
                    )
                }
            }
        }

        if (filteredPeople.isEmpty()) {
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No cast or crew members match \"$query\"", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        } else {
            items(filteredPeople, key = { it.id }) { person ->
                val creditsCount = remember(person.id) {
                    CuratedCatalogData.curatedMovies.count { m ->
                        m.directorId == person.id ||
                            m.cast.any { it.personId == person.id } ||
                            m.producers.any { it.personId == person.id }
                    }
                }
                val morphController = LocalCardMorphController.current
                CineNexusCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .morphOriginCard(morphController, CardMorphKind.PERSON, person.id)
                        .testTag("person_card_${person.id}"),
                    onClick = { onOpenPerson(person) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PersonAvatar(name = person.name, profileUrl = person.profileUrl, size = 54.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(person.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = person.role,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (person.bio.isNotBlank()) {
                                Text(
                                    text = person.bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = listOfNotNull(
                                    person.nationality.takeIf { it.isNotBlank() },
                                    if (creditsCount > 0) "$creditsCount curated film${if (creditsCount > 1) "s" else ""}" else null
                                ).joinToString(" • "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonDetailScreen(
    viewModel: CineNexusViewModel,
    onBack: () -> Unit,
    onOpenMovie: (Movie) -> Unit,
    onOpenMovieById: (String) -> Unit
) {
    val person by viewModel.selectedPerson.collectAsStateWithLifecycle()
    val loading by viewModel.personDetailLoading.collectAsStateWithLifecycle()
    val enrichedMovies by viewModel.enrichedMovieCache.collectAsStateWithLifecycle()

    val current = person
    if (current == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Select a person to view profile.")
        }
        return
    }

    val curatedCredits = remember(current.id, current.name, enrichedMovies) {
        CuratedCatalogData.curatedMovies
            .map { m -> enrichedMovies[m.id] ?: m }
            .filter { m ->
                m.directorId == current.id ||
                    m.directorName.equals(current.name, ignoreCase = true) ||
                    m.cast.any { it.personId == current.id || it.name.equals(current.name, ignoreCase = true) } ||
                    m.producers.any { it.personId == current.id || it.name.equals(current.name, ignoreCase = true) }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("person_detail_screen")
    ) {
        TopAppBar(
            title = { Text(current.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("person_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PersonAvatar(name = current.name, profileUrl = current.profileUrl, size = 84.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = current.role.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(current.name, style = MaterialTheme.typography.headlineSmall)
                            val facts = listOfNotNull(
                                current.nationality.takeIf { it.isNotBlank() },
                                current.birthday.takeIf { it.isNotBlank() }?.let { "Born $it" },
                                current.placeOfBirth.takeIf { it.isNotBlank() }
                            ).joinToString(" • ")
                            if (facts.isNotBlank()) {
                                Text(facts, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            if (loading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text("Fetching full filmography & portraits from TMDB...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Biography", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = current.bio.ifBlank { "Biography details will expand automatically when TMDB Live Sync is configured in Settings." },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            if (current.galleryUrls.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Portraits", style = MaterialTheme.typography.titleMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(current.galleryUrls) { url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = "${current.name} photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 110.dp, height = 148.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }
                    }
                }
            }

            if (curatedCredits.isNotEmpty()) {
                item {
                    Text("CineNexus Curated Filmography (${curatedCredits.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(curatedCredits, key = { it.id }) { movie ->
                    val roleDesc = when {
                        movie.directorId == current.id -> "Director"
                        movie.producers.any { it.personId == current.id } -> "Producer"
                        else -> movie.cast.find { it.personId == current.id }?.character?.let { "as $it" } ?: "Cast"
                    }
                    CineNexusCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenMovie(movie) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditorialPoster(
                                title = movie.title,
                                year = movie.year,
                                language = movie.language,
                                posterUrl = movie.posterUrl,
                                posterTheme = movie.posterTheme,
                                modifier = Modifier.width(56.dp),
                                cornerRadius = 8.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(movie.title, style = MaterialTheme.typography.titleSmall)
                                Text(roleDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                Text("${movie.year} • ${movie.language}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            RatingPill(movie.effectiveRating())
                        }
                    }
                }
            }

            if (current.knownForCredits.isNotEmpty()) {
                val grouped = current.knownForCredits.groupBy { it.department }
                grouped.forEach { (dept, list) ->
                    item {
                        Text("$dept Credits (${list.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    items(list, key = { "${it.movieId}_${it.department}" }) { credit ->
                        CineNexusCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onOpenMovieById(credit.movieId) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(credit.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${credit.roleLabel}${if (credit.year > 0) " • ${credit.year}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                RatingPill(credit.rating)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
