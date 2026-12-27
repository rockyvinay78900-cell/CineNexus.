package com.example.data.remote

import com.example.data.catalog.CuratedCatalogData
import com.example.data.local.CachedMovieDao
import com.example.data.local.CachedMovieEntity
import com.example.data.local.CachedPersonDao
import com.example.data.local.CachedPersonEntity
import com.example.data.model.CastCredit
import com.example.data.model.Movie
import com.example.data.model.Person
import com.example.data.model.PersonFilmCredit
import com.example.data.model.ReviewItem
import com.example.data.model.StudioInfo
import com.example.data.model.TmdbFeedCategory
import com.example.data.model.VideoTrailer
import com.example.data.model.WatchProvider
import com.example.data.model.WatchProvidersResult
import com.example.data.security.KeystoreVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface LiveFeedState {
    data object Loading : LiveFeedState
    data class Live(val movies: List<Movie>, val page: Int, val hasMore: Boolean) : LiveFeedState
    data class Unconfigured(val sampleMovies: List<Movie>) : LiveFeedState
    data class OfflineFallback(val cachedMovies: List<Movie>, val message: String) : LiveFeedState
}

data class LiveSearchResult(
    val movies: List<Movie>,
    val people: List<Person>,
    val isLive: Boolean,
    val statusMessage: String? = null
)

interface CinemaDataSource {
    fun isTmdbConfigured(): Boolean
    suspend fun fetchLiveFeed(category: TmdbFeedCategory, page: Int = 1): LiveFeedState
    suspend fun fetchMovieDetail(movie: Movie, region: String): Movie
    suspend fun fetchLiveMovieByTmdbId(tmdbId: Int, region: String): Movie?
    suspend fun fetchPersonDetail(person: Person): Person
    suspend fun searchGlobal(query: String): LiveSearchResult
}

