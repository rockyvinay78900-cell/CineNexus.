package com.example.ui.components

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Movie
import com.example.ui.theme.LocalCineNexusVisualStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

data class FloatingTabDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val ambientTint: Color,
    val isAction: Boolean = false
)

/**
 * Translucent Liquid Glass pill surface that hovers over scrollable content,
 * subtly refracting live poster reflections, ambient hero color, and light as [scrollPhase] shifts.
 */
@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    ambientTint: Color = MaterialTheme.colorScheme.primary,
    scrollPhase: Float = 0f,
    elevation: Dp = 12.dp,
    reflection: PosterReflectionSnapshot? = null,
    velocitySway: Float = 0f,
    reflectionIntensity: Float = 0f,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val style = LocalCineNexusVisualStyle.current
    val baseSurface = MaterialTheme.colorScheme.surface
    val isDark = style.isDark

    val glassAlpha = if (style.liquidGlassEnabled) {
        val darkOffset = if (isDark) -0.06f else 0.02f
        (0.86f - style.liquidGlassFrost * 0.20f + darkOffset).coerceIn(if (isDark) 0.60f else 0.72f, 0.90f)
    } else {
        if (isDark) 0.84f else 0.90f
    }

    val effectiveTint = if (reflection != null && reflectionIntensity > 0f) {
        val slotAccent = reflection.slots.maxByOrNull { it.weight }?.accentColor ?: reflection.heroPrimaryColor
        lerp(ambientTint, slotAccent, (0.34f * reflectionIntensity).coerceIn(0f, 0.38f))
    } else {
        ambientTint
    }

    val specularTop = if (isDark) {
        lerp(Color.White, effectiveTint, 0.18f).copy(alpha = 0.28f)
    } else {
        Color.White.copy(alpha = 0.94f)
    }
    val specularBottom = if (isDark) effectiveTint.copy(alpha = 0.22f) else Color(0xFF94A3B8).copy(alpha = 0.28f)
    val refractionPrimary = effectiveTint.copy(alpha = if (isDark) 0.12f else 0.07f)
    val refractionSecondary = Color(0xFF8B5CF6).copy(alpha = if (isDark) 0.07f else 0.04f)
    val refractionCyan = Color(0xFF38BDF8).copy(alpha = if (isDark) 0.06f else 0.04f)

    Surface(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = if (isDark) Color.Black.copy(alpha = 0.56f) else Color(0xFF0F172A).copy(alpha = 0.16f),
                spotColor = effectiveTint.copy(alpha = if (isDark) 0.34f else 0.14f)
            )
            .clip(shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = shape,
        color = baseSurface.copy(alpha = glassAlpha),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(specularTop, specularBottom, specularTop.copy(alpha = 0.36f))
            )
        )
    ) {
        Box(
            modifier = Modifier.drawBehind {
                val shiftX = size.width * (0.5f + 0.32f * sin(scrollPhase) + 0.08f * velocitySway)
                val shiftY = size.height * (0.5f + 0.22f * cos(scrollPhase * 0.8f))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(refractionPrimary, refractionSecondary, Color.Transparent),
                        center = Offset(shiftX, shiftY),
                        radius = size.maxDimension * 0.72f
                    )
                )
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.10f else 0.34f),
                            refractionCyan,
                            Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width * 0.45f, size.height)
                    )
                )
            }
        ) {
            if (reflection != null && reflectionIntensity > 0.02f) {
                PosterReflectionBackdropLayer(
                    reflection = reflection,
                    velocitySway = velocitySway,
                    intensity = reflectionIntensity,
                    isDark = isDark,
                    baseSurface = baseSurface,
                    reducedMotion = style.reducedMotion,
                    modifier = Modifier.matchParentSize()
                )
            }
            content()
        }
    }
}

/**
 * Subtle Netflix-inspired live scroll-tracked poster mirror layer clipped cleanly inside a flat
 * Liquid Glass pill. Tuned with a calmer frosted veil so icons and labels stay sharp.
 */
