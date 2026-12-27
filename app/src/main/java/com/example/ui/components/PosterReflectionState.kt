package com.example.ui.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.Movie
import com.example.data.model.PosterTheme
import com.example.data.model.WatchlistEntry

/**
 * Lightweight descriptor for one movie poster mirrored inside the floating Liquid Glass
 * bottom tab bar. Holds both an optional live TMDB artwork URL and rich editorial gradient
 * fallback colors so the reflection stays vibrant offline or without a TMDB key.
 */
data class PosterReflectionSlot(
    val id: String,
    val posterUrl: String,
    val colorStart: Color,
    val colorEnd: Color,
    val accentColor: Color,
    val centerXFraction: Float, // 0f = left edge, 1f = right edge
    val weight: Float = 1f      // 0f..1f proximity to lower focal band
)

/**
 * Snapshot rendered by the floating bottom tab bar's optical reflection layer.
 */
data class PosterReflectionSnapshot(
    val slots: List<PosterReflectionSlot> = emptyList(),
    val heroPrimaryColor: Color = Color(0xFFE11D48),
    val heroSecondaryColor: Color = Color(0xFF1E293B),
    val heroAccentColor: Color = Color(0xFFF59E0B),
    val heroPosterUrl: String = "",
    val scrollShiftFraction: Float = 0f
)

/**
 * Shared state channel connecting scrollable content feeds (Discover, Live, Watchlist)
 * with the floating Liquid Glass bottom chrome.
 */
@Stable
class PosterReflectionController {
    var snapshot by mutableStateOf(PosterReflectionSnapshot())
        private set

    /** Smoothed horizontal optical sway driven by vertical scroll velocity (-1f..1f). */
    var velocitySway by mutableFloatStateOf(0f)

    fun updateSlots(
        slots: List<PosterReflectionSlot>,
        scrollShiftFraction: Float = snapshot.scrollShiftFraction
    ) {
        val next = snapshot.copy(
            slots = slots.take(3),
            scrollShiftFraction = scrollShiftFraction.coerceIn(-1f, 1f)
        )
        if (next != snapshot) {
            snapshot = next
        }
    }

    fun updateHero(movie: Movie?) {
        if (movie == null) return
        val start = Color(movie.posterTheme.bg1Hex.toInt())
        val end = Color(movie.posterTheme.bg2Hex.toInt())
        val accent = Color(movie.posterTheme.accentHex.toInt())
        val next = snapshot.copy(
            heroPrimaryColor = accent,
            heroSecondaryColor = if (start != accent) start else end,
            heroAccentColor = end,
            heroPosterUrl = movie.posterUrl
        )
        if (next != snapshot) {
            snapshot = next
        }
    }

    fun clearSlots() {
        if (snapshot.slots.isNotEmpty() || snapshot.scrollShiftFraction != 0f) {
            snapshot = snapshot.copy(slots = emptyList(), scrollShiftFraction = 0f)
        }
    }
}

val LocalPosterReflectionController = staticCompositionLocalOf { PosterReflectionController() }

fun Movie.toReflectionSlot(centerXFraction: Float, weight: Float = 1f): PosterReflectionSlot {
    return PosterReflectionSlot(
        id = id,
        posterUrl = posterUrl,
        colorStart = Color(posterTheme.bg1Hex.toInt()),
        colorEnd = Color(posterTheme.bg2Hex.toInt()),
        accentColor = Color(posterTheme.accentHex.toInt()),
        centerXFraction = centerXFraction.coerceIn(0f, 1f),
        weight = weight.coerceIn(0f, 1f)
    )
}

fun WatchlistEntry.toReflectionSlot(
    posterTheme: PosterTheme,
    resolvedPosterUrl: String,
    centerXFraction: Float,
    weight: Float = 1f
): PosterReflectionSlot {
    return PosterReflectionSlot(
        id = movieId,
        posterUrl = resolvedPosterUrl,
        colorStart = Color(posterTheme.bg1Hex.toInt()),
        colorEnd = Color(posterTheme.bg2Hex.toInt()),
        accentColor = Color(posterTheme.accentHex.toInt()),
        centerXFraction = centerXFraction.coerceIn(0f, 1f),
        weight = weight.coerceIn(0f, 1f)
    )
}
