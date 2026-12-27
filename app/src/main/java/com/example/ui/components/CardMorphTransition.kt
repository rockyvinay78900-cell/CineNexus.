package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import coil.compose.AsyncImage
import com.example.data.model.Movie
import com.example.data.model.Person
import com.example.data.model.PosterTheme
import com.example.ui.theme.LocalCineNexusVisualStyle
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class CardMorphKind {
    MOVIE,
    PERSON
}

/**
 * Snapshot of the tapped origin card used to animate a seamless FLIP / shared-bounds
 * morph into the full detail screen and reverse-morph back on Back or pull-down.
 */
data class CardMorphPayload(
    val kind: CardMorphKind,
    val id: String,
    val title: String,
    val subtitle: String = "",
    val artworkUrl: String = "",
    val bgStart: Color = Color(0xFF1E293B),
    val bgEnd: Color = Color(0xFF0F172A),
    val accentColor: Color = Color(0xFFE11D48),
    val sourceRect: Rect? = null,
    val sourceCornerRadiusDp: Float = 18f
)

enum class CardMorphPhase {
    IDLE,
    EXPANDING,
    OPEN,
    DISMISSING
}

/**
 * Coordinates the Trackables-inspired card-morph-to-screen transition across all
 * Movie, Featured, Live, Watchlist, and Cast cards. Supports chained cross-links
 * (e.g., Movie -> Person -> Movie) via a lightweight internal history stack.
 */
@Stable
class CardMorphController {
    var activePayload by mutableStateOf<CardMorphPayload?>(null)
        private set

    var phase by mutableStateOf(CardMorphPhase.IDLE)
        private set

    /** 0f = resting inside source card, 1f = expanded full screen. */
    var expansionProgress by mutableFloatStateOf(0f)
        internal set

    /** Live downward pull distance in pixels while dragging the detail handle. */
    var dragOffsetY by mutableFloatStateOf(0f)
        internal set

    /** Live history stack so chained Movie -> Person -> Movie opens reverse cleanly. */
    private val backStack = mutableListOf<CardMorphPayload>()

    /** Live bounds registry for cards currently laid out on screen. */
    private val liveBounds = mutableMapOf<String, Rect>()

    fun registerBounds(key: String, rect: Rect) {
        if (rect.width > 4f && rect.height > 4f) {
            liveBounds[key] = rect
        }
    }

    fun getBounds(key: String): Rect? = liveBounds[key]

    fun boundsKey(kind: CardMorphKind, id: String): String = "${kind.name}_$id"

    val isVisible: Boolean get() = activePayload != null && phase != CardMorphPhase.IDLE

    /**
     * Normalized 0f..1f effective visual openness accounting for pull-down drag progress.
     */
    val effectiveOpenness: Float
        get() {
            if (!isVisible) return 0f
            val dragPenalty = (dragOffsetY / 560f).coerceIn(0f, 0.55f)
            return (expansionProgress * (1f - dragPenalty)).coerceIn(0f, 1f)
        }

    fun open(payload: CardMorphPayload) {
        val current = activePayload
        if (current != null && phase != CardMorphPhase.IDLE && phase != CardMorphPhase.DISMISSING) {
            if (current.kind == payload.kind && current.id == payload.id) return
            backStack.add(current)
        }
        val resolvedRect = payload.sourceRect ?: liveBounds[boundsKey(payload.kind, payload.id)]
        activePayload = payload.copy(sourceRect = resolvedRect)
        dragOffsetY = 0f
        phase = CardMorphPhase.EXPANDING
    }

    fun dismissCurrent() {
        if (activePayload == null || phase == CardMorphPhase.IDLE) return
        if (backStack.isNotEmpty()) {
            val previous = backStack.removeAt(backStack.lastIndex)
            val refreshedRect = liveBounds[boundsKey(previous.kind, previous.id)] ?: previous.sourceRect
            activePayload = previous.copy(sourceRect = refreshedRect)
            dragOffsetY = 0f
            phase = CardMorphPhase.EXPANDING
            return
        }
        // Refresh origin rect in case the underlying list settled slightly
        activePayload?.let { current ->
            val fresh = liveBounds[boundsKey(current.kind, current.id)] ?: current.sourceRect
            activePayload = current.copy(sourceRect = fresh)
        }
        phase = CardMorphPhase.DISMISSING
    }

    internal fun markOpen() {
        if (phase == CardMorphPhase.EXPANDING) {
            phase = CardMorphPhase.OPEN
        }
    }

    internal fun finishDismiss() {
        backStack.clear()
        activePayload = null
        dragOffsetY = 0f
        expansionProgress = 0f
        phase = CardMorphPhase.IDLE
    }
}

val LocalCardMorphController = staticCompositionLocalOf { CardMorphController() }

