package com.example.data.model

data class PosterTheme(
    val bg1Hex: Long,
    val bg2Hex: Long,
    val accentHex: Long,
    val inkHex: Long,
    val motif: String
)

data class StudioInfo(
    val name: String,
    val originCountry: String = ""
)

data class CastCredit(
    val personId: String,
    val character: String,
    val name: String = "",
    val profileUrl: String = ""
)

data class ReviewItem(
    val id: String,
    val movieId: String,
    val movieTitle: String = "",
    val author: String,
    val rating: Int,
    val headline: String = "",
    val text: String,
    val date: String,
    val helpful: Int = 0,
    val isUserAuthored: Boolean = false
)

data class VideoTrailer(
    val id: String,
    val name: String,
    val site: String,
    val key: String,
    val type: String
) {
    val youtubeUrl: String get() = "https://www.youtube.com/watch?v=$key"
    val thumbnailUrl: String get() = "https://img.youtube.com/vi/$key/hqdefault.jpg"
}

data class WatchProvider(
    val providerId: Int,
    val name: String,
    val logoUrl: String,
    val category: String // "Stream", "Rent", "Buy"
)

data class WatchProvidersResult(
    val region: String,
    val link: String = "",
    val stream: List<WatchProvider> = emptyList(),
    val rent: List<WatchProvider> = emptyList(),
    val buy: List<WatchProvider> = emptyList()
) {
    val hasAny: Boolean get() = stream.isNotEmpty() || rent.isNotEmpty() || buy.isNotEmpty()
}

data class Movie(
    val id: String,
    val tmdbId: Int? = null,
    val title: String,
    val tagline: String = "",
    val year: Int,
    val releaseDate: String = "",
    val runtime: String = "TBA",
    val runtimeMinutes: Int = 0,
    val language: String,
    val genres: List<String>,
    val directorId: String? = null,
    val directorName: String = "",
    val producers: List<CastCredit> = emptyList(),
    val featured: Boolean = false,
    val budget: Long = 0L,
    val revenue: Long = 0L,
    val releaseStatus: String = "Released",
    val studios: List<StudioInfo> = emptyList(),
    val productionCountries: List<String> = emptyList(),
    val synopsis: String = "",
    val cast: List<CastCredit> = emptyList(),
    val posterTheme: PosterTheme = PosterTheme(0xFFFEE2E2, 0xFFFECACA, 0xFFBE123C, 0xFF7F1D1D, "cinema"),
    val posterUrl: String = "",
    val backdropUrl: String = "",
    val galleryUrls: List<String> = emptyList(),
    val trailers: List<VideoTrailer> = emptyList(),
    val watchProviders: WatchProvidersResult? = null,
    val baseRating: Double = 0.0,
    val voteCount: Int = 0,
    val reviews: List<ReviewItem> = emptyList(),
    val isLiveTmdb: Boolean = false
) {
    val isUpcoming: Boolean
        get() = genres.any { it.equals("Upcoming", ignoreCase = true) } ||
            releaseStatus.equals("Upcoming", ignoreCase = true) ||
            releaseStatus.equals("In Production", ignoreCase = true) ||
            releaseStatus.equals("Post Production", ignoreCase = true) ||
            releaseStatus.equals("Planned", ignoreCase = true)

    fun effectiveRating(extraReviews: List<ReviewItem> = emptyList()): Double {
        val all = reviews + extraReviews
        if (all.isNotEmpty()) {
            val avg = all.map { it.rating.toDouble() }.average()
            return if (baseRating > 0.0 && isLiveTmdb) ((baseRating * 2 + avg) / 3.0) else avg
        }
        return baseRating
    }
}

data class Person(
    val id: String,
    val tmdbId: Int? = null,
    val name: String,
    val role: String, // "Director", "Actor", "Producer"
    val nationality: String = "",
    val bio: String = "",
    val birthday: String = "",
    val placeOfBirth: String = "",
    val profileUrl: String = "",
    val galleryUrls: List<String> = emptyList(),
    val knownForCredits: List<PersonFilmCredit> = emptyList()
)

data class PersonFilmCredit(
    val movieId: String,
    val tmdbId: Int? = null,
    val title: String,
    val year: Int,
    val roleLabel: String, // Character name or "Director" / "Producer"
    val department: String, // "Acting", "Directing", "Producing"
    val posterUrl: String = "",
    val rating: Double = 0.0
)