class CinemaRepository(
    private val vault: KeystoreVault,
    private val cachedMovieDao: CachedMovieDao,
    private val cachedPersonDao: CachedPersonDao
) : CinemaDataSource {

    companion object {
        private const val CURATED_ARTWORK_TAG = "curated_artwork"
        private val LANG_MAP = mapOf(
            "en" to "English", "te" to "Telugu", "hi" to "Hindi", "ta" to "Tamil",
            "kn" to "Kannada", "ml" to "Malayalam", "ko" to "Korean", "ja" to "Japanese",
            "fr" to "French", "it" to "Italian", "es" to "Spanish", "de" to "German"
        )
        private val GENRE_MAP = mapOf(
            28 to "Action", 12 to "Adventure", 16 to "Animation", 35 to "Comedy", 80 to "Crime",
            99 to "Documentary", 18 to "Drama", 10751 to "Family", 14 to "Fantasy", 36 to "Historical",
            27 to "Horror", 10402 to "Music", 9648 to "Mystery", 10749 to "Romance", 878 to "Sci-Fi",
            10770 to "TV Movie", 53 to "Thriller", 10752 to "War", 37 to "Western"
        )
    }

    override fun isTmdbConfigured(): Boolean = vault.isTmdbConfigured()

    suspend fun testTmdbConnection(): Result<String> = withContext(Dispatchers.IO) {
        val pair = buildService()
            ?: return@withContext Result.failure(IllegalStateException("No TMDB credentials saved."))
        val (api, apiKey) = pair
        try {
            val resp = api.getTrendingMovies(1, apiKey)
            Result.success("TMDB connected (${resp.results.size} live titles fetched). Loading posters...")
        } catch (e: Exception) {
            Result.failure(Exception("TMDB connection failed: ${e.localizedMessage ?: "check credentials or network"}"))
        }
    }

    suspend fun loadCachedCuratedPosters(): Map<String, Movie> = withContext(Dispatchers.IO) {
        val cached = cachedMovieDao.getByCategory(CURATED_ARTWORK_TAG).associateBy { it.movieId }
        buildMap {
            CuratedCatalogData.curatedMovies.forEach { base ->
                val hit = cached[base.id]
                if (hit != null && hit.posterUrl.isNotBlank()) {
                    put(
                        base.id,
                        base.copy(
                            tmdbId = hit.tmdbId ?: base.tmdbId,
                            posterUrl = hit.posterUrl,
                            backdropUrl = hit.backdropUrl.ifBlank { base.backdropUrl },
                            baseRating = if (hit.baseRating > 0.0 && base.baseRating == 0.0) hit.baseRating else base.baseRating
                        )
                    )
                }
            }
        }
    }

    suspend fun loadCachedPeoplePortraits(): Map<String, Person> = withContext(Dispatchers.IO) {
        val cached = cachedPersonDao.getAllOnce().associateBy { it.personId }
        buildMap {
            CuratedCatalogData.castDirectory.forEach { base ->
                val hit = cached[base.id]
                if (hit != null && hit.profileUrl.isNotBlank()) {
                    put(
                        base.id,
                        base.copy(
                            tmdbId = hit.tmdbId ?: base.tmdbId,
                            profileUrl = hit.profileUrl
                        )
                    )
                }
            }
        }
    }

    suspend fun hydrateCuratedMoviePoster(movie: Movie): Movie? = withContext(Dispatchers.IO) {
        if (movie.posterUrl.isNotBlank()) return@withContext movie
        val pair = buildService() ?: return@withContext null
        val (api, apiKey) = pair
        try {
            val searchTitle = if (movie.title == "Varanasi") "Varanasi Mahesh Babu" else movie.title
            val candidates = api.searchMovie(searchTitle, movie.year, apiKey).results
                .ifEmpty { api.searchMovie(movie.title, null, apiKey).results }
            val match = candidates.firstOrNull { !it.posterPath.isNullOrBlank() }
                ?: candidates.firstOrNull()
                ?: return@withContext null
            val poster = match.posterPath?.let { "${TmdbApiService.IMAGE_W500}$it" } ?: ""
            val backdrop = match.backdropPath?.let { "${TmdbApiService.IMAGE_W780}$it" } ?: ""
            if (poster.isBlank() && backdrop.isBlank()) return@withContext null
            val updated = movie.copy(
                tmdbId = match.id,
                posterUrl = poster,
                backdropUrl = backdrop.ifBlank { movie.backdropUrl },
                baseRating = if (movie.baseRating == 0.0 && (match.voteAverage ?: 0.0) > 0.0) {
                    ((match.voteAverage ?: 0.0) * 10).toInt() / 10.0
                } else {
                    movie.baseRating
                }
            )
            cachedMovieDao.upsert(updated.toCachedEntity(CURATED_ARTWORK_TAG))
            updated
        } catch (_: Exception) {
            null
        }
    }

    suspend fun hydratePersonPortrait(person: Person): Person? = withContext(Dispatchers.IO) {
        if (person.profileUrl.isNotBlank()) return@withContext person
        val pair = buildService() ?: return@withContext null
        val (api, apiKey) = pair
        try {
            val match = api.searchPerson(person.name, apiKey).results
                .firstOrNull { !it.profilePath.isNullOrBlank() }
                ?: return@withContext null
            val profileUrl = "${TmdbApiService.IMAGE_W342}${match.profilePath}"
            val updated = person.copy(
                tmdbId = match.id,
                profileUrl = profileUrl
            )
            cachedPersonDao.upsert(
                CachedPersonEntity(
                    personId = person.id,
                    tmdbId = match.id,
                    profileUrl = profileUrl,
                    cachedAtMillis = System.currentTimeMillis()
                )
            )
            updated
        } catch (_: Exception) {
            null
        }
    }

    private fun buildService(): Pair<TmdbApiService, String?>? {
        val token = vault.getEffectiveTmdbReadToken()
        val apiKey = vault.getEffectiveTmdbApiKey()
        if (token.isBlank() && apiKey.isBlank()) return null
        return TmdbApiService.create(token.ifBlank { null }) to (if (token.isBlank()) apiKey else null)
    }

    override suspend fun fetchLiveFeed(category: TmdbFeedCategory, page: Int): LiveFeedState =
        withContext(Dispatchers.IO) {
            val pair = buildService()
            if (pair == null) {
                val sample = fallbackCuratedForCategory(category)
                return@withContext LiveFeedState.Unconfigured(sample)
            }
            val (api, apiKey) = pair
            try {
                val response = when (category) {
                    TmdbFeedCategory.TRENDING -> api.getTrendingMovies(page, apiKey)
                    TmdbFeedCategory.NOW_PLAYING -> api.getNowPlaying(page, apiKey)
                    TmdbFeedCategory.UPCOMING -> api.getUpcoming(page, apiKey)
                    TmdbFeedCategory.TELUGU -> api.discoverMovies("te", "popularity.desc", page, apiKey)
                    TmdbFeedCategory.HINDI -> api.discoverMovies("hi", "popularity.desc", page, apiKey)
                    TmdbFeedCategory.TAMIL -> api.discoverMovies("ta", "popularity.desc", page, apiKey)
                    TmdbFeedCategory.SOUTH -> api.discoverMovies("kn|ml", "popularity.desc", page, apiKey)
                }
                val mapped = response.results.mapNotNull { dto -> dtoToMovie(dto, category == TmdbFeedCategory.UPCOMING) }
                if (page == 1 && mapped.isNotEmpty()) {
                    cachedMovieDao.upsertAll(mapped.map { it.toCachedEntity(category.id) })
                }
                LiveFeedState.Live(
                    movies = mapped,
                    page = response.page,
                    hasMore = response.page < response.totalPages.coerceAtMost(5)
                )
            } catch (e: Exception) {
                val cached = cachedMovieDao.getByCategory(category.id).map { it.toMovie() }
                val fallback = cached.ifEmpty { fallbackCuratedForCategory(category) }
                LiveFeedState.OfflineFallback(
                    cachedMovies = fallback,
                    message = "Live feed temporarily unreachable. Showing ${if (cached.isNotEmpty()) "offline cached" else "curated sample"} titles."
                )
            }
        }

    override suspend fun fetchMovieDetail(movie: Movie, region: String): Movie =
        withContext(Dispatchers.IO) {
            val pair = buildService() ?: return@withContext movie
            val (api, apiKey) = pair
            try {
                val resolvedTmdbId = movie.tmdbId ?: run {
                    val searchQuery = if (movie.title == "Varanasi") "Varanasi Mahesh Babu" else movie.title
                    val found = api.searchMovie(searchQuery, movie.year, apiKey).results.firstOrNull()
                        ?: api.searchMovie(movie.title, null, apiKey).results.firstOrNull()
                    found?.id
                } ?: return@withContext movie

                val detail = api.getMovieDetail(resolvedTmdbId, apiKey = apiKey)
                mergeDetailIntoMovie(movie, detail, region)
            } catch (_: Exception) {
                movie
            }
        }

    override suspend fun fetchLiveMovieByTmdbId(tmdbId: Int, region: String): Movie? =
        withContext(Dispatchers.IO) {
            val cached = cachedMovieDao.getById("tmdb_$tmdbId")?.toMovie()
            val pair = buildService() ?: return@withContext cached
            val (api, apiKey) = pair
            try {
                val detail = api.getMovieDetail(tmdbId, apiKey = apiKey)
                val base = cached ?: Movie(
                    id = "tmdb_$tmdbId",
                    tmdbId = tmdbId,
                    title = detail.title,
                    year = detail.releaseDate?.take(4)?.toIntOrNull() ?: 2025,
                    language = LANG_MAP[detail.originalLanguage] ?: "International",
                    genres = detail.genres.map { it.name },
                    isLiveTmdb = true
                )
                mergeDetailIntoMovie(base, detail, region)
            } catch (_: Exception) {
                cached
            }
        }

    override suspend fun fetchPersonDetail(person: Person): Person =
        withContext(Dispatchers.IO) {
            val pair = buildService() ?: return@withContext person
            val (api, apiKey) = pair
            try {
                val resolvedId = person.tmdbId ?: api.searchPerson(person.name, apiKey).results.firstOrNull()?.id
                    ?: return@withContext person
                val detail = api.getPersonDetail(resolvedId, apiKey = apiKey)
                val gallery = detail.images?.profiles
                    ?.take(6)
                    ?.map { "${TmdbApiService.IMAGE_W342}${it.filePath}" }
                    ?: emptyList()
                val actingCredits = detail.combinedCredits?.cast
                    ?.filter { it.mediaType == "movie" || it.title != null }
                    ?.sortedByDescending { it.voteAverage ?: 0.0 }
                    ?.take(12)
                    ?.map { c ->
                        PersonFilmCredit(
                            movieId = "tmdb_${c.id}",
                            tmdbId = c.id,
                            title = c.title ?: c.name ?: "Untitled",
                            year = c.releaseDate?.take(4)?.toIntOrNull() ?: 0,
                            roleLabel = c.character?.takeIf { it.isNotBlank() } ?: "Cast",
                            department = "Acting",
                            posterUrl = c.posterPath?.let { "${TmdbApiService.IMAGE_W342}$it" } ?: "",
                            rating = c.voteAverage ?: 0.0
                        )
                    } ?: emptyList()

                val crewCredits = detail.combinedCredits?.crew
                    ?.filter { (it.mediaType == "movie" || it.title != null) && (it.job == "Director" || it.job == "Producer") }
                    ?.distinctBy { "${it.id}_${it.job}" }
                    ?.take(10)
                    ?.map { c ->
                        PersonFilmCredit(
                            movieId = "tmdb_${c.id}",
                            tmdbId = c.id,
                            title = c.title ?: c.name ?: "Untitled",
                            year = c.releaseDate?.take(4)?.toIntOrNull() ?: 0,
                            roleLabel = c.job ?: "Crew",
                            department = if (c.job == "Director") "Directing" else "Producing",
                            posterUrl = c.posterPath?.let { "${TmdbApiService.IMAGE_W342}$it" } ?: "",
                            rating = c.voteAverage ?: 0.0
                        )
                    } ?: emptyList()

                person.copy(
                    tmdbId = detail.id,
                    bio = detail.biography?.takeIf { it.isNotBlank() } ?: person.bio,
                    birthday = detail.birthday ?: person.birthday,
                    placeOfBirth = detail.placeOfBirth ?: person.placeOfBirth,
                    profileUrl = detail.profilePath?.let { "${TmdbApiService.IMAGE_W342}$it" } ?: person.profileUrl,
                    galleryUrls = gallery.ifEmpty { person.galleryUrls },
                    knownForCredits = (crewCredits + actingCredits).distinctBy { "${it.movieId}_${it.department}" }
                )
            } catch (_: Exception) {
                person
            }
        }

    override suspend fun searchGlobal(query: String): LiveSearchResult =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isBlank()) return@withContext LiveSearchResult(emptyList(), emptyList(), false)

            val localMovies = CuratedCatalogData.curatedMovies.filter { m ->
                m.title.contains(trimmed, ignoreCase = true) ||
                    m.directorName.contains(trimmed, ignoreCase = true) ||
                    m.language.contains(trimmed, ignoreCase = true) ||
                    m.genres.any { it.contains(trimmed, ignoreCase = true) } ||
                    m.cast.any { it.name.contains(trimmed, ignoreCase = true) }
            }
            val localPeople = CuratedCatalogData.castDirectory.filter { p ->
                p.name.contains(trimmed, ignoreCase = true) ||
                    p.role.contains(trimmed, ignoreCase = true)
            }

            val pair = buildService()
            if (pair == null) {
                return@withContext LiveSearchResult(
                    movies = localMovies,
                    people = localPeople,
                    isLive = false,
                    statusMessage = "Showing curated catalog results. Add TMDB credentials in Settings for live global search."
                )
            }
            val (api, apiKey) = pair
            try {
                val res = api.searchMulti(trimmed, 1, apiKey)
                val liveMovies = res.results
                    .filter { it.mediaType == "movie" }
                    .mapNotNull { dtoToMovie(it, false) }
                val livePeople = res.results
                    .filter { it.mediaType == "person" }
                    .map { dto ->
                        Person(
                            id = "tmdb_p_${dto.id}",
                            tmdbId = dto.id,
                            name = dto.name ?: "Unknown",
                            role = when (dto.knownForDepartment) {
                                "Directing" -> "Director"
                                "Production" -> "Producer"
                                else -> "Actor"
                            },
                            profileUrl = dto.profilePath?.let { "${TmdbApiService.IMAGE_W342}$it" } ?: ""
                        )
                    }
                LiveSearchResult(
                    movies = (localMovies + liveMovies).distinctBy { it.title.lowercase() + it.year },
                    people = (localPeople + livePeople).distinctBy { it.name.lowercase() },
                    isLive = true
                )
            } catch (_: Exception) {
                LiveSearchResult(
                    movies = localMovies,
                    people = localPeople,
                    isLive = false,
                    statusMessage = "Live search unavailable offline — showing local curated results."
                )
            }
        }

    private fun dtoToMovie(dto: TmdbMovieDto, markUpcoming: Boolean): Movie? {
        val title = dto.title ?: dto.name ?: return null
        val release = dto.releaseDate ?: dto.firstAirDate ?: ""
        val year = release.take(4).toIntOrNull() ?: 2026
        val genres = (dto.genreIds ?: emptyList()).mapNotNull { GENRE_MAP[it] }.toMutableList()
        if (markUpcoming && !genres.contains("Upcoming")) genres.add("Upcoming")
        return Movie(
            id = "tmdb_${dto.id}",
            tmdbId = dto.id,
            title = title,
            year = year,
            releaseDate = release,
            language = LANG_MAP[dto.originalLanguage] ?: dto.originalLanguage?.uppercase() ?: "International",
            genres = genres.ifEmpty { listOf("Drama") },
            synopsis = dto.overview ?: "",
            posterUrl = dto.posterPath?.let { "${TmdbApiService.IMAGE_W500}$it" } ?: "",
            backdropUrl = dto.backdropPath?.let { "${TmdbApiService.IMAGE_W780}$it" } ?: "",
            baseRating = ((dto.voteAverage ?: 0.0) * 10).toInt() / 10.0,
            voteCount = dto.voteCount ?: 0,
            releaseStatus = if (markUpcoming) "Upcoming" else "Released",
            isLiveTmdb = true
        )
    }

    private fun mergeDetailIntoMovie(base: Movie, detail: TmdbMovieDetailDto, region: String): Movie {
        val runtimeMins = detail.runtime ?: base.runtimeMinutes
        val runtimeFormatted = if (runtimeMins > 0) "${runtimeMins / 60}h ${runtimeMins % 60}m" else base.runtime

        val director = detail.credits?.crew?.firstOrNull { it.job == "Director" }
        val producers = detail.credits?.crew
            ?.filter { it.job == "Producer" || it.job == "Executive Producer" }
            ?.distinctBy { it.id }
            ?.take(4)
            ?.map {
                CastCredit(
                    personId = "tmdb_p_${it.id}",
                    character = it.job ?: "Producer",
                    name = it.name,
                    profileUrl = it.profilePath?.let { p -> "${TmdbApiService.IMAGE_W342}$p" } ?: ""
                )
            } ?: base.producers

        val liveCast = detail.credits?.cast?.take(10)?.map { c ->
            val matchedCurated = CuratedCatalogData.castDirectory.find { it.name.equals(c.name, ignoreCase = true) }
            CastCredit(
                personId = matchedCurated?.id ?: "tmdb_p_${c.id}",
                character = c.character ?: "",
                name = c.name,
                profileUrl = c.profilePath?.let { p -> "${TmdbApiService.IMAGE_W342}$p" } ?: ""
            )
        } ?: emptyList()

        val gallery = detail.images?.backdrops
            ?.take(8)
            ?.map { "${TmdbApiService.IMAGE_W780}${it.filePath}" }
            ?: emptyList()

        val trailers = detail.videos?.results
            ?.filter { it.site.equals("YouTube", ignoreCase = true) && it.key.isNotBlank() }
            ?.sortedByDescending { it.type.equals("Trailer", ignoreCase = true) }
            ?.take(5)
            ?.map { VideoTrailer(it.id, it.name, it.site, it.key, it.type) }
            ?: emptyList()

        val regionData = detail.watchProviders?.results?.get(region)
            ?: detail.watchProviders?.results?.get("US")
            ?: detail.watchProviders?.results?.values?.firstOrNull()
        val providers = regionData?.let { r ->
            WatchProvidersResult(
                region = region,
                link = r.link ?: "",
                stream = r.flatrate?.map { WatchProvider(it.providerId, it.providerName, it.logoPath?.let { l -> "${TmdbApiService.IMAGE_W342}$l" } ?: "", "Stream") } ?: emptyList(),
                rent = r.rent?.map { WatchProvider(it.providerId, it.providerName, it.logoPath?.let { l -> "${TmdbApiService.IMAGE_W342}$l" } ?: "", "Rent") } ?: emptyList(),
                buy = r.buy?.map { WatchProvider(it.providerId, it.providerName, it.logoPath?.let { l -> "${TmdbApiService.IMAGE_W342}$l" } ?: "", "Buy") } ?: emptyList()
            )
        }

        val liveReviews = detail.reviews?.results?.take(5)?.map { r ->
            ReviewItem(
                id = "tmdb_rev_${r.id}",
                movieId = base.id,
                movieTitle = base.title,
                author = r.author.ifBlank { "Cinema Critic" },
                rating = (r.authorDetails?.rating?.toInt() ?: 8).coerceIn(1, 10),
                text = r.content.take(700),
                date = r.createdAt?.take(10) ?: "",
                helpful = 0
            )
        } ?: emptyList()

        return base.copy(
            tmdbId = detail.id,
            tagline = detail.tagline?.takeIf { it.isNotBlank() } ?: base.tagline,
            synopsis = detail.overview?.takeIf { it.isNotBlank() } ?: base.synopsis,
            releaseDate = detail.releaseDate?.takeIf { it.isNotBlank() } ?: base.releaseDate,
            runtime = runtimeFormatted,
            runtimeMinutes = runtimeMins,
            directorName = director?.name?.takeIf { it.isNotBlank() } ?: base.directorName,
            producers = producers.ifEmpty { base.producers },
            budget = detail.budget?.takeIf { it > 0 } ?: base.budget,
            revenue = detail.revenue?.takeIf { it > 0 } ?: base.revenue,
            releaseStatus = detail.status?.takeIf { it.isNotBlank() } ?: base.releaseStatus,
            studios = detail.productionCompanies.map { StudioInfo(it.name, it.originCountry ?: "") }.ifEmpty { base.studios },
            productionCountries = detail.productionCountries.map { it.name }.ifEmpty { base.productionCountries },
            posterUrl = detail.posterPath?.let { "${TmdbApiService.IMAGE_W500}$it" } ?: base.posterUrl,
            backdropUrl = detail.backdropPath?.let { "${TmdbApiService.IMAGE_W780}$it" } ?: base.backdropUrl,
            galleryUrls = gallery.ifEmpty { base.galleryUrls },
            trailers = trailers.ifEmpty { base.trailers },
            watchProviders = if (providers?.hasAny == true) providers else base.watchProviders,
            cast = liveCast.ifEmpty { base.cast },
            reviews = (base.reviews + liveReviews).distinctBy { it.id },
            baseRating = detail.voteAverage?.takeIf { it > 0.0 }?.let { (it * 10).toInt() / 10.0 } ?: base.baseRating,
            voteCount = detail.voteCount ?: base.voteCount
        )
    }

    private fun fallbackCuratedForCategory(category: TmdbFeedCategory): List<Movie> {
        return when (category) {
            TmdbFeedCategory.TRENDING -> CuratedCatalogData.curatedMovies.filter { it.featured || it.year >= 2022 }
            TmdbFeedCategory.NOW_PLAYING -> CuratedCatalogData.curatedMovies.filter { it.year == 2026 && !it.isUpcoming }
            TmdbFeedCategory.UPCOMING -> CuratedCatalogData.curatedMovies.filter { it.isUpcoming }
            TmdbFeedCategory.TELUGU -> CuratedCatalogData.curatedMovies.filter { it.language == "Telugu" }
            TmdbFeedCategory.HINDI -> CuratedCatalogData.curatedMovies.filter { it.language == "Hindi" }
            TmdbFeedCategory.TAMIL -> CuratedCatalogData.curatedMovies.filter { it.language == "Tamil" }
            TmdbFeedCategory.SOUTH -> CuratedCatalogData.curatedMovies.filter { it.language == "Kannada" || it.language == "Malayalam" }
        }
    }

    private fun Movie.toCachedEntity(categoryTag: String): CachedMovieEntity = CachedMovieEntity(
        movieId = id,
        tmdbId = tmdbId,
        title = title,
        tagline = tagline,
        year = year,
        releaseDate = releaseDate,
        runtime = runtime,
        runtimeMinutes = runtimeMinutes,
        language = language,
        genresCsv = genres.joinToString(","),
        directorName = directorName,
        synopsis = synopsis,
        posterUrl = posterUrl,
        backdropUrl = backdropUrl,
        baseRating = baseRating,
        budget = budget,
        revenue = revenue,
        releaseStatus = releaseStatus,
        categoryTag = categoryTag,
        cachedAtMillis = System.currentTimeMillis()
    )

    private fun CachedMovieEntity.toMovie(): Movie = Movie(
        id = movieId,
        tmdbId = tmdbId,
        title = title,
        tagline = tagline,
        year = year,
        releaseDate = releaseDate,
        runtime = runtime,
        runtimeMinutes = runtimeMinutes,
        language = language,
        genres = genresCsv.split(",").filter { it.isNotBlank() },
        directorName = directorName,
        synopsis = synopsis,
        posterUrl = posterUrl,
        backdropUrl = backdropUrl,
        baseRating = baseRating,
        budget = budget,
        revenue = revenue,
        releaseStatus = releaseStatus,
        isLiveTmdb = true
    )
}