fun Movie.toMorphPayload(sourceRect: Rect?, cornerRadiusDp: Float = 18f): CardMorphPayload {
    return CardMorphPayload(
        kind = CardMorphKind.MOVIE,
        id = id,
        title = title,
        subtitle = "$year • $language",
        artworkUrl = posterUrl,
        bgStart = Color(posterTheme.bg1Hex.toInt()),
        bgEnd = Color(posterTheme.bg2Hex.toInt()),
        accentColor = Color(posterTheme.accentHex.toInt()),
        sourceRect = sourceRect,
        sourceCornerRadiusDp = cornerRadiusDp
    )
}

fun personMorphPayload(
    id: String,
    name: String,
    role: String,
    profileUrl: String,
    sourceRect: Rect?,
    cornerRadiusDp: Float = 18f
): CardMorphPayload {
    return CardMorphPayload(
        kind = CardMorphKind.PERSON,
        id = id,
        title = name,
        subtitle = role,
        artworkUrl = profileUrl,
        bgStart = Color(0xFF312E81),
        bgEnd = Color(0xFF0F172A),
        accentColor = Color(0xFF6366F1),
        sourceRect = sourceRect,
        sourceCornerRadiusDp = cornerRadiusDp
    )
}

fun watchlistMorphPayload(
    movieId: String,
    title: String,
    year: Int,
    language: String,
    posterUrl: String,
    theme: PosterTheme,
    sourceRect: Rect?,
    cornerRadiusDp: Float = 18f
): CardMorphPayload {
    return CardMorphPayload(
        kind = CardMorphKind.MOVIE,
        id = movieId,
        title = title,
        subtitle = "$year • $language",
        artworkUrl = posterUrl,
        bgStart = Color(theme.bg1Hex.toInt()),
        bgEnd = Color(theme.bg2Hex.toInt()),
        accentColor = Color(theme.accentHex.toInt()),
        sourceRect = sourceRect,
        sourceCornerRadiusDp = cornerRadiusDp
    )
}

/**
 * Modifier that records an origin card's live window bounds in [CardMorphController]
 * and adds a subtle spring press-down scale pulse for tactile confirmation.
 */
@Composable
fun Modifier.morphOriginCard(
    controller: CardMorphController,
    kind: CardMorphKind,
    id: String,
    interactionSource: MutableInteractionSource? = null
): Modifier {
    val style = LocalCineNexusVisualStyle.current
    val pressed = if (interactionSource != null) {
        val state by interactionSource.collectIsPressedAsState()
        state
    } else false

    val pressScale by animateFloatAsState(
        targetValue = if (pressed && !style.reducedMotion) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessHigh),
        label = "morph_card_press_scale"
    )

    return this
        .onGloballyPositioned { coords ->
            if (coords.isAttached) {
                controller.registerBounds(controller.boundsKey(kind, id), coords.boundsInRoot())
            }
        }
        .graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        }
}

/**
 * Dedicated overlay host that expands any tapped card smoothly from its exact source
 * rectangle into the full detail screen (with corner-radius interpolation, poster/avatar
 * continuity, top pull handle, and interactive pull-down reverse-morph dismissal).
 */