data class UpcomingAlertItem(
    val movieId: String,
    val title: String,
    val releaseDate: String,
    val language: String,
    val posterUrl: String = "",
    val hasTrailer: Boolean = false,
    val hasStreaming: Boolean = false,
    val lastCheckedMillis: Long = System.currentTimeMillis(),
    val trackedAtMillis: Long = System.currentTimeMillis()
)

data class SmartFilterItem(
    val filterId: String,
    val label: String,
    val query: String,
    val genre: String = "",
    val language: String = "",
    val minRating: Double = 0.0,
    val maxRuntime: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class WatchlistEntry(
    val movieId: String,
    val title: String,
    val year: Int,
    val language: String,
    val genres: List<String>,
    val posterUrl: String = "",
    val rating: Double = 0.0,
    val isUpcoming: Boolean = false,
    val addedAtMillis: Long = System.currentTimeMillis()
)

data class UserAccount(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String? = null
)

enum class TmdbFeedCategory(val id: String, val label: String) {
    TRENDING("trending", "Trending"),
    NOW_PLAYING("now_playing", "Now Playing"),
    UPCOMING("upcoming", "Upcoming"),
    TELUGU("telugu", "Telugu Latest"),
    HINDI("hindi", "Hindi Latest"),
    TAMIL("tamil", "Tamil Latest"),
    SOUTH("south", "Kannada & Malayalam")
}

data class AiChatMember(
    val id: String,
    val name: String,
    val colorHex: Long,
    val photoUrl: String? = null
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val recommendedMovieIds: List<String> = emptyList(),
    val timestampMillis: Long = System.currentTimeMillis(),
    val senderName: String? = null,
    val senderColorHex: Long? = null,
    val reactions: Map<String, Int> = emptyMap(),
    val myReactions: Set<String> = emptySet()
)

data class AiChatThread(
    val id: String,
    val title: String,
    val isGroup: Boolean = false,
    val members: List<AiChatMember> = emptyList(),
    val messages: List<AiChatMessage> = emptyList(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class AiMoodPick(
    val movieId: String,
    val title: String,
    val reason: String,
    val matchScore: Int
)

enum class SortOption(val label: String) {
    RATING_DESC("Highest Rated"),
    REVIEWS_DESC("Most Reviewed"),
    YEAR_DESC("Newest First"),
    TITLE_ASC("Title (A–Z)")
}

enum class TextureThemeId(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val fontPairLabel: String,
    val accentHex: Long,
    val isDarkPalette: Boolean
) {
    AUTUMN("autumn", "Autumn Canopy", "Warm botanical parchment", "Cormorant + Lora", 0xFFE6A23C, true),
    SCRATCHED("scratched", "Noir Celluloid", "Silver-halide grain & scratches", "Syne + Space Mono", 0xFFFF2A4B, true),
    NEWSPAPER("newspaper", "Broadsheet Press", "Vintage print ink & rules", "Playfair + Newsreader", 0xFFB91C1C, false),
    FILMDUST("filmdust", "35mm Film Dust", "Archival contact sheet flecks", "Instrument + DM Sans", 0xFFBE123C, false),
    PLASTER("plaster", "Stucco Plaster", "Sculptural gallery limestone", "Cinzel + Plus Jakarta", 0xFFA16207, false),
    WRINKLED("wrinkled", "Crumpled Paper", "Tactile studio creases", "Fraunces + Space Grotesk", 0xFF2563EB, false);

    companion object {
        fun fromId(id: String): TextureThemeId = entries.find { it.id == id } ?: NEWSPAPER
    }
}

enum class TextureIntensity(val id: String, val label: String, val alphaMultiplier: Float) {
    SUBTLE("subtle", "Subtle", 0.55f),
    BALANCED("balanced", "Balanced", 1.0f),
    BOLD("bold", "Bold", 1.45f);

    companion object {
        fun fromId(id: String): TextureIntensity = entries.find { it.id == id } ?: BALANCED
    }
}

enum class AiProviderMode(val id: String, val label: String, val subtitle: String) {
    FIREBASE("firebase", "Built-in Gemini (Firebase)", "Ready out of the box via Firebase AI Logic"),
    GEMINI_KEY("gemini_key", "User Gemini API Key", "Uses your Keystore-encrypted Gemini key"),
    GROQ_KEY("groq_key", "User Groq API Key", "Uses your Keystore-encrypted Groq key");

    companion object {
        fun fromId(id: String): AiProviderMode = entries.find { it.id == id } ?: FIREBASE
    }
}
