package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.catalog.CuratedCatalogData
import com.example.ui.CineNexusViewModel
import com.example.ui.components.AiDotMascotOnboardingOverlay
import com.example.ui.components.CardMorphController
import com.example.ui.components.CardMorphKind
import com.example.ui.components.CardMorphOverlayHost
import com.example.ui.components.CineModeIntroOverlay
import com.example.ui.components.FloatingLiquidTabChrome
import com.example.ui.components.FloatingTabDestination
import com.example.ui.components.GoogleConnectStackPopup
import com.example.ui.components.LocalCardMorphController
import com.example.ui.components.LocalPosterReflectionController
import com.example.ui.components.PosterReflectionController
import com.example.ui.components.ProceduralTextureBackdrop
import com.example.ui.components.personMorphPayload
import com.example.ui.components.toMorphPayload
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.CastDirectoryScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.LiveReleasesScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.PersonDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UpcomingAlertsScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.CineNexusTheme
import kotlinx.coroutines.delay
import kotlin.math.abs

private object Routes {
    const val DISCOVER = "discover"
    const val LIVE = "live"
    const val CAST = "cast"
    const val WATCHLIST = "watchlist"
    const val AI_STUDIO = "ai_studio"
    const val MOVIE_DETAIL = "movie_detail"
    const val PERSON_DETAIL = "person_detail"
    const val UPCOMING_ALERTS = "upcoming_alerts"
    const val SETTINGS = "settings"
}

private data class TopDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val railDestinations = listOf(
    TopDestination(Routes.DISCOVER, "Discover", Icons.Default.Explore),
    TopDestination(Routes.LIVE, "Live", Icons.Default.LiveTv),
    TopDestination(Routes.CAST, "Cast", Icons.Default.Groups),
    TopDestination(Routes.WATCHLIST, "Watchlist", Icons.Default.Bookmark),
    TopDestination(Routes.AI_STUDIO, "AI", Icons.Default.AutoAwesome)
)

private val floatingTabDestinations = listOf(
    FloatingTabDestination(Routes.DISCOVER, "Discover", Icons.Default.Explore, Color(0xFFE11D48)),
    FloatingTabDestination(Routes.LIVE, "Live", Icons.Default.LiveTv, Color(0xFF10B981)),
    FloatingTabDestination(Routes.AI_STUDIO, "AI", Icons.Default.AutoAwesome, Color(0xFF8B5CF6), isAction = true),
    FloatingTabDestination(Routes.CAST, "Cast", Icons.Default.Groups, Color(0xFF6366F1)),
    FloatingTabDestination(Routes.WATCHLIST, "Watchlist", Icons.Default.Bookmark, Color(0xFFF59E0B))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App Check MUST be configured before Firebase calls or ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            CineNexusAppRoot()
        }
    }
}