@Composable
fun CardMorphOverlayHost(
    controller: CardMorphController,
    onLoadMovie: (String) -> Unit,
    onLoadPerson: (CardMorphPayload) -> Unit,
    movieDetailContent: @Composable (onBack: () -> Unit) -> Unit,
    personDetailContent: @Composable (onBack: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val payload = controller.activePayload ?: return
    val style = LocalCineNexusVisualStyle.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val animProgress = remember { Animatable(0f) }
    val animDragY = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }

    // Synchronize progress & drag with controller so the background feed can recess smoothly
    LaunchedEffect(animProgress.value, animDragY.value) {
        controller.expansionProgress = animProgress.value
        controller.dragOffsetY = animDragY.value
    }

    // Drive snappy spring expansion or reverse-morph dismissal whenever phase or target changes
    LaunchedEffect(payload.kind, payload.id, controller.phase) {
        when (controller.phase) {
            CardMorphPhase.EXPANDING -> {
                if (payload.kind == CardMorphKind.MOVIE) onLoadMovie(payload.id)
                else onLoadPerson(payload)

                animDragY.snapTo(0f)
                if (style.reducedMotion) {
                    animProgress.snapTo(0f)
                    animProgress.animateTo(1f, tween(150))
                } else {
                    if (animProgress.value > 0.92f) animProgress.snapTo(0.32f)
                    animProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f)
                    )
                }
                controller.markOpen()
            }
            CardMorphPhase.DISMISSING -> {
                if (style.reducedMotion) {
                    animProgress.animateTo(0f, tween(140))
                } else {
                    animProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f)
                    )
                }
                animDragY.snapTo(0f)
                controller.finishDismiss()
            }
            else -> Unit
        }
    }

    BackHandler(enabled = controller.isVisible) {
        controller.dismissCurrent()
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val fullW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val fullH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val p = animProgress.value.coerceIn(0f, 1f)
        val dragY = animDragY.value.coerceAtLeast(0f)
        val dragFraction = (dragY / (fullH * 0.48f)).coerceIn(0f, 1f)

        val fallbackRect = remember(fullW, fullH) {
            val w = fullW * 0.56f
            val h = fullH * 0.34f
            Rect(
                left = (fullW - w) * 0.5f,
                top = (fullH - h) * 0.5f,
                right = (fullW + w) * 0.5f,
                bottom = (fullH + h) * 0.5f
            )
        }
        val origin = payload.sourceRect ?: fallbackRect

        // Dimmed backdrop scrim fading in smoothly and brightening on pull-down
        val scrimAlpha = ((if (style.isDark) 0.62f else 0.44f) * p * (1f - dragFraction * 0.7f)).coerceIn(0f, 0.7f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { controller.dismissCurrent() }
        )

        // Compute interpolated frame bounds (sourceRect -> full screen) with pull-down scaling
        val leftPx = if (style.reducedMotion) 0f else lerp(origin.left, 0f, p)
        val topPx = if (style.reducedMotion) 0f else lerp(origin.top, 0f, p)
        val widthPx = if (style.reducedMotion) fullW else lerp(origin.width.coerceAtLeast(80f), fullW, p)
        val heightPx = if (style.reducedMotion) fullH else lerp(origin.height.coerceAtLeast(80f), fullH, p)
        val dragScale = if (style.reducedMotion) 1f else (1f - dragFraction * 0.16f).coerceIn(0.84f, 1f)
        val cornerDp: Dp = if (style.reducedMotion) {
            0.dp
        } else {
            val morphCorner = lerp(payload.sourceCornerRadiusDp.dp, 0.dp, p)
            val pullCorner = (dragFraction * 28f).dp
            if (pullCorner > morphCorner) pullCorner else morphCorner
        }

        val widthDp = with(density) { widthPx.toDp() }
        val heightDp = with(density) { heightPx.toDp() }
        val detailAlpha = if (style.reducedMotion) p else ((p - 0.18f) / 0.65f).coerceIn(0f, 1f)
        val previewAlpha = if (style.reducedMotion) 0f else (1f - (p - 0.15f) / 0.48f).coerceIn(0f, 1f)

        Surface(
            modifier = Modifier
                .offset { IntOffset(leftPx.roundToInt(), topPx.roundToInt()) }
                .width(widthDp)
                .height(heightDp)
                .graphicsLayer {
                    scaleX = dragScale
                    scaleY = dragScale
                    translationY = if (style.reducedMotion) 0f else dragY * 0.92f
                    alpha = if (style.reducedMotion) p else (0.12f + 0.88f * (p * 2.2f).coerceIn(0f, 1f))
                }
                .shadow(
                    elevation = (18f * p * (1f - dragFraction * 0.35f)).dp,
                    shape = RoundedCornerShape(cornerDp),
                    ambientColor = payload.accentColor.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.45f)
                )
                .clip(RoundedCornerShape(cornerDp))
                .testTag("card_morph_overlay_container"),
            shape = RoundedCornerShape(cornerDp),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Real Destination Screen (MovieDetailScreen or PersonDetailScreen)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = detailAlpha
                            translationY = if (style.reducedMotion) 0f else (1f - detailAlpha) * 18.dp.toPx()
                        }
                ) {
                    when (payload.kind) {
                        CardMorphKind.MOVIE -> movieDetailContent { controller.dismissCurrent() }
                        CardMorphKind.PERSON -> personDetailContent { controller.dismissCurrent() }
                    }
                }

                // Shared Artwork / Card Visual Anchor while container morphs outward or shrinks back
                if (previewAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = previewAlpha }
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(payload.bgStart, payload.bgEnd)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (payload.artworkUrl.isNotBlank()) {
                            AsyncImage(
                                model = payload.artworkUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            payload.accentColor.copy(alpha = 0.26f),
                                            Color.Black.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = payload.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (payload.subtitle.isNotBlank()) {
                                Text(
                                    text = payload.subtitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Top Interactive Pull-Down Grabber Handle (reverse-morphs back into origin card)
                if (!style.reducedMotion) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .fillMaxWidth(0.56f)
                            .height(34.dp)
                            .pointerInput(payload.id, payload.kind) {
                                val thresholdPx = 110.dp.toPx()
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        isDragging = true
                                    },
                                    onVerticalDrag = { change, dragAmount ->
                                        val next = (animDragY.value + dragAmount).coerceAtLeast(0f)
                                        if (next > 0f) change.consume()
                                        scope.launch {
                                            animDragY.snapTo(next)
                                        }
                                    },
                                    onDragEnd = {
                                        isDragging = false
                                        val pulled = animDragY.value
                                        if (pulled >= thresholdPx) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            controller.dismissCurrent()
                                        } else {
                                            scope.launch {
                                                animDragY.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = 0.72f,
                                                        stiffness = Spring.StiffnessMedium
                                                    )
                                                )
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        isDragging = false
                                        scope.launch {
                                            animDragY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                        }
                                    }
                                )
                            }
                            .testTag("card_morph_pull_handle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = if (isDragging) 46.dp else 38.dp, height = 4.5.dp)
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.onSurface.copy(
                                        alpha = if (isDragging) 0.56f else 0.28f
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}