@Composable
private fun PosterReflectionBackdropLayer(
    reflection: PosterReflectionSnapshot,
    velocitySway: Float,
    intensity: Float,
    isDark: Boolean,
    baseSurface: Color,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val animHeroPrimary by animateColorAsState(
        targetValue = reflection.heroPrimaryColor,
        animationSpec = tween(durationMillis = if (reducedMotion) 140 else 520),
        label = "reflection_hero_primary"
    )
    val animHeroSecondary by animateColorAsState(
        targetValue = reflection.heroSecondaryColor,
        animationSpec = tween(durationMillis = if (reducedMotion) 140 else 520),
        label = "reflection_hero_secondary"
    )
    val animHeroAccent by animateColorAsState(
        targetValue = reflection.heroAccentColor,
        animationSpec = tween(durationMillis = if (reducedMotion) 140 else 520),
        label = "reflection_hero_accent"
    )
    val animatedIntensity by animateFloatAsState(
        targetValue = intensity.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (reducedMotion) 120 else 220),
        label = "reflection_intensity"
    )

    val maxBleed = (if (isDark) 0.30f else 0.16f) * animatedIntensity
    val swayFactor = if (reducedMotion) 0f else velocitySway.coerceIn(-1f, 1f)
    val canHardwareBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(modifier = modifier) {
        // 1. Subtle Ambient Hero Underglow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                animHeroPrimary.copy(alpha = maxBleed * 0.68f),
                                animHeroSecondary.copy(alpha = maxBleed * 0.32f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * (0.28f + 0.10f * swayFactor), size.height * 0.10f),
                            radius = size.maxDimension * 0.85f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                animHeroAccent.copy(alpha = maxBleed * 0.48f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * (0.76f + 0.08f * swayFactor), size.height * 0.24f),
                            radius = size.maxDimension * 0.72f
                        )
                    )
                }
        )

        // 2. Softly Blurred Vertically Flipped Poster Mirror Strip
        if (!reducedMotion && animatedIntensity > 0.08f) {
            val activeSlots = reflection.slots
            val mirrorModifier = Modifier
                .fillMaxSize()
                .then(if (canHardwareBlur) Modifier.blur(16.dp) else Modifier)

            if (activeSlots.isNotEmpty()) {
                Row(
                    modifier = mirrorModifier.graphicsLayer {
                        scaleY = -1f
                        translationX = swayFactor * 10.dp.toPx()
                        translationY = reflection.scrollShiftFraction * 4.dp.toPx()
                        alpha = (maxBleed * 1.18f).coerceIn(0f, if (isDark) 0.40f else 0.22f)
                    },
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    activeSlots.forEach { slot ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            slot.accentColor.copy(alpha = 0.82f * slot.weight),
                                            slot.colorStart.copy(alpha = 0.76f * slot.weight),
                                            slot.colorEnd.copy(alpha = 0.64f * slot.weight)
                                        )
                                    )
                                )
                        ) {
                            if (slot.posterUrl.isNotBlank()) {
                                AsyncImage(
                                    model = slot.posterUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    alpha = (0.72f * slot.weight).coerceIn(0f, 0.80f),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = 1.24f
                                            scaleY = 1.24f
                                        }
                                )
                            }
                        }
                    }
                }
            } else if (reflection.heroPosterUrl.isNotBlank()) {
                AsyncImage(
                    model = reflection.heroPosterUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = mirrorModifier
                        .graphicsLayer {
                            scaleX = 1.25f
                            scaleY = -1.32f
                            translationX = swayFactor * 8.dp.toPx()
                            alpha = (maxBleed * 0.92f).coerceIn(0f, if (isDark) 0.30f else 0.16f)
                        }
                )
            }
        }

        // 3. Balanced Frosted Vertical Veil + Delicate Upper Specular Meniscus
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val topVeilAlpha = if (isDark) 0.42f else 0.58f
                    val midVeilAlpha = if (isDark) 0.68f else 0.80f
                    val botVeilAlpha = if (isDark) 0.90f else 0.93f
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to baseSurface.copy(alpha = topVeilAlpha),
                            0.50f to baseSurface.copy(alpha = midVeilAlpha),
                            1.0f to baseSurface.copy(alpha = botVeilAlpha)
                        )
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = (if (isDark) 0.13f else 0.44f) * animatedIntensity.coerceAtLeast(0.5f)),
                            0.20f to animHeroPrimary.copy(alpha = (if (isDark) 0.08f else 0.05f) * animatedIntensity),
                            0.36f to Color.Transparent
                        )
                    )
                }
        )
    }
}