@Composable
fun CineNexusAppRoot(viewModel: CineNexusViewModel = viewModel()) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val discoverFilter by viewModel.discoverFilter.collectAsStateWithLifecycle()
    val curatedMovies by viewModel.filteredCuratedMovies.collectAsStateWithLifecycle()
    val globalSearch by viewModel.globalSearchResult.collectAsStateWithLifecycle()
    val account by viewModel.account.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val silentSignInChecked by viewModel.silentSignInChecked.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.attemptSilentSignIn(context)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    CineNexusTheme(preferences = prefs) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: Routes.DISCOVER
        val showRailNav = railDestinations.any { it.route == currentRoute }
        val isFloatingTabRoute = floatingTabDestinations.any { !it.isAction && it.route == currentRoute }

        var isBarCollapsed by rememberSaveable { mutableStateOf(false) }
        var isSearchMorphed by rememberSaveable { mutableStateOf(false) }
        var scrollPhase by remember { mutableFloatStateOf(0f) }
        var rawVelocitySway by remember { mutableFloatStateOf(0f) }
        var scrollTick by remember { mutableIntStateOf(0) }
        val reflectionController = remember { PosterReflectionController() }
        val cardMorphController = remember { CardMorphController() }
        var aiInitialTab by rememberSaveable { mutableIntStateOf(0) }
        var showAiDotIntro by rememberSaveable { mutableStateOf(false) }
        var aiDotVoiceLaunch by rememberSaveable { mutableStateOf(false) }
        var googlePopupDismissed by rememberSaveable { mutableStateOf(false) }
        var showGoogleConnectPopup by rememberSaveable { mutableStateOf(false) }
        var showCineModeIntro by rememberSaveable { mutableStateOf(true) }
        var introFeedSettled by rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            if (!introFeedSettled) {
                delay(960)
                introFeedSettled = true
            }
        }

        val introFeedScale by animateFloatAsState(
            targetValue = if (introFeedSettled || !showCineModeIntro) 1f else 1.035f,
            animationSpec = tween(durationMillis = 360),
            label = "cinemode_feed_settle"
        )

        val smoothedSway by animateFloatAsState(
            targetValue = rawVelocitySway,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
            label = "poster_reflection_sway"
        )

        LaunchedEffect(scrollTick) {
            if (scrollTick > 0) {
                delay(110)
                rawVelocitySway = 0f
            }
        }

        LaunchedEffect(smoothedSway) {
            reflectionController.velocitySway = smoothedSway
        }

        // Show Connect Google Account icon-stack popup once per session after silent sign-in check & CineMode intro
        LaunchedEffect(silentSignInChecked, account, googlePopupDismissed, showCineModeIntro) {
            if (!showCineModeIntro && silentSignInChecked && account == null && !googlePopupDismissed && !showGoogleConnectPopup) {
                delay(520)
                if (!showCineModeIntro && account == null && !googlePopupDismissed) {
                    showGoogleConnectPopup = true
                }
            }
        }

        // Auto-dismiss with a crisp connected confirmation moment once signed in
        LaunchedEffect(account, showGoogleConnectPopup) {
            if (showGoogleConnectPopup && account != null) {
                delay(950)
                googlePopupDismissed = true
                showGoogleConnectPopup = false
            }
        }

        LaunchedEffect(currentRoute) {
            isBarCollapsed = false
            isSearchMorphed = false
            rawVelocitySway = 0f
            if (currentRoute == Routes.CAST) {
                reflectionController.clearSlots()
            }
        }

        fun launchAiDotIntro(voiceMode: Boolean = false) {
            aiDotVoiceLaunch = voiceMode
            showAiDotIntro = true
        }

        val quickMatches = remember(discoverFilter.searchQuery, globalSearch, curatedMovies) {
            if (discoverFilter.searchQuery.trim().length < 2) {
                emptyList()
            } else {
                val combined = buildList {
                    globalSearch?.movies?.let { addAll(it) }
                    addAll(curatedMovies)
                }
                combined.distinctBy { it.id }.take(3)
            }
        }

        val floatingScrollConnection = remember(isSearchMorphed) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val dy = available.y
                    if (abs(dy) > 0.5f) {
                        scrollPhase = (scrollPhase + dy * 0.008f) % 62.8318f
                        rawVelocitySway = (dy * 0.022f).coerceIn(-1f, 1f)
                        scrollTick++
                    }
                    if (!isSearchMorphed) {
                        if (dy < -10f && !isBarCollapsed) {
                            isBarCollapsed = true
                        } else if (dy > 10f && isBarCollapsed) {
                            isBarCollapsed = false
                        }
                    }
                    return Offset.Zero
                }
            }
        }

        fun navigateTopLevel(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        CompositionLocalProvider(
            LocalPosterReflectionController provides reflectionController,
            LocalCardMorphController provides cardMorphController
        ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val morphOpenness = cardMorphController.effectiveOpenness
                val feedRecessScale = (1f - 0.045f * morphOpenness) * introFeedScale
                if (prefs.textureEnabled) {
                    ProceduralTextureBackdrop(
                        textureTheme = prefs.textureTheme,
                        intensity = prefs.textureIntensity
                    )
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 680.dp
                    val showFloatingChrome = isFloatingTabRoute && !useNavRail

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = feedRecessScale
                                scaleY = feedRecessScale
                            }
                    ) {
                        if (showRailNav && useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface.copy(
                                    alpha = if (prefs.liquidGlassEnabled) 0.78f else 0.96f
                                )
                            ) {
                                railDestinations.forEach { dest ->
                                    NavigationRailItem(
                                        selected = currentRoute == dest.route,
                                        onClick = {
                                            if (dest.route == Routes.AI_STUDIO) {
                                                launchAiDotIntro(voiceMode = false)
                                            } else {
                                                navigateTopLevel(dest.route)
                                            }
                                        },
                                        icon = {
                                            DestinationIcon(dest, watchlist.size)
                                        },
                                        label = { Text(dest.label) },
                                        modifier = Modifier.testTag("nav_${dest.route}")
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        ) {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = Color.Transparent,
                                contentWindowInsets = if (showFloatingChrome) {
                                    WindowInsets.statusBars
                                } else {
                                    ScaffoldDefaults.contentWindowInsets
                                },
                                snackbarHost = {
                                    SnackbarHost(
                                        hostState = snackbarHostState,
                                        modifier = Modifier
                                            .then(if (showFloatingChrome) Modifier.navigationBarsPadding() else Modifier)
                                            .padding(
                                                bottom = when {
                                                    !showFloatingChrome -> 0.dp
                                                    isSearchMorphed -> 78.dp
                                                    isBarCollapsed -> 74.dp
                                                    else -> 98.dp
                                                }
                                            )
                                    )
                                }
                            ) { innerPadding ->
                                NavHost(
                                    navController = navController,
                                    startDestination = Routes.DISCOVER,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                        .then(
                                            if (showFloatingChrome) {
                                                Modifier.nestedScroll(floatingScrollConnection)
                                            } else {
                                                Modifier
                                            }
                                        )
                                ) {
                                    composable(Routes.DISCOVER) {
                                        DiscoverScreen(
                                            viewModel = viewModel,
                                            onOpenMovie = { movie ->
                                                viewModel.openMovie(movie)
                                                cardMorphController.open(
                                                    movie.toMorphPayload(
                                                        cardMorphController.getBounds(
                                                            cardMorphController.boundsKey(CardMorphKind.MOVIE, movie.id)
                                                        )
                                                    )
                                                )
                                            },
                                            onOpenPerson = { person ->
                                                viewModel.openPerson(person)
                                                cardMorphController.open(
                                                    personMorphPayload(
                                                        id = person.id,
                                                        name = person.name,
                                                        role = person.role,
                                                        profileUrl = person.profileUrl,
                                                        sourceRect = cardMorphController.getBounds(
                                                            cardMorphController.boundsKey(CardMorphKind.PERSON, person.id)
                                                        )
                                                    )
                                                )
                                            },
                                            onOpenUpcomingAlerts = {
                                                navController.navigate(Routes.UPCOMING_ALERTS)
                                            },
                                            onOpenSettings = {
                                                navController.navigate(Routes.SETTINGS)
                                            },
                                            onOpenAiStudio = {
                                                launchAiDotIntro(voiceMode = false)
                                            }
                                        )
                                    }

                                    composable(Routes.LIVE) {
                                        LiveReleasesScreen(
                                            viewModel = viewModel,
                                            onOpenMovie = { movie ->
                                                viewModel.openMovie(movie)
                                                cardMorphController.open(
                                                    movie.toMorphPayload(
                                                        cardMorphController.getBounds(
                                                            cardMorphController.boundsKey(CardMorphKind.MOVIE, movie.id)
                                                        )
                                                    )
                                                )
                                            },
                                            onOpenSettings = {
                                                navController.navigate(Routes.SETTINGS)
                                            }
                                        )
                                    }

                                    composable(Routes.CAST) {
                                        CastDirectoryScreen(
                                            viewModel = viewModel,
                                            onOpenPerson = { person ->
                                                viewModel.openPerson(person)
                                                cardMorphController.open(
                                                    personMorphPayload(
                                                        id = person.id,
                                                        name = person.name,
                                                        role = person.role,
                                                        profileUrl = person.profileUrl,
                                                        sourceRect = cardMorphController.getBounds(
                                                            cardMorphController.boundsKey(CardMorphKind.PERSON, person.id)
                                                        )
                                                    )
                                                )
                                            }
                                        )
                                    }

                                    composable(Routes.WATCHLIST) {
                                        WatchlistScreen(
                                            viewModel = viewModel,
                                            onOpenMovieById = { movieId ->
                                                viewModel.openMovieById(movieId)
                                                val m = viewModel.selectedMovie.value ?: CuratedCatalogData.getMovieById(movieId)
                                                val rect = cardMorphController.getBounds(
                                                    cardMorphController.boundsKey(CardMorphKind.MOVIE, movieId)
                                                )
                                                if (m != null) {
                                                    cardMorphController.open(m.toMorphPayload(rect))
                                                } else {
                                                    navController.navigate(Routes.MOVIE_DETAIL)
                                                }
                                            }
                                        )
                                    }

                                    composable(Routes.AI_STUDIO) {
                                        AiStudioScreen(
                                            viewModel = viewModel,
                                            initialTab = aiInitialTab,
                                            onBack = if (!useNavRail) {
                                                { navController.popBackStack() }
                                            } else {
                                                null
                                            },
                                            onOpenMovie = { movie ->
                                                viewModel.openMovie(movie)
                                                cardMorphController.open(movie.toMorphPayload(null))
                                            },
                                            onOpenSettings = {
                                                navController.navigate(Routes.SETTINGS)
                                            }
                                        )
                                    }

                                    composable(Routes.MOVIE_DETAIL) {
                                        MovieDetailScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() },
                                            onOpenPerson = { id, name, role, profileUrl ->
                                                viewModel.openPersonByIdOrName(id, name, role, profileUrl)
                                                cardMorphController.open(
                                                    personMorphPayload(
                                                        id = id,
                                                        name = name,
                                                        role = role,
                                                        profileUrl = profileUrl,
                                                        sourceRect = cardMorphController.getBounds(
                                                            cardMorphController.boundsKey(CardMorphKind.PERSON, id)
                                                        )
                                                    )
                                                )
                                            }
                                        )
                                    }

                                    composable(Routes.PERSON_DETAIL) {
                                        PersonDetailScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() },
                                            onOpenMovie = { movie ->
                                                viewModel.openMovie(movie)
                                                cardMorphController.open(movie.toMorphPayload(null))
                                            },
                                            onOpenMovieById = { movieId ->
                                                viewModel.openMovieById(movieId)
                                                val m = viewModel.selectedMovie.value ?: CuratedCatalogData.getMovieById(movieId)
                                                if (m != null) {
                                                    cardMorphController.open(m.toMorphPayload(null))
                                                }
                                            }
                                        )
                                    }

                                    composable(Routes.UPCOMING_ALERTS) {
                                        UpcomingAlertsScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() },
                                            onOpenMovie = { movie ->
                                                viewModel.openMovie(movie)
                                                cardMorphController.open(movie.toMorphPayload(null))
                                            },
                                            onOpenMovieById = { movieId ->
                                                viewModel.openMovieById(movieId)
                                                val m = viewModel.selectedMovie.value ?: CuratedCatalogData.getMovieById(movieId)
                                                if (m != null) {
                                                    cardMorphController.open(m.toMorphPayload(null))
                                                }
                                            }
                                        )
                                    }

                                    composable(Routes.SETTINGS) {
                                        SettingsScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }
                                }
                            }

                            if (showFloatingChrome && !cardMorphController.isVisible) {
                                val routeReflectionIntensity = when (currentRoute) {
                                    Routes.DISCOVER, Routes.LIVE, Routes.WATCHLIST -> 1.0f
                                    else -> 0.42f
                                }
                                FloatingLiquidTabChrome(
                                    destinations = floatingTabDestinations,
                                    currentRoute = currentRoute,
                                    watchlistCount = watchlist.size,
                                    isCollapsed = isBarCollapsed,
                                    isSearchMorphed = isSearchMorphed,
                                    searchQuery = discoverFilter.searchQuery,
                                    quickMatches = quickMatches,
                                    scrollPhase = scrollPhase,
                                    reflection = reflectionController.snapshot,
                                    velocitySway = reflectionController.velocitySway,
                                    reflectionIntensity = routeReflectionIntensity,
                                    onSelectTab = { route ->
                                        if (route == Routes.AI_STUDIO) {
                                            launchAiDotIntro(voiceMode = false)
                                        } else {
                                            navigateTopLevel(route)
                                        }
                                    },
                                    onExpandFromPill = { isBarCollapsed = false },
                                    onOpenAiStudio = {
                                        launchAiDotIntro(voiceMode = false)
                                    },
                                    onStartVoiceAssistant = {
                                        launchAiDotIntro(voiceMode = true)
                                    },
                                    onOpenSearchMorph = { isSearchMorphed = true },
                                    onCloseSearchMorph = { isSearchMorphed = false },
                                    onSearchQueryChange = { q -> viewModel.updateSearchQuery(q) },
                                    onSubmitAiSmartSearch = { q ->
                                        isSearchMorphed = false
                                        if (currentRoute != Routes.DISCOVER) {
                                            navigateTopLevel(Routes.DISCOVER)
                                        }
                                        viewModel.runAiSmartSearch(q)
                                    },
                                    onOpenMovie = { movie ->
                                        viewModel.openMovie(movie)
                                        cardMorphController.open(movie.toMorphPayload(null))
                                    },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }

                    // Trackables-Style Card Morph-to-Screen Overlay (Movie & Cast Details + Pull-Down Reverse-Morph)
                    if (cardMorphController.isVisible) {
                        CardMorphOverlayHost(
                            controller = cardMorphController,
                            onLoadMovie = { movieId ->
                                if (viewModel.selectedMovie.value?.id != movieId) {
                                    viewModel.openMovieById(movieId)
                                }
                            },
                            onLoadPerson = { p ->
                                if (viewModel.selectedPerson.value?.id != p.id) {
                                    viewModel.openPersonByIdOrName(p.id, p.title, p.subtitle, p.artworkUrl)
                                }
                            },
                            movieDetailContent = { onBack ->
                                MovieDetailScreen(
                                    viewModel = viewModel,
                                    onBack = onBack,
                                    onOpenPerson = { id, name, role, profileUrl ->
                                        viewModel.openPersonByIdOrName(id, name, role, profileUrl)
                                        cardMorphController.open(
                                            personMorphPayload(
                                                id = id,
                                                name = name,
                                                role = role,
                                                profileUrl = profileUrl,
                                                sourceRect = cardMorphController.getBounds(
                                                    cardMorphController.boundsKey(CardMorphKind.PERSON, id)
                                                )
                                            )
                                        )
                                    }
                                )
                            },
                            personDetailContent = { onBack ->
                                PersonDetailScreen(
                                    viewModel = viewModel,
                                    onBack = onBack,
                                    onOpenMovie = { movie ->
                                        viewModel.openMovie(movie)
                                        cardMorphController.open(
                                            movie.toMorphPayload(
                                                cardMorphController.getBounds(
                                                    cardMorphController.boundsKey(CardMorphKind.MOVIE, movie.id)
                                                )
                                            )
                                        )
                                    },
                                    onOpenMovieById = { movieId ->
                                        viewModel.openMovieById(movieId)
                                        val m = viewModel.selectedMovie.value ?: CuratedCatalogData.getMovieById(movieId)
                                        if (m != null) {
                                            cardMorphController.open(
                                                m.toMorphPayload(
                                                    cardMorphController.getBounds(
                                                        cardMorphController.boundsKey(CardMorphKind.MOVIE, movieId)
                                                    )
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                        )
                    }

                    // 3D Dot Mascot Light Onboarding Overlay when clicking CineNexus AI
                    AnimatedVisibility(
                        visible = showAiDotIntro,
                        enter = fadeIn(tween(240)),
                        exit = fadeOut(tween(260))
                    ) {
                        AiDotMascotOnboardingOverlay(
                            isVoiceLaunch = aiDotVoiceLaunch,
                            onContinue = { targetTab ->
                                aiInitialTab = targetTab
                                showAiDotIntro = false
                                if (useNavRail) {
                                    navigateTopLevel(Routes.AI_STUDIO)
                                } else {
                                    navController.navigate(Routes.AI_STUDIO)
                                }
                            },
                            onDismiss = { showAiDotIntro = false }
                        )
                    }

                    // Post-launch Connect Google Account Icon-Stack Popup (only when signed out, once per session)
                    AnimatedVisibility(
                        visible = showGoogleConnectPopup && !showAiDotIntro && !showCineModeIntro,
                        enter = fadeIn(tween(240)),
                        exit = fadeOut(tween(220))
                    ) {
                        GoogleConnectStackPopup(
                            isBusy = authBusy,
                            isConnected = account != null,
                            connectedName = account?.displayName,
                            onContinueWithGoogle = { viewModel.signInWithGoogle(context) },
                            onDismiss = {
                                googlePopupDismissed = true
                                showGoogleConnectPopup = false
                            }
                        )
                    }

                    // Fast 680ms CineMode cold-launch opening overlay (mounts on top of already-active home feed)
                    if (showCineModeIntro) {
                        CineModeIntroOverlay(
                            onFinished = {
                                introFeedSettled = true
                                showCineModeIntro = false
                            }
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun DestinationIcon(dest: TopDestination, watchlistCount: Int) {
    if (dest.route == Routes.WATCHLIST && watchlistCount > 0) {
        BadgedBox(badge = { Badge { Text(watchlistCount.toString()) } }) {
            Icon(dest.icon, contentDescription = dest.label)
        }
    } else {
        Icon(dest.icon, contentDescription = dest.label)
    }
}
