package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.model.Movie
import com.example.data.model.PosterTheme
import com.example.data.model.WatchlistEntry
import com.example.ui.theme.AmberGold
import com.example.ui.theme.LocalCineNexusVisualStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

@Composable
fun CineNexusCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val style = LocalCineNexusVisualStyle.current
    val shape = RoundedCornerShape(style.cardCornerRadius)
    val baseSurface = MaterialTheme.colorScheme.surface
    val containerColor = if (style.liquidGlassEnabled) {
        val alpha = (0.94f - style.liquidGlassFrost * 0.34f).coerceIn(0.58f, 0.90f)
        baseSurface.copy(alpha = alpha)
    } else if (style.textureEnabled) {
        baseSurface.copy(alpha = 0.94f)
    } else {
        baseSurface
    }

    val borderStroke = when {
        style.strongInkBorder -> BorderStroke(1.8.dp, MaterialTheme.colorScheme.outline)
        style.liquidGlassEnabled -> BorderStroke(
            1.dp,
            if (style.isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.72f)
        )
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = shape,
        color = containerColor,
        border = borderStroke,
        tonalElevation = if (style.liquidGlassEnabled) 0.dp else 1.dp,
        shadowElevation = if (style.strongInkBorder) 0.dp else 2.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun EditorialPoster(
    title: String,
    year: Int,
    language: String,
    posterUrl: String,
    posterTheme: PosterTheme,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 0.68f,
    cornerRadius: Dp = 14.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(shape)
    ) {
        if (posterUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = posterUrl,
                contentDescription = "$title poster",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    ProceduralPosterFallback(title, year, language, posterTheme)
                },
                error = {
                    ProceduralPosterFallback(title, year, language, posterTheme)
                }
            )
        } else {
            ProceduralPosterFallback(title, year, language, posterTheme)
        }
    }
}