/**
 * Clean, flat single-row Liquid Glass Floating Bottom Navigation Chrome:
 * 1. Uniform rounded capsule with 5 evenly aligned slots (Discover · Live · AI · Cast · Watchlist).
 * 2. Smooth flat sliding glass lens behind the active slot (no curved notch or lifted bubble).
 * 3. Subtle live Netflix-style poster reflection softened cleanly beneath the frosted veil.
 * 4. Keeps the detached circular Search button on the right and collapses cleanly on scroll.
 */
@Composable
fun FloatingLiquidTabChrome(
    destinations: List<FloatingTabDestination>,
    currentRoute: String,
    watchlistCount: Int,
    isCollapsed: Boolean,
    isSearchMorphed: Boolean,
    searchQuery: String,
    quickMatches: List<Movie>,
    scrollPhase: Float,
    reflection: PosterReflectionSnapshot = PosterReflectionSnapshot(),
    velocitySway: Float = 0f,
    reflectionIntensity: Float = 1f,
    onSelectTab: (String) -> Unit,
    onExpandFromPill: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onStartVoiceAssistant: () -> Unit = {},
    onOpenSearchMorph: () -> Unit,
    onCloseSearchMorph: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSubmitAiSmartSearch: (String) -> Unit,
    onOpenMovie: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalCineNexusVisualStyle.current
    val density = LocalDensity.current
    val isKeyboardVisible = WindowInsets.ime.getBottom(density) > 0
    val activeDest = destinations.find { it.route == currentRoute && !it.isAction }
        ?: destinations.firstOrNull { !it.isAction }
        ?: destinations.first()

    BackHandler(enabled = isSearchMorphed) {
        onCloseSearchMorph()
    }

    val shouldShowChrome = isSearchMorphed || !isKeyboardVisible

    AnimatedVisibility(
        visible = shouldShowChrome,
        modifier = modifier
            .fillMaxWidth()
            .then(if (isSearchMorphed) Modifier.imePadding() else Modifier)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        enter = if (style.reducedMotion) fadeIn(tween(150)) else slideInVertically(
            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
        ) { it } + fadeIn(tween(180)),
        exit = if (style.reducedMotion) fadeOut(tween(120)) else slideOutVertically(
            animationSpec = tween(180)
        ) { it } + fadeOut(tween(140))
    ) {
        AnimatedContent(
            targetState = isSearchMorphed,
            transitionSpec = {
                if (style.reducedMotion) {
                    fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                } else {
                    (fadeIn(tween(200)) + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.82f))) togetherWith
                        (fadeOut(tween(140)) + scaleOut(targetScale = 0.95f))
                }
            },
            label = "floating_search_morph"
        ) { searchActive ->
            if (searchActive) {
                MorphedLiquidSearchBar(
                    query = searchQuery,
                    quickMatches = quickMatches,
                    ambientTint = activeDest.ambientTint,
                    scrollPhase = scrollPhase,
                    reflection = reflection,
                    velocitySway = velocitySway,
                    reflectionIntensity = reflectionIntensity * 0.22f,
                    onQueryChange = onSearchQueryChange,
                    onSubmitAiSmart = { onSubmitAiSmartSearch(searchQuery) },
                    onOpenMovie = { movie ->
                        onCloseSearchMorph()
                        onOpenMovie(movie)
                    },
                    onClose = onCloseSearchMorph
                )
            } else {
                FlatPillBarStage(
                    destinations = destinations,
                    activeDest = activeDest,
                    watchlistCount = watchlistCount,
                    isCollapsed = isCollapsed,
                    scrollPhase = scrollPhase,
                    reflection = reflection,
                    velocitySway = velocitySway,
                    reflectionIntensity = reflectionIntensity * 0.72f,
                    reducedMotion = style.reducedMotion,
                    onSelectTab = onSelectTab,
                    onExpandFromPill = onExpandFromPill,
                    onOpenAiStudio = onOpenAiStudio,
                    onOpenSearchMorph = onOpenSearchMorph
                )
            }
        }
    }
}

