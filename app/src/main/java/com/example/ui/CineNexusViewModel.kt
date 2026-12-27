package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.AuthResult
import com.example.auth.GoogleAuthHelper
import com.example.data.ai.AiRepository
import com.example.data.ai.AiResult
import com.example.data.ai.ParsedSmartFilter
import com.example.data.catalog.CuratedCatalogData
import com.example.data.cloud.FirestoreErrorHandler
import com.example.data.cloud.FirestoreSyncRepository
import com.example.data.local.AiChatThreadStore
import com.example.data.local.CineNexusDatabase
import com.example.data.model.AiChatMember
import com.example.data.model.AiChatMessage
import com.example.data.model.AiChatThread
import com.example.data.model.AiMoodPick
import com.example.data.model.AiProviderMode
import com.example.data.model.Movie
import com.example.data.model.Person
import com.example.data.model.ReviewItem
import com.example.data.model.SmartFilterItem
import com.example.data.model.SortOption
import com.example.data.model.TextureIntensity
import com.example.data.model.TextureThemeId
import com.example.data.model.TmdbFeedCategory
import com.example.data.model.UpcomingAlertItem
import com.example.data.model.UserAccount
import com.example.data.model.WatchlistEntry
import com.example.data.notifications.UpcomingNotificationHelper
import com.example.data.preferences.CineNexusPreferences
import com.example.data.preferences.PreferencesRepository
import com.example.data.remote.CinemaRepository
import com.example.data.remote.LiveFeedState
import com.example.data.remote.LiveSearchResult
import com.example.data.security.KeystoreVault
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class CredentialsStatus(
    val hasTmdbKeyOrToken: Boolean = false,
    val hasUserGeminiKey: Boolean = false,
    val hasUserGroqKey: Boolean = false
)

data class DiscoverFilterState(
    val searchQuery: String = "",
    val selectedGenre: String = "All",
    val selectedLanguage: String = "All",
    val sortOption: SortOption = SortOption.RATING_DESC,
    val activeSmartFilter: ParsedSmartFilter? = null,
    val smartSearchLoading: Boolean = false,
    val smartSearchError: String? = null
)

data class AiStudioUiState(
    val threads: List<AiChatThread> = emptyList(),
    val activeThreadId: String = "default-thread",
    val isTempChat: Boolean = false,
    val tempThread: AiChatThread? = null,
    val chatMessages: List<AiChatMessage> = listOf(
        AiChatMessage(
            id = "welcome",
            isUser = false,
            text = "What's on your mind today?"
        )
    ),
    val chatLoading: Boolean = false,
    val moodPicks: List<AiMoodPick> = emptyList(),
    val moodLoading: Boolean = false,
    val moodError: String? = null,
    val moodProviderLabel: String = "",
    val storyLabMovieId: String = "m-rrr",
    val storyLabMode: String = "themes",
    val storyLabOutput: String = "",
    val storyLabLoading: Boolean = false,
    val storyLabError: String? = null,
    val voiceTranscript: String = "",
    val voiceResponse: String = "",
    val voiceLoading: Boolean = false,
    val voiceError: String? = null
) {
    val activeThread: AiChatThread?
        get() = if (isTempChat) tempThread else (threads.firstOrNull { it.id == activeThreadId } ?: threads.firstOrNull())
}

class CineNexusViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val localDb = CineNexusDatabase.getInstance(appContext)
    val vault = KeystoreVault(appContext)
    private val prefsRepo = PreferencesRepository(appContext)
    private val cinemaRepo = CinemaRepository(vault, localDb.cachedMovieDao(), localDb.cachedPersonDao())
    private val cloudSyncRepo = FirestoreSyncRepository(appContext, localDb)
    private val aiRepo = AiRepository(vault)
    private val aiThreadStore = AiChatThreadStore(appContext)
    private var activeChatJob: Job? = null

    val preferences: StateFlow<CineNexusPreferences> = prefsRepo.preferencesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        CineNexusPreferences()
    )

    private val _account = MutableStateFlow(GoogleAuthHelper.currentAccount())
    val account: StateFlow<UserAccount?> = _account.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _silentSignInChecked = MutableStateFlow(GoogleAuthHelper.currentAccount() != null)
    val silentSignInChecked: StateFlow<Boolean> = _silentSignInChecked.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _credentialsStatus = MutableStateFlow(readCredentialsStatus())
    val credentialsStatus: StateFlow<CredentialsStatus> = _credentialsStatus.asStateFlow()

    // Reactive local Room streams (synced automatically with Firestore when signed in)
    val watchlist: StateFlow<List<WatchlistEntry>> = localDb.watchlistDao().observeAll()
        .map { rows ->
            rows.map {
                WatchlistEntry(
                    movieId = it.movieId,
                    title = it.title,
                    year = it.year,
                    language = it.language,
                    genres = it.genresCsv.split(",").filter { g -> g.isNotBlank() },
                    posterUrl = it.posterUrl,
                    rating = it.rating,
                    isUpcoming = it.isUpcoming,
                    addedAtMillis = it.addedAtMillis
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val userReviews: StateFlow<List<ReviewItem>> = localDb.reviewDao().observeAll()
        .map { rows ->
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            rows.map {
                ReviewItem(
                    id = it.reviewId,
                    movieId = it.movieId,
                    movieTitle = it.movieTitle,
                    author = it.authorName,
                    rating = it.rating,
                    text = it.comment,
                    date = fmt.format(Date(it.createdAtMillis)),
                    helpful = it.helpfulCount,
                    isUserAuthored = true
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val helpfulVoteIds: StateFlow<Set<String>> = localDb.helpfulVoteDao().observeAll()
        .map { rows -> rows.map { it.reviewId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val upcomingAlerts: StateFlow<List<UpcomingAlertItem>> = localDb.upcomingAlertDao().observeAll()
        .map { rows ->
            rows.map {
                UpcomingAlertItem(
                    movieId = it.movieId,
                    title = it.title,
                    releaseDate = it.releaseDate,
                    language = it.language,
                    posterUrl = it.posterUrl,
                    hasTrailer = it.hasTrailer,
                    hasStreaming = it.hasStreaming,
                    lastCheckedMillis = it.lastCheckedMillis,
                    trackedAtMillis = it.trackedAtMillis
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val savedSmartFilters: StateFlow<List<SmartFilterItem>> = localDb.smartFilterDao().observeAll()
        .map { rows ->
            rows.map {
                SmartFilterItem(
                    filterId = it.filterId,
                    label = it.label,
                    query = it.query,
                    genre = it.genre,
                    language = it.language,
                    minRating = it.minRating,
                    maxRuntime = it.maxRuntime,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Discover filters & computed movies
    private val _discoverFilter = MutableStateFlow(DiscoverFilterState())
    val discoverFilter: StateFlow<DiscoverFilterState> = _discoverFilter.asStateFlow()

    private val _enrichedMovieCache = MutableStateFlow<Map<String, Movie>>(emptyMap())
    val enrichedMovieCache: StateFlow<Map<String, Movie>> = _enrichedMovieCache.asStateFlow()

    val filteredCuratedMovies: StateFlow<List<Movie>> = combine(
        _discoverFilter,
        userReviews,
        _enrichedMovieCache
    ) { filter, uReviews, enriched ->
        val base = CuratedCatalogData.curatedMovies.map { m -> enriched[m.id] ?: m }
        val q = filter.searchQuery.trim()
        val smart = filter.activeSmartFilter
        val filtered = base.filter { m ->
            val effectiveGenre = smart?.genre?.takeIf { it != "All" && it.isNotBlank() } ?: filter.selectedGenre
            val effectiveLang = smart?.language?.takeIf { it != "All" && it.isNotBlank() } ?: filter.selectedLanguage
            val genreOk = effectiveGenre == "All" || m.genres.any { it.equals(effectiveGenre, ignoreCase = true) }
            val langOk = effectiveLang == "All" || m.language.equals(effectiveLang, ignoreCase = true)
            val ratingOk = smart == null || smart.minRating <= 0.0 || m.effectiveRating(uReviews.filter { it.movieId == m.id }) >= smart.minRating
            val runtimeOk = smart == null || smart.maxRuntime <= 0 || m.runtimeMinutes == 0 || m.runtimeMinutes <= smart.maxRuntime
            val queryOk = smart != null || q.isBlank() ||
                m.title.contains(q, ignoreCase = true) ||
                m.directorName.contains(q, ignoreCase = true) ||
                m.language.contains(q, ignoreCase = true) ||
                m.genres.any { it.contains(q, ignoreCase = true) } ||
                m.cast.any { it.name.contains(q, ignoreCase = true) }
            genreOk && langOk && ratingOk && runtimeOk && queryOk
        }
        when (filter.sortOption) {
            SortOption.RATING_DESC -> filtered.sortedByDescending { m ->
                m.effectiveRating(uReviews.filter { it.movieId == m.id })
            }
            SortOption.REVIEWS_DESC -> filtered.sortedByDescending { m ->
                m.reviews.size + uReviews.count { it.movieId == m.id }
            }
            SortOption.YEAR_DESC -> filtered.sortedByDescending { it.year }
            SortOption.TITLE_ASC -> filtered.sortedBy { it.title }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CuratedCatalogData.curatedMovies)

    // Live TMDB Feed State
    private val _liveCategory = MutableStateFlow(TmdbFeedCategory.TRENDING)
    val liveCategory: StateFlow<TmdbFeedCategory> = _liveCategory.asStateFlow()

    private val _liveFeedState = MutableStateFlow<LiveFeedState>(LiveFeedState.Loading)
    val liveFeedState: StateFlow<LiveFeedState> = _liveFeedState.asStateFlow()

    // Global Search State
    private val _globalSearchResult = MutableStateFlow<LiveSearchResult?>(null)
    val globalSearchResult: StateFlow<LiveSearchResult?> = _globalSearchResult.asStateFlow()

    // Movie Detail State
    private val _selectedMovie = MutableStateFlow<Movie?>(null)
    val selectedMovie: StateFlow<Movie?> = _selectedMovie.asStateFlow()

    private val _movieDetailLoading = MutableStateFlow(false)
    val movieDetailLoading: StateFlow<Boolean> = _movieDetailLoading.asStateFlow()

    private val _aiConsensusText = MutableStateFlow<String?>(null)
    val aiConsensusText: StateFlow<String?> = _aiConsensusText.asStateFlow()

    private val _aiConsensusLoading = MutableStateFlow(false)
    val aiConsensusLoading: StateFlow<Boolean> = _aiConsensusLoading.asStateFlow()

    private val _aiDraftReviewLoading = MutableStateFlow(false)
    val aiDraftReviewLoading: StateFlow<Boolean> = _aiDraftReviewLoading.asStateFlow()

    // Cast & Person Detail State
    private val _selectedPerson = MutableStateFlow<Person?>(null)
    val selectedPerson: StateFlow<Person?> = _selectedPerson.asStateFlow()

    private val _personDetailLoading = MutableStateFlow(false)
    val personDetailLoading: StateFlow<Boolean> = _personDetailLoading.asStateFlow()

    private val _hydratedPeople = MutableStateFlow<Map<String, Person>>(emptyMap())
    val hydratedPeople: StateFlow<Map<String, Person>> = _hydratedPeople.asStateFlow()

    private val _artworkHydrating = MutableStateFlow(false)
    val artworkHydrating: StateFlow<Boolean> = _artworkHydrating.asStateFlow()

    private val _artworkHydratedCount = MutableStateFlow(0)
    val artworkHydratedCount: StateFlow<Int> = _artworkHydratedCount.asStateFlow()

    private var hydrationJob: Job? = null

    // Upcoming check busy
    private val _checkingAlerts = MutableStateFlow(false)
    val checkingAlerts: StateFlow<Boolean> = _checkingAlerts.asStateFlow()

    // AI Studio state
    private val _aiStudio = MutableStateFlow(AiStudioUiState())
    val aiStudio: StateFlow<AiStudioUiState> = _aiStudio.asStateFlow()

    init {
        hydrateAiThreads()
        _account.value?.let { user ->
            cloudSyncRepo.startSyncListeners(user.uid, viewModelScope) { err ->
                _statusBanner.value = err
            }
        }
        loadLiveFeed(TmdbFeedCategory.TRENDING, 1)
        preloadCachedArtworkAndHydrate()
    }

    private fun preloadCachedArtworkAndHydrate() {
        viewModelScope.launch {
            val cachedMovies = cinemaRepo.loadCachedCuratedPosters()
            if (cachedMovies.isNotEmpty()) {
                _enrichedMovieCache.update { cachedMovies + it }
                _artworkHydratedCount.value = cachedMovies.size
            }
            val cachedPeople = cinemaRepo.loadCachedPeoplePortraits()
            if (cachedPeople.isNotEmpty()) {
                _hydratedPeople.update { cachedPeople + it }
            }
            if (cinemaRepo.isTmdbConfigured()) {
                hydrateCuratedArtworkIfConfigured()
            }
        }
    }

    fun hydrateCuratedArtworkIfConfigured() {
        if (!cinemaRepo.isTmdbConfigured()) return
        hydrationJob?.cancel()
        hydrationJob = viewModelScope.launch {
            _artworkHydrating.value = true
            val gate = Semaphore(4)

            // 1. Hydrate all 30 curated movie posters first (prioritizing featured titles)
            val orderedMovies = CuratedCatalogData.curatedMovies.sortedByDescending { it.featured }
            val movieJobs = orderedMovies.map { base ->
                async {
                    val existing = _enrichedMovieCache.value[base.id]
                    if (existing != null && existing.posterUrl.isNotBlank()) {
                        return@async
                    }
                    gate.withPermit {
                        val updated = cinemaRepo.hydrateCuratedMoviePoster(existing ?: base)
                        if (updated != null) {
                            _enrichedMovieCache.update { it + (updated.id to updated) }
                            _artworkHydratedCount.value = CuratedCatalogData.curatedMovies.count { m ->
                                _enrichedMovieCache.value[m.id]?.posterUrl?.isNotBlank() == true
                            }
                        }
                    }
                }
            }
            movieJobs.awaitAll()
            _artworkHydrating.value = false

            // 2. Hydrate curated cast & director portraits in background
            val personJobs = CuratedCatalogData.castDirectory.map { person ->
                async {
                    val existing = _hydratedPeople.value[person.id]
                    if (existing != null && existing.profileUrl.isNotBlank()) {
                        return@async
                    }
                    gate.withPermit {
                        val updated = cinemaRepo.hydratePersonPortrait(existing ?: person)
                        if (updated != null) {
                            _hydratedPeople.update { it + (updated.id to updated) }
                        }
                    }
                }
            }
            personJobs.awaitAll()
        }
    }

    override fun onCleared() {
        cloudSyncRepo.stopSyncListeners()
        super.onCleared()
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun postBanner(message: String) {
        _statusBanner.value = message
    }

    // ==================== AUTH ====================
    fun attemptSilentSignIn(context: Context) {
        if (_account.value != null) {
            _silentSignInChecked.value = true
            return
        }
        viewModelScope.launch {
            try {
                val signedIn = GoogleAuthHelper.trySilentSignIn(context)
                if (signedIn != null) {
                    onSignedIn(signedIn)
                }
            } finally {
                _silentSignInChecked.value = true
            }
        }
    }

    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _authBusy.value = true
            when (val res = GoogleAuthHelper.signInWithGoogle(context)) {
                is AuthResult.Success -> {
                    onSignedIn(res.account)
                    _statusBanner.value = "Signed in as ${res.account.displayName}. Cloud sync active."
                }
                is AuthResult.Cancelled -> Unit
                is AuthResult.Error -> _statusBanner.value = res.message
            }
            _authBusy.value = false
        }
    }

    private suspend fun onSignedIn(user: UserAccount) {
        _account.value = user
        cloudSyncRepo.startSyncListeners(user.uid, viewModelScope) { err ->
            _statusBanner.value = err
        }
        cloudSyncRepo.mergeLocalGuestDataToCloud(user.uid)
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            _authBusy.value = true
            cloudSyncRepo.stopSyncListeners()
            GoogleAuthHelper.signOut(context)
            _account.value = null
            _statusBanner.value = "Signed out. Continuing in local Guest Mode."
            _authBusy.value = false
        }
    }

    // ==================== DISCOVER & SEARCH ====================
    fun updateSearchQuery(query: String) {
        _discoverFilter.update {
            it.copy(searchQuery = query, activeSmartFilter = null, smartSearchError = null)
        }
        if (query.trim().length >= 2) {
            viewModelScope.launch {
                _globalSearchResult.value = cinemaRepo.searchGlobal(query)
            }
        } else {
            _globalSearchResult.value = null
        }
    }

    fun selectGenre(genre: String) {
        _discoverFilter.update { it.copy(selectedGenre = genre, activeSmartFilter = null) }
    }

    fun selectLanguage(language: String) {
        _discoverFilter.update { it.copy(selectedLanguage = language, activeSmartFilter = null) }
    }

    fun selectSort(sort: SortOption) {
        _discoverFilter.update { it.copy(sortOption = sort) }
    }

    fun applySavedSmartFilter(filter: SmartFilterItem) {
        _discoverFilter.update {
            it.copy(
                searchQuery = filter.query,
                activeSmartFilter = ParsedSmartFilter(
                    label = filter.label,
                    genre = filter.genre.ifBlank { "All" },
                    language = filter.language.ifBlank { "All" },
                    minRating = filter.minRating,
                    maxRuntime = filter.maxRuntime
                ),
                smartSearchError = null
            )
        }
    }

    fun clearActiveSmartFilter() {
        _discoverFilter.update { it.copy(activeSmartFilter = null, smartSearchError = null) }
    }

    fun runAiSmartSearch(query: String, saveShortcut: Boolean = false) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            _discoverFilter.update { it.copy(searchQuery = trimmed, smartSearchLoading = true, smartSearchError = null) }
            when (val res = aiRepo.parseSmartSearch(trimmed, preferences.value.aiProviderMode)) {
                is AiResult.Success -> {
                    val parsed = res.data
                    _discoverFilter.update {
                        it.copy(activeSmartFilter = parsed, smartSearchLoading = false)
                    }
                    if (saveShortcut) {
                        val item = SmartFilterItem(
                            filterId = "sf_${UUID.randomUUID().toString().take(8)}",
                            label = parsed.label,
                            query = trimmed,
                            genre = parsed.genre,
                            language = parsed.language,
                            minRating = parsed.minRating,
                            maxRuntime = parsed.maxRuntime
                        )
                        cloudSyncRepo.saveSmartFilter(_account.value?.uid, item)
                        _statusBanner.value = "Saved Smart Filter: ${parsed.label}"
                    }
                }
                is AiResult.Failure -> {
                    _discoverFilter.update { it.copy(smartSearchLoading = false, smartSearchError = res.reason) }
                }
            }
        }
    }

    fun deleteSmartFilter(filterId: String) {
        viewModelScope.launch {
            cloudSyncRepo.removeSmartFilter(_account.value?.uid, filterId)
        }
    }

    // ==================== LIVE TMDB FEED ====================
    fun loadLiveFeed(category: TmdbFeedCategory, page: Int = 1) {
        _liveCategory.value = category
        viewModelScope.launch {
            if (page == 1) _liveFeedState.value = LiveFeedState.Loading
            val result = cinemaRepo.fetchLiveFeed(category, page)
            if (page > 1 && result is LiveFeedState.Live) {
                val existing = (_liveFeedState.value as? LiveFeedState.Live)?.movies ?: emptyList()
                val merged = (existing + result.movies).distinctBy { it.id }
                _liveFeedState.value = result.copy(movies = merged)
                merged.forEach { m -> _enrichedMovieCache.update { it + (m.id to m) } }
            } else {
                _liveFeedState.value = result
                if (result is LiveFeedState.Live) {
                    result.movies.forEach { m -> _enrichedMovieCache.update { it + (m.id to m) } }
                }
            }
        }
    }

    // ==================== MOVIE DETAIL ====================
    fun openMovie(movie: Movie) {
        _selectedMovie.value = _enrichedMovieCache.value[movie.id] ?: movie
        _aiConsensusText.value = null
        _movieDetailLoading.value = cinemaRepo.isTmdbConfigured()
        viewModelScope.launch {
            val enriched = cinemaRepo.fetchMovieDetail(movie, preferences.value.ottRegion)
            _enrichedMovieCache.update { it + (enriched.id to enriched) }
            if (_selectedMovie.value?.id == movie.id) {
                _selectedMovie.value = enriched
            }
            _movieDetailLoading.value = false
        }
    }

    fun openMovieById(movieId: String) {
        val cached = _enrichedMovieCache.value[movieId]
        val curated = CuratedCatalogData.getMovieById(movieId)
        val movie = cached ?: curated
        if (movie != null) {
            openMovie(movie)
            return
        }
        val tmdbId = movieId.removePrefix("tmdb_").toIntOrNull()
        if (tmdbId != null) {
            _movieDetailLoading.value = true
            _aiConsensusText.value = null
            viewModelScope.launch {
                val loaded = cinemaRepo.fetchLiveMovieByTmdbId(tmdbId, preferences.value.ottRegion)
                if (loaded != null) {
                    _enrichedMovieCache.update { it + (loaded.id to loaded) }
                    _selectedMovie.value = loaded
                } else {
                    _statusBanner.value = "Could not load movie details. Configure TMDB in Settings or check your connection."
                }
                _movieDetailLoading.value = false
            }
        }
    }

    fun generateMovieConsensus(movie: Movie) {
        viewModelScope.launch {
            _aiConsensusLoading.value = true
            val allTexts = (movie.reviews + userReviews.value.filter { it.movieId == movie.id }).map { it.text }
            when (val res = aiRepo.summarizeConsensus(movie, allTexts, preferences.value.aiProviderMode)) {
                is AiResult.Success -> _aiConsensusText.value = "${res.data}\n\n— ${res.providerUsed}"
                is AiResult.Failure -> _aiConsensusText.value = res.reason
            }
            _aiConsensusLoading.value = false
        }
    }

    fun draftReviewWithAi(movie: Movie, rating: Int, notes: String, onDraftReady: (String) -> Unit) {
        viewModelScope.launch {
            _aiDraftReviewLoading.value = true
            when (val res = aiRepo.draftReview(movie, rating, notes, preferences.value.aiProviderMode)) {
                is AiResult.Success -> onDraftReady(res.data)
                is AiResult.Failure -> _statusBanner.value = res.reason
            }
            _aiDraftReviewLoading.value = false
        }
    }

    // ==================== REVIEWS & HELPFUL ====================
    fun submitReview(movie: Movie, rating: Int, comment: String, authorOverride: String) {
        val clean = comment.trim()
        if (clean.isBlank()) return
        val author = _account.value?.displayName?.takeIf { it.isNotBlank() }
            ?: authorOverride.trim().ifBlank { "Guest Cinephile" }
        val review = ReviewItem(
            id = "rev_${UUID.randomUUID().toString().take(10)}",
            movieId = movie.id,
            movieTitle = movie.title,
            author = author,
            rating = rating.coerceIn(1, 10),
            text = clean,
            date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
            helpful = 0,
            isUserAuthored = true
        )
        viewModelScope.launch {
            val res = cloudSyncRepo.addReview(_account.value?.uid, review)
            res.onFailure { _statusBanner.value = FirestoreErrorHandler.toUserMessage(it) }
            res.onSuccess { _statusBanner.value = "Review published for ${movie.title}." }
        }
    }

    fun toggleHelpful(reviewId: String, movieId: String) {
        val currentlyVoted = reviewId in helpfulVoteIds.value
        viewModelScope.launch {
            cloudSyncRepo.toggleHelpfulVote(_account.value?.uid, reviewId, movieId, currentlyVoted)
        }
    }

    // ==================== WATCHLIST ====================
    fun toggleWatchlist(movie: Movie) {
        val exists = watchlist.value.any { it.movieId == movie.id }
        viewModelScope.launch {
            val res = if (exists) {
                cloudSyncRepo.removeWatchlist(_account.value?.uid, movie.id)
            } else {
                cloudSyncRepo.upsertWatchlist(
                    _account.value?.uid,
                    WatchlistEntry(
                        movieId = movie.id,
                        title = movie.title,
                        year = movie.year,
                        language = movie.language,
                        genres = movie.genres,
                        posterUrl = movie.posterUrl,
                        rating = movie.effectiveRating(userReviews.value.filter { it.movieId == movie.id }),
                        isUpcoming = movie.isUpcoming
                    )
                )
            }
            res.onFailure { _statusBanner.value = FirestoreErrorHandler.toUserMessage(it) }
        }
    }

    fun removeFromWatchlist(movieId: String) {
        viewModelScope.launch {
            cloudSyncRepo.removeWatchlist(_account.value?.uid, movieId)
        }
    }

    // ==================== CAST & PERSON ====================
    fun openPerson(person: Person) {
        _selectedPerson.value = person
        _personDetailLoading.value = cinemaRepo.isTmdbConfigured()
        viewModelScope.launch {
            val enriched = cinemaRepo.fetchPersonDetail(person)
            if (_selectedPerson.value?.id == person.id) {
                _selectedPerson.value = enriched
            }
            _personDetailLoading.value = false
        }
    }

    fun openPersonByIdOrName(personId: String, name: String, role: String = "Actor", profileUrl: String = "") {
        val curated = CuratedCatalogData.getPersonById(personId)
            ?: CuratedCatalogData.castDirectory.find { it.name.equals(name, ignoreCase = true) }
        val person = curated ?: Person(
            id = personId,
            tmdbId = personId.removePrefix("tmdb_p_").toIntOrNull(),
            name = name,
            role = role,
            profileUrl = profileUrl
        )
        openPerson(person)
    }

    // ==================== UPCOMING ALERTS ====================
    fun toggleUpcomingAlert(movie: Movie) {
        val exists = upcomingAlerts.value.any { it.movieId == movie.id }
        viewModelScope.launch {
            if (exists) {
                cloudSyncRepo.removeUpcomingAlert(_account.value?.uid, movie.id)
                _statusBanner.value = "Removed alert for ${movie.title}."
            } else {
                val alert = UpcomingAlertItem(
                    movieId = movie.id,
                    title = movie.title,
                    releaseDate = movie.releaseDate,
                    language = movie.language,
                    posterUrl = movie.posterUrl,
                    hasTrailer = movie.trailers.isNotEmpty(),
                    hasStreaming = movie.watchProviders?.hasAny == true
                )
                cloudSyncRepo.upsertUpcomingAlert(_account.value?.uid, alert, isUpdate = false)
                _statusBanner.value = "Tracking release updates for ${movie.title}."
            }
        }
    }

    fun checkLiveUpcomingUpdates() {
        val tracked = upcomingAlerts.value
        if (tracked.isEmpty()) {
            _statusBanner.value = "Track an upcoming movie first to check for live updates."
            return
        }
        if (!cinemaRepo.isTmdbConfigured()) {
            _statusBanner.value = "Live update checks require TMDB credentials in Settings. Release countdowns remain active offline."
            return
        }
        viewModelScope.launch {
            _checkingAlerts.value = true
            var updatesFound = 0
            tracked.forEachIndexed { idx, alert ->
                val baseMovie = CuratedCatalogData.getMovieById(alert.movieId)
                    ?: Movie(
                        id = alert.movieId,
                        tmdbId = alert.movieId.removePrefix("tmdb_").toIntOrNull(),
                        title = alert.title,
                        year = alert.releaseDate.take(4).toIntOrNull() ?: 2027,
                        releaseDate = alert.releaseDate,
                        language = alert.language,
                        genres = listOf("Upcoming")
                    )
                val fresh = cinemaRepo.fetchMovieDetail(baseMovie, preferences.value.ottRegion)
                val nowTrailer = fresh.trailers.isNotEmpty()
                val nowStream = fresh.watchProviders?.hasAny == true
                val dateChanged = fresh.releaseDate.isNotBlank() && fresh.releaseDate != alert.releaseDate
                val reasons = mutableListOf<String>()
                if (nowTrailer && !alert.hasTrailer) reasons += "Official trailer available"
                if (nowStream && !alert.hasStreaming) reasons += "Streaming providers listed"
                if (dateChanged) reasons += "Release date updated to ${fresh.releaseDate}"

                val updatedAlert = alert.copy(
                    releaseDate = fresh.releaseDate.ifBlank { alert.releaseDate },
                    posterUrl = fresh.posterUrl.ifBlank { alert.posterUrl },
                    hasTrailer = nowTrailer,
                    hasStreaming = nowStream,
                    lastCheckedMillis = System.currentTimeMillis()
                )
                cloudSyncRepo.upsertUpcomingAlert(_account.value?.uid, updatedAlert, isUpdate = true)
                if (reasons.isNotEmpty()) {
                    updatesFound++
                    UpcomingNotificationHelper.postUpdateNotification(
                        context = appContext,
                        notificationId = 5000 + idx,
                        movieTitle = alert.title,
                        updateDetails = reasons.joinToString(" • ")
                    )
                }
            }
            _checkingAlerts.value = false
            _statusBanner.value = if (updatesFound > 0) {
                "Found live updates for $updatesFound tracked title(s)!"
            } else {
                "All ${tracked.size} tracked upcoming titles are up to date."
            }
        }
    }

    // ==================== AI STUDIO ====================
    private fun makeWelcomeMessage(isGroup: Boolean = false): AiChatMessage = AiChatMessage(
        id = "welcome_${UUID.randomUUID().toString().take(8)}",
        isUser = false,
        text = if (isGroup) {
            "Your watch-party chat is ready. Share the invite link or add friends, then ask me to compare movies, settle a genre vote, or build a weekend double feature."
        } else {
            "What's on your mind today?"
        }
    )

    private fun makeTempThread(): AiChatThread = AiChatThread(
        id = "temp_${UUID.randomUUID().toString().take(8)}",
        title = "Temporary chat",
        isGroup = false,
        messages = emptyList(),
        updatedAtMillis = System.currentTimeMillis()
    )

    private fun hydrateAiThreads() {
        val loaded = aiThreadStore.loadThreads()
        val savedActive = aiThreadStore.loadActiveThreadId()
        if (loaded.isNotEmpty()) {
            val active = loaded.firstOrNull { it.id == savedActive } ?: loaded.first()
            _aiStudio.update {
                it.copy(
                    threads = loaded,
                    activeThreadId = active.id,
                    chatMessages = active.messages
                )
            }
        } else {
            val defaultThread = AiChatThread(
                id = "default-thread",
                title = "Movie Chat",
                isGroup = false,
                messages = emptyList()
            )
            _aiStudio.update {
                it.copy(
                    threads = listOf(defaultThread),
                    activeThreadId = defaultThread.id,
                    chatMessages = defaultThread.messages
                )
            }
        }
    }

    private fun updateAndPersistThreads(
        threads: List<AiChatThread>,
        activeId: String = _aiStudio.value.activeThreadId
    ) {
        val resolved = threads.firstOrNull { it.id == activeId } ?: threads.firstOrNull()
        _aiStudio.update {
            it.copy(
                threads = threads,
                activeThreadId = resolved?.id ?: activeId,
                isTempChat = false,
                tempThread = null,
                chatMessages = resolved?.messages ?: emptyList()
            )
        }
        if (resolved != null) {
            aiThreadStore.save(threads, resolved.id)
        }
    }

    fun toggleTempChat() {
        activeChatJob?.cancel()
        activeChatJob = null
        val currentlyTemp = _aiStudio.value.isTempChat
        if (currentlyTemp) {
            val savedActive = _aiStudio.value.threads.firstOrNull { it.id == _aiStudio.value.activeThreadId }
                ?: _aiStudio.value.threads.firstOrNull()
            _aiStudio.update {
                it.copy(
                    isTempChat = false,
                    tempThread = null,
                    chatLoading = false,
                    chatMessages = savedActive?.messages ?: emptyList()
                )
            }
            postBanner("Returned to saved chats")
        } else {
            val freshTemp = makeTempThread()
            _aiStudio.update {
                it.copy(
                    isTempChat = true,
                    tempThread = freshTemp,
                    chatLoading = false,
                    chatMessages = freshTemp.messages
                )
            }
            postBanner("Temporary chat — won't be saved to history")
        }
    }

    fun cancelAiChat() {
        val job = activeChatJob
        if (job != null && job.isActive) {
            job.cancel()
        }
        activeChatJob = null
        if (!_aiStudio.value.chatLoading) return

        val stoppedMsg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = false,
            text = "Response stopped."
        )
        val state = _aiStudio.value
        if (state.isTempChat) {
            val nextTemp = (state.tempThread ?: makeTempThread()).let {
                it.copy(messages = it.messages + stoppedMsg, updatedAtMillis = System.currentTimeMillis())
            }
            _aiStudio.update {
                it.copy(tempThread = nextTemp, chatMessages = nextTemp.messages, chatLoading = false)
            }
        } else {
            val targetId = state.activeThreadId
            val updated = state.threads.map {
                if (it.id == targetId) it.copy(messages = it.messages + stoppedMsg, updatedAtMillis = System.currentTimeMillis()) else it
            }
            val currentActive = updated.firstOrNull { it.id == targetId } ?: updated.firstOrNull()
            _aiStudio.update {
                it.copy(threads = updated, chatMessages = currentActive?.messages ?: emptyList(), chatLoading = false)
            }
            if (currentActive != null) aiThreadStore.save(updated, currentActive.id)
        }
    }

    fun createNewAiChat(isGroup: Boolean = false, initialTitle: String? = null): AiChatThread {
        activeChatJob?.cancel()
        activeChatJob = null
        val id = "thread_${UUID.randomUUID().toString().take(10)}"
        val title = initialTitle?.trim()?.takeIf { it.isNotBlank() }
            ?: if (isGroup) "Movie Night Group" else "New Movie Chat"
        val created = AiChatThread(
            id = id,
            title = title,
            isGroup = isGroup,
            messages = if (isGroup) listOf(makeWelcomeMessage(true)) else emptyList(),
            updatedAtMillis = System.currentTimeMillis()
        )
        val next = listOf(created) + _aiStudio.value.threads
        _aiStudio.update { it.copy(chatLoading = false) }
        updateAndPersistThreads(next, created.id)
        return created
    }

    fun selectAiThread(threadId: String) {
        activeChatJob?.cancel()
        activeChatJob = null
        val current = _aiStudio.value.threads
        if (current.none { it.id == threadId }) return
        _aiStudio.update { it.copy(chatLoading = false) }
        updateAndPersistThreads(current, threadId)
    }

    fun renameAiThread(threadId: String, newTitle: String) {
        if (_aiStudio.value.isTempChat) return
        val clean = newTitle.trim().take(48)
        if (clean.isBlank()) return
        val next = _aiStudio.value.threads.map {
            if (it.id == threadId) it.copy(title = clean, updatedAtMillis = System.currentTimeMillis()) else it
        }
        updateAndPersistThreads(next)
    }

    fun clearActiveAiThread() {
        activeChatJob?.cancel()
        activeChatJob = null
        val state = _aiStudio.value
        if (state.isTempChat) {
            val fresh = makeTempThread()
            _aiStudio.update { it.copy(tempThread = fresh, chatMessages = emptyList(), chatLoading = false) }
            return
        }
        val active = state.activeThread ?: return
        val next = state.threads.map {
            if (it.id == active.id) {
                it.copy(
                    messages = if (active.isGroup) listOf(makeWelcomeMessage(true)) else emptyList(),
                    updatedAtMillis = System.currentTimeMillis()
                )
            } else it
        }
        _aiStudio.update { it.copy(chatLoading = false) }
        updateAndPersistThreads(next)
    }

    fun deleteAiThread(threadId: String) {
        val remaining = _aiStudio.value.threads.filterNot { it.id == threadId }
        if (remaining.isEmpty()) {
            val fresh = AiChatThread(
                id = "thread_${UUID.randomUUID().toString().take(10)}",
                title = "Movie Chat",
                messages = emptyList()
            )
            updateAndPersistThreads(listOf(fresh), fresh.id)
        } else {
            val nextActive = if (_aiStudio.value.activeThreadId == threadId) remaining.first().id else _aiStudio.value.activeThreadId
            updateAndPersistThreads(remaining, nextActive)
        }
    }

    fun addMemberToActiveThread(rawName: String) {
        val clean = rawName.trim().take(28)
        if (clean.isBlank()) return
        val palette = listOf(0xFFE11D48L, 0xFF6366F1L, 0xFF10B981L, 0xFFF59E0BL, 0xFF0EA5E9L, 0xFF8B5CF6L)
        val active = if (_aiStudio.value.isTempChat) createNewAiChat(isGroup = true) else (_aiStudio.value.activeThread ?: createNewAiChat(isGroup = true))
        if (active.members.any { it.name.equals(clean, ignoreCase = true) }) return
        val member = AiChatMember(
            id = "mem_${UUID.randomUUID().toString().take(8)}",
            name = clean,
            colorHex = palette[active.members.size % palette.size]
        )
        val nextTitle = if (!active.isGroup && active.title == "New Movie Chat") "Movie Night with $clean" else active.title
        val next = _aiStudio.value.threads.map {
            if (it.id == active.id) {
                it.copy(
                    title = nextTitle,
                    isGroup = true,
                    members = it.members + member,
                    updatedAtMillis = System.currentTimeMillis()
                )
            } else it
        }
        updateAndPersistThreads(next, active.id)
        postBanner("Added $clean to watch-party chat")
    }

    fun removeMemberFromActiveThread(memberId: String) {
        val active = _aiStudio.value.activeThread ?: return
        if (_aiStudio.value.isTempChat) return
        val updatedMembers = active.members.filterNot { it.id == memberId }
        val next = _aiStudio.value.threads.map {
            if (it.id == active.id) {
                it.copy(members = updatedMembers, updatedAtMillis = System.currentTimeMillis())
            } else it
        }
        updateAndPersistThreads(next, active.id)
    }

    fun toggleMessageReaction(messageId: String, emoji: String) {
        val state = _aiStudio.value
        val active = state.activeThread ?: return
        val updatedMsgs = active.messages.map { msg ->
            if (msg.id != messageId) {
                msg
            } else {
                val hasMine = emoji in msg.myReactions
                val currentCount = msg.reactions[emoji] ?: 0
                val nextReactions = msg.reactions.toMutableMap()
                val nextMine = msg.myReactions.toMutableSet()
                if (hasMine) {
                    nextMine.remove(emoji)
                    val dec = currentCount - 1
                    if (dec <= 0) nextReactions.remove(emoji) else nextReactions[emoji] = dec
                } else {
                    nextMine.add(emoji)
                    nextReactions[emoji] = currentCount + 1
                }
                msg.copy(reactions = nextReactions, myReactions = nextMine)
            }
        }
        if (state.isTempChat) {
            val nextTemp = active.copy(messages = updatedMsgs, updatedAtMillis = System.currentTimeMillis())
            _aiStudio.update { it.copy(tempThread = nextTemp, chatMessages = updatedMsgs) }
        } else {
            val next = state.threads.map { thread ->
                if (thread.id == active.id) thread.copy(messages = updatedMsgs, updatedAtMillis = System.currentTimeMillis()) else thread
            }
            updateAndPersistThreads(next, active.id)
        }
    }

    fun sendAiChat(prompt: String, asMember: AiChatMember? = null, triggerAiReply: Boolean = true) {
        val clean = prompt.trim()
        if (clean.isBlank()) return
        val isTemp = _aiStudio.value.isTempChat
        val active = if (isTemp) {
            _aiStudio.value.tempThread ?: makeTempThread()
        } else {
            _aiStudio.value.activeThread ?: createNewAiChat()
        }
        val msg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = asMember == null,
            text = clean,
            senderName = asMember?.name,
            senderColorHex = asMember?.colorHex
        )

        if (isTemp) {
            val nextTemp = active.copy(
                messages = active.messages + msg,
                updatedAtMillis = System.currentTimeMillis()
            )
            _aiStudio.update { it.copy(tempThread = nextTemp, chatMessages = nextTemp.messages) }
        } else {
            val shouldAutoTitle = active.title == "New Movie Chat" || active.title == "Movie Chat"
            val autoTitle = if (shouldAutoTitle && asMember == null) {
                clean.replace(Regex("\\s+"), " ").take(34).trimEnd()
            } else active.title

            val threadsWithUserMsg = _aiStudio.value.threads.map {
                if (it.id == active.id) {
                    it.copy(
                        title = autoTitle,
                        messages = it.messages + msg,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                } else it
            }
            updateAndPersistThreads(threadsWithUserMsg, active.id)
        }

        if (!triggerAiReply) return

        activeChatJob?.cancel()
        _aiStudio.update { it.copy(chatLoading = true) }
        val targetThreadId = active.id
        val wasTemp = isTemp
        activeChatJob = viewModelScope.launch {
            try {
                val promptWithContext = if (active.isGroup && active.members.isNotEmpty()) {
                    val names = active.members.joinToString(", ") { it.name }
                    "In a friendly movie-night group chat with $names, reply concisely with clear headings and bullet points where helpful: $clean"
                } else {
                    "Reply with crisp, calm editorial formatting using short bold section headings, bullet points, or numbered steps where helpful: $clean"
                }

                val res = aiRepo.chatAboutCinema(promptWithContext, CuratedCatalogData.curatedMovies, preferences.value.aiProviderMode)
                val reply = when (res) {
                    is AiResult.Success -> {
                        val matchedIds = CuratedCatalogData.curatedMovies
                            .filter { res.data.contains(it.title, ignoreCase = true) }
                            .take(4)
                            .map { it.id }
                        AiChatMessage(
                            id = UUID.randomUUID().toString(),
                            isUser = false,
                            text = res.data,
                            recommendedMovieIds = matchedIds
                        )
                    }
                    is AiResult.Failure -> AiChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = res.reason
                    )
                }
                if (wasTemp) {
                    val current = _aiStudio.value
                    if (current.isTempChat && current.tempThread?.id == targetThreadId) {
                        val nextTemp = current.tempThread.copy(
                            messages = current.tempThread.messages + reply,
                            updatedAtMillis = System.currentTimeMillis()
                        )
                        _aiStudio.update {
                            it.copy(tempThread = nextTemp, chatMessages = nextTemp.messages, chatLoading = false)
                        }
                    } else {
                        _aiStudio.update { it.copy(chatLoading = false) }
                    }
                } else {
                    val latestThreads = _aiStudio.value.threads.map {
                        if (it.id == targetThreadId) {
                            it.copy(messages = it.messages + reply, updatedAtMillis = System.currentTimeMillis())
                        } else it
                    }
                    val currentActiveId = _aiStudio.value.activeThreadId
                    val currentActive = latestThreads.firstOrNull { it.id == currentActiveId } ?: latestThreads.firstOrNull()
                    _aiStudio.update {
                        it.copy(
                            threads = latestThreads,
                            chatMessages = if (it.isTempChat) it.chatMessages else (currentActive?.messages ?: emptyList()),
                            chatLoading = false
                        )
                    }
                    if (currentActive != null) {
                        aiThreadStore.save(latestThreads, currentActive.id)
                    }
                }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } finally {
                if (activeChatJob?.isActive != true) {
                    activeChatJob = null
                }
            }
        }
    }

    fun requestMoodRecommendations(mood: String, language: String, maxRuntimeMinutes: Int) {
        viewModelScope.launch {
            _aiStudio.update { it.copy(moodLoading = true, moodError = null) }
            when (val res = aiRepo.recommendByMood(mood, language, maxRuntimeMinutes, CuratedCatalogData.curatedMovies, preferences.value.aiProviderMode)) {
                is AiResult.Success -> _aiStudio.update {
                    it.copy(moodPicks = res.data, moodLoading = false, moodProviderLabel = res.providerUsed)
                }
                is AiResult.Failure -> _aiStudio.update {
                    it.copy(moodLoading = false, moodError = res.reason)
                }
            }
        }
    }

    fun runStoryLab(movieId: String, mode: String) {
        val movie = CuratedCatalogData.getMovieById(movieId) ?: return
        viewModelScope.launch {
            _aiStudio.update {
                it.copy(storyLabMovieId = movieId, storyLabMode = mode, storyLabLoading = true, storyLabError = null)
            }
            when (val res = aiRepo.generateStoryLab(movie, mode, preferences.value.aiProviderMode)) {
                is AiResult.Success -> _aiStudio.update {
                    it.copy(storyLabOutput = "${res.data}\n\n— ${res.providerUsed}", storyLabLoading = false)
                }
                is AiResult.Failure -> _aiStudio.update {
                    it.copy(storyLabLoading = false, storyLabError = res.reason)
                }
            }
        }
    }

    fun submitVoiceQuery(transcript: String, onSpeakResponse: (String) -> Unit) {
        val clean = transcript.trim()
        if (clean.isBlank()) return
        _aiStudio.update { it.copy(voiceTranscript = clean, voiceLoading = true, voiceError = null) }
        viewModelScope.launch {
            when (val res = aiRepo.chatAboutCinema("Answer conversationally in 2-3 spoken sentences: $clean", CuratedCatalogData.curatedMovies, preferences.value.aiProviderMode)) {
                is AiResult.Success -> {
                    _aiStudio.update { it.copy(voiceResponse = res.data, voiceLoading = false) }
                    onSpeakResponse(res.data)
                }
                is AiResult.Failure -> {
                    _aiStudio.update { it.copy(voiceLoading = false, voiceError = res.reason) }
                }
            }
        }
    }

    // ==================== PREFERENCES & KEYSTORE ====================
    fun setDarkTheme(enabled: Boolean) = viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    fun setTextureEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setTextureEnabled(enabled) }
    fun setTextureTheme(theme: TextureThemeId) = viewModelScope.launch { prefsRepo.setTextureTheme(theme) }
    fun setTextureIntensity(intensity: TextureIntensity) = viewModelScope.launch { prefsRepo.setTextureIntensity(intensity) }
    fun setLiquidGlassEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setLiquidGlassEnabled(enabled) }
    fun setLiquidGlassFrost(frost: Float) = viewModelScope.launch { prefsRepo.setLiquidGlassFrost(frost) }
    fun setUiLanguage(code: String) = viewModelScope.launch { prefsRepo.setUiLanguage(code) }
    fun setCurrency(currency: String) = viewModelScope.launch { prefsRepo.setCurrency(currency) }
    fun setOttRegion(region: String) = viewModelScope.launch { prefsRepo.setOttRegion(region) }
    fun setMotionMode(mode: String) = viewModelScope.launch { prefsRepo.setMotionMode(mode) }
    fun setAiProviderMode(mode: AiProviderMode) = viewModelScope.launch { prefsRepo.setAiProviderMode(mode) }

    fun saveApiCredentials(tmdbApiKey: String, tmdbReadToken: String, geminiKey: String, groqKey: String) {
        if (tmdbApiKey.isNotBlank()) vault.saveSecret(KeystoreVault.KEY_TMDB_API_KEY, tmdbApiKey)
        if (tmdbReadToken.isNotBlank()) vault.saveSecret(KeystoreVault.KEY_TMDB_READ_TOKEN, tmdbReadToken)
        if (geminiKey.isNotBlank()) vault.saveSecret(KeystoreVault.KEY_USER_GEMINI_KEY, geminiKey)
        if (groqKey.isNotBlank()) vault.saveSecret(KeystoreVault.KEY_USER_GROQ_KEY, groqKey)
        _credentialsStatus.value = readCredentialsStatus()

        if (vault.isTmdbConfigured()) {
            viewModelScope.launch {
                val testRes = cinemaRepo.testTmdbConnection()
                testRes.onSuccess { msg ->
                    _statusBanner.value = msg
                    loadLiveFeed(_liveCategory.value, 1)
                    hydrateCuratedArtworkIfConfigured()
                }.onFailure { err ->
                    _statusBanner.value = err.message ?: "Saved to Keystore, but TMDB test failed."
                }
            }
        } else {
            _statusBanner.value = "Credentials encrypted & stored in Android Keystore."
            loadLiveFeed(_liveCategory.value, 1)
        }
    }

    fun clearAllApiCredentials() {
        vault.clearAllSecrets()
        _credentialsStatus.value = readCredentialsStatus()
        _statusBanner.value = "All user-supplied credentials removed from Keystore."
        loadLiveFeed(_liveCategory.value, 1)
    }

    private fun readCredentialsStatus() = CredentialsStatus(
        hasTmdbKeyOrToken = vault.isTmdbConfigured(),
        hasUserGeminiKey = vault.getUserGeminiKey().isNotBlank(),
        hasUserGroqKey = vault.getUserGroqKey().isNotBlank()
    )
}