@Composable
fun ProceduralPosterFallback(
    title: String,
    year: Int,
    language: String,
    theme: PosterTheme,
    modifier: Modifier = Modifier
) {
    val bg1 = Color(theme.bg1Hex)
    val bg2 = Color(theme.bg2Hex)
    val accent = Color(theme.accentHex)
    val ink = Color(theme.inkHex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(bg1, bg2)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Editorial geometric motif matching posterTheme.motif
            val cx = size.width * 0.5f
            val cy = size.height * 0.44f
            val r = size.minDimension * 0.34f
            when (theme.motif) {
                "cosmos", "eclipse" -> {
                    drawCircle(accent.copy(alpha = 0.16f), radius = r * 1.25f, center = Offset(cx, cy))
                    drawCircle(accent.copy(alpha = 0.35f), radius = r * 0.72f, center = Offset(cx, cy), style = Stroke(width = 3f))
                    drawCircle(ink.copy(alpha = 0.18f), radius = r * 0.36f, center = Offset(cx + r * 0.2f, cy - r * 0.1f))
                }
                "crown", "gold" -> {
                    drawCircle(accent.copy(alpha = 0.14f), radius = r * 1.1f, center = Offset(cx, cy))
                    drawLine(accent.copy(alpha = 0.4f), Offset(size.width * 0.18f, cy), Offset(size.width * 0.82f, cy), strokeWidth = 3f)
                    drawCircle(accent.copy(alpha = 0.45f), radius = r * 0.25f, center = Offset(cx, cy - r * 0.35f))
                }
                "ocean", "desert" -> {
                    for (i in 0..3) {
                        val y = size.height * (0.35f + i * 0.11f)
                        drawLine(accent.copy(alpha = 0.22f + i * 0.05f), Offset(0f, y), Offset(size.width, y - 18f), strokeWidth = 4f)
                    }
                    drawCircle(accent.copy(alpha = 0.28f), radius = r * 0.5f, center = Offset(size.width * 0.72f, size.height * 0.24f))
                }
                else -> {
                    drawCircle(accent.copy(alpha = 0.15f), radius = r * 1.15f, center = Offset(cx, cy))
                    drawCircle(accent.copy(alpha = 0.30f), radius = r * 0.65f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
                }
            }
            // Subtle frame rule
            drawRect(
                color = ink.copy(alpha = 0.14f),
                topLeft = Offset(10f, 10f),
                size = androidx.compose.ui.geometry.Size(size.width - 20f, size.height - 20f),
                style = Stroke(width = 1.5f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = language.uppercase(),
                    color = accent,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = year.toString(),
                    color = ink.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column {
                Text(
                    text = title,
                    color = ink,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 19.sp
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(width = 28.dp, height = 3.dp)
                        .background(accent, RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@Composable
fun PersonAvatar(
    name: String,
    profileUrl: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val initials = name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "CN" }

    val palette = listOf(
        Color(0xFFBE123C), Color(0xFF1D4ED8), Color(0xFF047857),
        Color(0xFFB45309), Color(0xFF6D28D9), Color(0xFF0F766E)
    )
    val bgColor = palette[abs(name.hashCode()) % palette.size]

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        if (profileUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = profileUrl,
                contentDescription = "$name portrait",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Text(initials, color = bgColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                },
                error = {
                    Text(initials, color = bgColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                }
            )
        } else {
            Text(initials, color = bgColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
fun RatingPill(rating: Double, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = if (rating > 0.0) AmberGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = if (rating > 0.0) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (rating > 0.0) String.format(Locale.US, "%.1f", rating) else "TBA",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

object CinemaFormatters {
    private const val USD_TO_INR = 84.0

    fun formatMoney(amountUsd: Long, currency: String): String {
        if (amountUsd <= 0L) return "Not Disclosed"
        return if (currency == "INR") {
            val inr = amountUsd * USD_TO_INR
            val crores = inr / 10_000_000.0
            if (crores >= 100) {
                String.format(Locale.US, "₹%,.0f Cr", crores)
            } else {
                String.format(Locale.US, "₹%.1f Cr", crores)
            }
        } else {
            when {
                amountUsd >= 1_000_000_000L -> String.format(Locale.US, "$%.2fB", amountUsd / 1_000_000_000.0)
                amountUsd >= 1_000_000L -> String.format(Locale.US, "$%.1fM", amountUsd / 1_000_000.0)
                else -> String.format(Locale.US, "$%,d", amountUsd)
            }
        }
    }

    fun formatRoi(budget: Long, revenue: Long): String {
        if (budget <= 0L || revenue <= 0L) return "—"
        val multiple = revenue.toDouble() / budget.toDouble()
        return String.format(Locale.US, "%.1fx", multiple)
    }

    fun countdownLabel(releaseDate: String): String {
        if (releaseDate.isBlank()) return "Release Date TBA"
        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val target = sdf.parse(releaseDate) ?: return "Release: $releaseDate"
            val diffDays = TimeUnit.MILLISECONDS.toDays(target.time - Date().time)
            when {
                diffDays > 365 -> "In ${diffDays / 365}y ${(diffDays % 365) / 30}m ($releaseDate)"
                diffDays > 1 -> "In $diffDays days ($releaseDate)"
                diffDays == 1L -> "Releases tomorrow ($releaseDate)"
                diffDays == 0L -> "Releasing today!"
                else -> "Released $releaseDate"
            }
        }.getOrDefault("Release: $releaseDate")
    }

    fun smartGroupForWatchlist(entry: WatchlistEntry): String {
        val indianLangs = setOf("Telugu", "Hindi", "Tamil", "Kannada", "Malayalam")
        return when {
            entry.isUpcoming -> "Upcoming & Anticipated"
            entry.language in indianLangs -> "Indian Epics & Pan-India"
            entry.genres.any { it.equals("Sci-Fi", true) || it.equals("Fantasy", true) } -> "Sci-Fi & Multiverse"
            entry.language != "English" -> "World Cinema"
            entry.genres.any { it.equals("Action", true) || it.equals("Thriller", true) || it.equals("Crime", true) } -> "Action & Thrillers"
            else -> "Dramas & Classics"
        }
    }
}