@Composable
private fun FlatPillBarStage(
    destinations: List<FloatingTabDestination>,
    activeDest: FloatingTabDestination,
    watchlistCount: Int,
    isCollapsed: Boolean,
    scrollPhase: Float,
    reflection: PosterReflectionSnapshot,
    velocitySway: Float,
    reflectionIntensity: Float,
    reducedMotion: Boolean,
    onSelectTab: (String) -> Unit,
    onExpandFromPill: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenSearchMorph: () -> Unit
) {
    AnimatedContent(
        targetState = isCollapsed,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(tween(140)) togetherWith fadeOut(tween(120))
            } else {
                (fadeIn(tween(220)) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMedium)
                )) togetherWith (fadeOut(tween(150)) + scaleOut(targetScale = 0.95f))
            }
        },
        label = "floating_tab_collapse"
    ) { collapsed ->
        if (!collapsed) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlatLiquidTabCapsule(
                    destinations = destinations,
                    activeDest = activeDest,
                    watchlistCount = watchlistCount,
                    scrollPhase = scrollPhase,
                    reflection = reflection,
                    velocitySway = velocitySway,
                    reflectionIntensity = reflectionIntensity,
                    reducedMotion = reducedMotion,
                    onSelectTab = onSelectTab,
                    onOpenAiStudio = onOpenAiStudio,
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .testTag("floating_tab_capsule_expanded")
                )

                DetachedSearchCircleButton(
                    size = 60.dp,
                    ambientTint = activeDest.ambientTint,
                    scrollPhase = scrollPhase,
                    reflection = reflection,
                    velocitySway = velocitySway,
                    reflectionIntensity = reflectionIntensity * 0.72f,
                    onClick = onOpenSearchMorph
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("floating_tab_bar_collapsed"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassPill(
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("floating_tab_minimized_pill"),
                    ambientTint = activeDest.ambientTint,
                    scrollPhase = scrollPhase,
                    reflection = reflection,
                    velocitySway = velocitySway,
                    reflectionIntensity = reflectionIntensity * 0.85f,
                    onClick = onExpandFromPill
                ) {
                    Row(
                        modifier = Modifier
                            .height(52.dp)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = activeDest.icon,
                            contentDescription = "Expand navigation from ${activeDest.label}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = activeDest.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Default.UnfoldMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                CompactAiOrbButton(
                    size = 52.dp,
                    scrollPhase = scrollPhase,
                    reflection = reflection,
                    velocitySway = velocitySway,
                    reflectionIntensity = reflectionIntensity * 0.65f,
                    onClick = onOpenAiStudio
                )

                DetachedSearchCircleButton(
                    size = 52.dp,
                    ambientTint = activeDest.ambientTint,
                    scrollPhase = scrollPhase,
                    reflection = reflection,
                    velocitySway = velocitySway,
                    reflectionIntensity = reflectionIntensity * 0.65f,
                    onClick = onOpenSearchMorph
                )
            }
        }
    }
}

/**
 * Clean flat 5-slot full-capsule Liquid Glass tab bar:
 * - Uniform rounded capsule (CircleShape) with zero cutout notches or protruding bubbles.
 * - Flat internal sliding glass highlight pill gliding cleanly with gentle spring physics.
 * - Compact inline AI sparkle emblem centered at index 2 launching the 3D Dot Mascot intro.
 */
@Composable
private fun FlatLiquidTabCapsule(
    destinations: List<FloatingTabDestination>,
    activeDest: FloatingTabDestination,
    watchlistCount: Int,
    scrollPhase: Float,
    reflection: PosterReflectionSnapshot,
    velocitySway: Float,
    reflectionIntensity: Float,
    reducedMotion: Boolean,
    onSelectTab: (String) -> Unit,
    onOpenAiStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalCineNexusVisualStyle.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isDark = style.isDark

    val activeIndex = destinations.indexOfFirst { it.route == activeDest.route }.coerceAtLeast(0)
    val latestDestinations by rememberUpdatedState(destinations)
    val latestActiveIndex by rememberUpdatedState(activeIndex)
    val latestOnSelectTab by rememberUpdatedState(onSelectTab)
    val latestReducedMotion by rememberUpdatedState(reducedMotion)

    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    val slotWidthPx = if (destinations.isNotEmpty() && trackWidthPx > 0f) {
        trackWidthPx / destinations.size
    } else {
        0f
    }
    val latestTrackWidthPx by rememberUpdatedState(trackWidthPx)

    var isDragging by remember { mutableStateOf(false) }
    var hasInitializedCenter by remember { mutableStateOf(false) }

    val lensCenterAnim = remember { Animatable(0f) }
    val stretchAnim = remember { Animatable(0f) }
    val velocityLeanAnim = remember { Animatable(0f) }
    val aiTapScale = remember { Animatable(1f) }

    val reflectedLensHue = remember(reflection, activeDest.ambientTint, reflectionIntensity) {
        val dominant = reflection.slots.maxByOrNull { it.weight }?.accentColor ?: reflection.heroPrimaryColor
        lerp(activeDest.ambientTint, dominant, (0.35f * reflectionIntensity).coerceIn(0f, 0.40f))
    }

    val animatedLensTint by animateColorAsState(
        targetValue = reflectedLensHue,
        animationSpec = tween(durationMillis = if (reducedMotion) 120 else 280),
        label = "flat_lens_tint"
    )

    // Keep the flat sliding glass lens locked cleanly under the active tab slot
    LaunchedEffect(activeIndex, slotWidthPx, isDragging) {
        if (slotWidthPx <= 0f || isDragging) return@LaunchedEffect
        val targetCenter = (activeIndex + 0.5f) * slotWidthPx
        if (!hasInitializedCenter) {
            lensCenterAnim.snapTo(targetCenter)
            hasInitializedCenter = true
        } else if (reducedMotion) {
            lensCenterAnim.animateTo(targetCenter, tween(140))
        } else {
            val distanceSlots = abs(targetCenter - lensCenterAnim.value) / slotWidthPx
            if (distanceSlots > 0.25f) {
                launch {
                    val pulse = (distanceSlots * slotWidthPx * 0.08f).coerceAtMost(slotWidthPx * 0.14f)
                    stretchAnim.animateTo(pulse, tween(80))
                    stretchAnim.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = 380f))
                }
            }
            lensCenterAnim.animateTo(
                targetValue = targetCenter,
                animationSpec = spring(dampingRatio = 0.74f, stiffness = 360f)
            )
        }
    }

    LiquidGlassPill(
        modifier = modifier,
        shape = CircleShape,
        ambientTint = animatedLensTint,
        scrollPhase = scrollPhase,
        reflection = reflection,
        velocitySway = velocitySway,
        reflectionIntensity = reflectionIntensity
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 5.dp)
                .onSizeChanged { size ->
                    val newWidth = size.width.toFloat()
                    if (newWidth > 0f && abs(newWidth - trackWidthPx) > 0.5f) {
                        trackWidthPx = newWidth
                    }
                }
                .pointerInput(destinations.size) {
                    var fingerX = 0f
                    var lastCommittedIndex = -1
                    var relaxJob: Job? = null

                    fun dampedCenter(rawX: Float, trackW: Float, slotW: Float): Float {
                        val minC = slotW * 0.5f
                        val maxC = trackW - slotW * 0.5f
                        return when {
                            rawX < minC -> minC - (minC - rawX) * 0.20f
                            rawX > maxC -> maxC + (rawX - maxC) * 0.20f
                            else -> rawX
                        }
                    }

                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            val trackW = latestTrackWidthPx
                            val count = latestDestinations.size
                            if (trackW <= 0f || count == 0) return@detectHorizontalDragGestures
                            val slotW = trackW / count

                            isDragging = true
                            fingerX = startOffset.x
                            lastCommittedIndex = latestActiveIndex
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                            val damped = dampedCenter(fingerX, trackW, slotW)
                            scope.launch {
                                lensCenterAnim.animateTo(
                                    damped,
                                    spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessHigh)
                                )
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val trackW = latestTrackWidthPx
                            val count = latestDestinations.size
                            if (trackW <= 0f || count == 0) return@detectHorizontalDragGestures
                            val slotW = trackW / count

                            fingerX += dragAmount
                            val damped = dampedCenter(fingerX, trackW, slotW)
                            val maxStretch = if (latestReducedMotion) 0f else slotW * 0.18f
                            val targetStretch = (abs(dragAmount) * 1.40f).coerceIn(0f, maxStretch)
                            val targetLean = if (latestReducedMotion) 0f else (dragAmount * 0.04f).coerceIn(-1f, 1f)

                            scope.launch {
                                lensCenterAnim.snapTo(damped)
                                if (!latestReducedMotion) {
                                    val blendedStretch = maxOf(stretchAnim.value * 0.72f, targetStretch)
                                    stretchAnim.snapTo(blendedStretch.coerceAtMost(maxStretch))
                                    velocityLeanAnim.snapTo(targetLean)
                                }
                            }

                            relaxJob?.cancel()
                            relaxJob = scope.launch {
                                delay(65)
                                launch { stretchAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 360f)) }
                                launch { velocityLeanAnim.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = 360f)) }
                            }

                            val hoveredIndex = (fingerX / slotW).toInt().coerceIn(0, count - 1)
                            val hoveredDest = latestDestinations[hoveredIndex]
                            // Skip auto-opening full-screen AI Mascot mid-drag; tap AI cleanly to open it.
                            if (!hoveredDest.isAction && hoveredIndex != lastCommittedIndex) {
                                lastCommittedIndex = hoveredIndex
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                latestOnSelectTab(hoveredDest.route)
                            }
                        },
                        onDragEnd = {
                            relaxJob?.cancel()
                            isDragging = false
                            scope.launch {
                                launch { stretchAnim.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = 380f)) }
                                launch { velocityLeanAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 360f)) }
                            }
                        },
                        onDragCancel = {
                            relaxJob?.cancel()
                            isDragging = false
                            scope.launch {
                                stretchAnim.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                velocityLeanAnim.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                            }
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            // Flat Internal Sliding Glass Highlight Pill
            if (slotWidthPx > 0f) {
                val lensWidthPx = (slotWidthPx + stretchAnim.value).coerceAtMost(trackWidthPx)
                val lensLeftPx = (lensCenterAnim.value - lensWidthPx * 0.5f)
                    .coerceIn(0f, (trackWidthPx - lensWidthPx).coerceAtLeast(0f))
                val lensWidthDp = with(density) { lensWidthPx.toDp() }

                Surface(
                    modifier = Modifier
                        .offset { IntOffset(lensLeftPx.roundToInt(), 0) }
                        .width(lensWidthDp)
                        .fillMaxHeight()
                        .testTag("floating_liquid_glass_lens"),
                    shape = CircleShape,
                    color = if (isDark) {
                        Color.White.copy(alpha = if (isDragging) 0.17f else 0.13f)
                    } else {
                        Color.White.copy(alpha = if (isDragging) 0.88f else 0.76f)
                    },
                    border = BorderStroke(
                        width = 0.9.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.34f else 0.96f),
                                animatedLensTint.copy(alpha = if (isDark) 0.24f else 0.18f),
                                Color.White.copy(alpha = if (isDark) 0.12f else 0.62f)
                            )
                        )
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                val highlightShiftX = size.width * (0.5f + 0.24f * velocityLeanAnim.value)
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            animatedLensTint.copy(alpha = if (isDark) 0.22f else 0.12f),
                                            Color.Transparent
                                        ),
                                        center = Offset(highlightShiftX, size.height * 0.35f),
                                        radius = size.maxDimension * 0.68f
                                    )
                                )
                            }
                    )
                }
            }

            // 5 Evenly Aligned Foreground Slots (all icons & labels sit level inside the flat pill)
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEachIndexed { idx, dest ->
                    val slotCenter = (idx + 0.5f) * slotWidthPx
                    val lensProximity = if (slotWidthPx > 0f && hasInitializedCenter && !dest.isAction) {
                        val distSlots = abs(lensCenterAnim.value - slotCenter) / slotWidthPx
                        (1f - distSlots).coerceIn(0f, 1f)
                    } else if (idx == activeIndex && !dest.isAction) {
                        1f
                    } else {
                        0f
                    }

                    if (dest.isAction) {
                        InlineAiTabButton(
                            destination = dest,
                            tapScale = aiTapScale.value,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (!reducedMotion) {
                                    scope.launch {
                                        aiTapScale.animateTo(0.90f, tween(65))
                                        aiTapScale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 400f))
                                    }
                                }
                                onOpenAiStudio()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        FlatTabItemButton(
                            destination = dest,
                            selected = idx == activeIndex,
                            lensProximity = lensProximity,
                            badgeCount = if (dest.route == "watchlist") watchlistCount else 0,
                            onClick = {
                                if (idx != activeIndex) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onSelectTab(dest.route)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlatTabItemButton(
    destination: FloatingTabDestination,
    selected: Boolean,
    lensProximity: Float,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTint = MaterialTheme.colorScheme.primary
    val inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant
    val prox = lensProximity.coerceIn(0f, 1f)
    val contentTint = lerp(inactiveTint, activeTint, prox)

    Box(
        modifier = modifier
            .height(54.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { contentDescription = destination.label }
            .testTag("nav_${destination.route}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(28.dp),
                contentAlignment = Alignment.Center
            ) {
                if (badgeCount > 0) {
                    BadgedBox(badge = { Badge { Text(badgeCount.toString()) } }) {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = null,
                            tint = contentTint,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = null,
                        tint = contentTint,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Spacer(Modifier.height(1.dp))
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected || prox > 0.5f) FontWeight.Bold else FontWeight.Medium
                ),
                color = contentTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InlineAiTabButton(
    destination: FloatingTabDestination,
    tapScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalCineNexusVisualStyle.current
    val gradient = Brush.linearGradient(
        listOf(Color(0xFFE11D48), Color(0xFF8B5CF6), Color(0xFF38BDF8))
    )
    Box(
        modifier = modifier
            .height(54.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = "Open CineNexus AI Studio" }
            .testTag("floating_ai_center_button"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.graphicsLayer {
                scaleX = tapScale
                scaleY = tapScale
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        ambientColor = Color(0xFF8B5CF6).copy(alpha = 0.36f),
                        spotColor = Color(0xFFE11D48).copy(alpha = 0.30f)
                    )
                    .clip(CircleShape)
                    .background(gradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = destination.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.height(1.dp))
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (style.isDark) Color(0xFFC4B5FD) else Color(0xFF6D28D9),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CompactAiOrbButton(
    size: Dp,
    scrollPhase: Float,
    reflection: PosterReflectionSnapshot,
    velocitySway: Float,
    reflectionIntensity: Float,
    onClick: () -> Unit
) {
    LiquidGlassPill(
        modifier = Modifier
            .size(size)
            .testTag("floating_ai_compact_button"),
        shape = CircleShape,
        ambientTint = Color(0xFF8B5CF6),
        scrollPhase = scrollPhase + 0.7f,
        reflection = reflection,
        velocitySway = velocitySway,
        reflectionIntensity = reflectionIntensity,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFE11D48), Color(0xFF8B5CF6), Color(0xFF38BDF8))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Open CineNexus AI Studio",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DetachedSearchCircleButton(
    size: Dp,
    ambientTint: Color,
    scrollPhase: Float,
    reflection: PosterReflectionSnapshot,
    velocitySway: Float,
    reflectionIntensity: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassPill(
        modifier = modifier
            .size(size)
            .testTag("floating_detached_search_button"),
        shape = CircleShape,
        ambientTint = ambientTint,
        scrollPhase = scrollPhase + 1.4f,
        reflection = reflection,
        velocitySway = velocitySway,
        reflectionIntensity = reflectionIntensity,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Open Search",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun MorphedLiquidSearchBar(
    query: String,
    quickMatches: List<Movie>,
    ambientTint: Color,
    scrollPhase: Float,
    reflection: PosterReflectionSnapshot,
    velocitySway: Float,
    reflectionIntensity: Float,
    onQueryChange: (String) -> Unit,
    onSubmitAiSmart: () -> Unit,
    onOpenMovie: (Movie) -> Unit,
    onClose: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
        keyboardController?.show()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("floating_morphed_search_bar"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (query.trim().length >= 2 && quickMatches.isNotEmpty()) {
            LiquidGlassPill(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                ambientTint = ambientTint,
                scrollPhase = scrollPhase,
                reflection = reflection,
                velocitySway = velocitySway,
                reflectionIntensity = reflectionIntensity
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Instant Matches",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    quickMatches.take(3).forEach { movie ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenMovie(movie) }
                                .padding(vertical = 6.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = movie.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${movie.year} • ${movie.language} • ${movie.genres.take(2).joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            RatingPill(movie.effectiveRating())
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassPill(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = CircleShape,
                ambientTint = ambientTint,
                scrollPhase = scrollPhase,
                reflection = reflection,
                velocitySway = velocitySway,
                reflectionIntensity = reflectionIntensity
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search films, cast, or ask AI…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (query.trim().length >= 3) onSubmitAiSmart()
                                    keyboardController?.hide()
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .testTag("floating_search_textfield")
                        )
                    }

                    if (query.trim().length >= 3) {
                        Surface(
                            onClick = {
                                onSubmitAiSmart()
                                keyboardController?.hide()
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("floating_search_ai_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = "AI Smart Filter",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            LiquidGlassPill(
                modifier = Modifier
                    .size(56.dp)
                    .testTag("floating_search_close_button"),
                shape = CircleShape,
                ambientTint = ambientTint,
                scrollPhase = scrollPhase,
                reflection = reflection,
                velocitySway = velocitySway,
                reflectionIntensity = reflectionIntensity,
                onClick = {
                    keyboardController?.hide()
                    onClose()
                }
            ) {
                Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close search",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
