package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCineNexusVisualStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Interactive 3D glowing "Dot" mascot onboarding experience inspired by fluid
 * light-bloom AI companion entrances:
 * 1. Soft blue-violet light blooms upward from the bottom edge to flood the canvas.
 * 2. A small white sphere springs upward and morphs into a puffy 3D cloud-dot mascot
 *    with subsurface shading, blinking expressive eyes, and a floating shadow.
 * 3. Touching/dragging stretches, tilts, giggles, and redirects its gaze toward your finger.
 * 4. Speech bubbles cycle cinema prompts while staggered typography & CTA glide into place.
 */
@Composable
fun AiDotMascotOnboardingOverlay(
    isVoiceLaunch: Boolean = false,
    onContinue: (targetTab: Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalCineNexusVisualStyle.current
    val reducedMotion = style.reducedMotion
    val isDark = style.isDark
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    BackHandler { onDismiss() }

    // Choreography animatables
    val bloomProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val riseProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val morphProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val titleProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val ctaProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    // Interactive physics animatables (drag stretch, giggle, gaze)
    val dragX = remember { Animatable(0f) }
    val dragY = remember { Animatable(0f) }
    val giggleScaleX = remember { Animatable(1f) }
    val giggleScaleY = remember { Animatable(1f) }
    val wiggleDeg = remember { Animatable(0f) }

    var isBlinking by remember { mutableStateOf(false) }
    var isHappyGiggle by remember { mutableStateOf(false) }
    var promptIndex by remember { mutableIntStateOf(0) }

    val prompts = remember(isVoiceLaunch) {
        if (isVoiceLaunch) {
            listOf(
                "Tap me anytime — ready to listen",
                "Ask for tonight's mood pick by voice",
                "Compare directors or watch orders hands-free"
            )
        } else {
            listOf(
                "Ask me anything about cinema",
                "Curating mood picks tailored to you",
                "Draft reviews & remix story twists"
            )
        }
    }

    // Main staggered entrance timeline
    LaunchedEffect(Unit) {
        if (reducedMotion) return@LaunchedEffect
        launch {
            bloomProgress.animateTo(1f, tween(durationMillis = 680, easing = FastOutSlowInEasing))
        }
        launch {
            delay(90)
            riseProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            delay(360)
            morphProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            delay(540)
            titleProgress.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
        }
        launch {
            delay(680)
            ctaProgress.animateTo(1f, tween(durationMillis = 440, easing = FastOutSlowInEasing))
        }
    }

    // Natural idle blinking loop
    LaunchedEffect(Unit) {
        while (true) {
            delay(2800 + (promptIndex * 350L))
            isBlinking = true
            delay(130)
            isBlinking = false
        }
    }

    // Speech bubble cycling loop
    LaunchedEffect(prompts) {
        while (true) {
            delay(2600)
            promptIndex = (promptIndex + 1) % prompts.size
        }
    }

    // Continuous idle float & subtle breathing
    val infinite = rememberInfiniteTransition(label = "dot_mascot_idle")
    val floatPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "float_phase"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val lookDriftX by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "look_drift"
    )

    val idleBobDp = if (reducedMotion) 0f else sin(floatPhase) * 9f
    val breatheScale = if (reducedMotion) 1f else 1f + sin(floatPhase * 1.2f) * 0.025f

    fun triggerGiggle() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            isHappyGiggle = true
            launch {
                giggleScaleX.animateTo(1.16f, tween(90))
                giggleScaleX.animateTo(0.92f, tween(100))
                giggleScaleX.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
            }
            launch {
                giggleScaleY.animateTo(0.86f, tween(90))
                giggleScaleY.animateTo(1.12f, tween(100))
                giggleScaleY.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
            }
            launch {
                wiggleDeg.animateTo(-7f, tween(70))
                wiggleDeg.animateTo(7f, tween(90))
                wiggleDeg.animateTo(-4f, tween(80))
                wiggleDeg.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
            }
            delay(560)
            isHappyGiggle = false
        }
    }

    val skyTop = if (isDark) Color(0xFF0A1633) else Color(0xFFF3F8FF)
    val skyMid = if (isDark) Color(0xFF132D63) else Color(0xFFD9EBFF)
    val skyBottom = if (isDark) Color(0xFF1D4ED8) else Color(0xFFAAD4FF)
    val primaryText = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val secondaryText = if (isDark) Color(0xFFBFDBFE) else Color(0xFF334155)

    val bloomAlpha by animateFloatAsState(
        targetValue = bloomProgress.value,
        animationSpec = tween(120),
        label = "bloom_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("ai_dot_mascot_onboarding")
    ) {
        // 1. Rising light-bloom atmospheric background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bp = bloomAlpha.coerceIn(0f, 1f)
            // Soft base wash
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        skyTop.copy(alpha = bp),
                        skyMid.copy(alpha = bp),
                        skyBottom.copy(alpha = bp * 0.96f)
                    )
                )
            )
            // Luminous upward radial bloom rising from bottom tab bar origin
            val bloomRadius = size.maxDimension * (0.18f + 1.05f * bp) * glowPulse
            val bloomCenterY = size.height * (1.05f - 0.52f * bp)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDark) Color(0xFF60A5FA) else Color.White).copy(alpha = 0.72f * bp),
                        (if (isDark) Color(0xFF3B82F6) else Color(0xFF93C5FD)).copy(alpha = 0.48f * bp),
                        (if (isDark) Color(0xFF8B5CF6) else Color(0xFFC4B5FD)).copy(alpha = 0.22f * bp),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, bloomCenterY),
                    radius = bloomRadius
                ),
                radius = bloomRadius,
                center = Offset(size.width * 0.5f, bloomCenterY)
            )
            // Secondary subtle halo orbiting upper sky
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.24f * bp),
                        Color.Transparent
                    ),
                    center = Offset(
                        size.width * (0.5f + 0.16f * sin(floatPhase * 0.7f)),
                        size.height * (0.28f + 0.04f * cos(floatPhase * 0.7f))
                    ),
                    radius = size.minDimension * 0.55f
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(
                    size.width * (0.5f + 0.16f * sin(floatPhase * 0.7f)),
                    size.height * (0.28f + 0.04f * cos(floatPhase * 0.7f))
                )
            )
        }

        // Top Bar: Skip & Close
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .alpha(titleProgress.value),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("ai_dot_close_button")
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = primaryText)
            }
            TextButton(
                onClick = { onContinue(if (isVoiceLaunch) 2 else 0) },
                modifier = Modifier.testTag("ai_dot_skip_button")
            ) {
                Text(
                    "Skip",
                    color = primaryText.copy(alpha = 0.85f),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Center Stage: Speech Bubble + Interactive 3D Puffy Dot Mascot + Staggered Copy + CTA
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(52.dp))

            // Mascot Hero Cluster
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Floating cycling speech bubble pill
                AnimatedVisibility(
                    visible = morphProgress.value > 0.45f,
                    enter = fadeIn(tween(320)) + slideInVertically { it / 2 },
                    exit = fadeOut(tween(180))
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isDark) Color(0xFF1E293B).copy(alpha = 0.82f) else Color.White.copy(alpha = 0.88f),
                        border = BorderStroke(
                            1.dp,
                            if (isDark) Color.White.copy(alpha = 0.18f) else Color.White
                        ),
                        modifier = Modifier
                            .offset { IntOffset(0, (idleBobDp * 0.45f).dp.roundToPx()) }
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(999.dp),
                                ambientColor = Color(0xFF3B82F6).copy(alpha = 0.22f)
                            )
                    ) {
                        AnimatedContent(
                            targetState = prompts[promptIndex],
                            transitionSpec = {
                                (fadeIn(tween(260)) + slideInVertically { it / 3 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutVertically { -it / 3 })
                            },
                            label = "dot_speech_bubble"
                        ) { line ->
                            Text(
                                text = line,
                                color = primaryText,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                // Interactive 3D Dot Cloud Mascot
                val dragMag = sqrt(dragX.value * dragX.value + dragY.value * dragY.value)
                val dragStretch = (dragMag / 220f).coerceIn(0f, 0.20f)
                val gazeX = if (dragMag > 2f) {
                    (dragX.value / 70f).coerceIn(-1f, 1f)
                } else {
                    lookDriftX
                }
                val gazeY = if (dragMag > 2f) {
                    (dragY.value / 70f).coerceIn(-1f, 1f)
                } else {
                    (sin(floatPhase) * 0.18f)
                }
                val entranceScale = 0.28f + 0.72f * morphProgress.value
                val riseOffsetY = (1f - riseProgress.value) * 260f

                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .offset {
                            IntOffset(
                                x = dragX.value.roundToInt(),
                                y = (riseOffsetY + idleBobDp.dp.toPx() + dragY.value).roundToInt()
                            )
                        }
                        .graphicsLayer {
                            scaleX = entranceScale * breatheScale * giggleScaleX.value * (1f + dragStretch * 0.45f)
                            scaleY = entranceScale * breatheScale * giggleScaleY.value * (1f - dragStretch * 0.30f)
                            rotationZ = wiggleDeg.value + (dragX.value * 0.055f).coerceIn(-12f, 12f)
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { triggerGiggle() }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    triggerGiggle()
                                    scope.launch {
                                        launch {
                                            dragX.animateTo(0f, spring(dampingRatio = 0.46f, stiffness = Spring.StiffnessMediumLow))
                                        }
                                        launch {
                                            dragY.animateTo(0f, spring(dampingRatio = 0.46f, stiffness = Spring.StiffnessMediumLow))
                                        }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        launch { dragX.animateTo(0f, spring(dampingRatio = 0.55f)) }
                                        launch { dragY.animateTo(0f, spring(dampingRatio = 0.55f)) }
                                    }
                                },
                                onDrag = { change, amount ->
                                    change.consume()
                                    scope.launch {
                                        dragX.snapTo((dragX.value + amount.x * 0.55f).coerceIn(-110f, 110f))
                                        dragY.snapTo((dragY.value + amount.y * 0.55f).coerceIn(-90f, 90f))
                                    }
                                }
                            )
                        }
                        .testTag("ai_dot_mascot_orb"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawPuffyDotMascot(
                            morph = morphProgress.value.coerceIn(0f, 1f),
                            gazeX = gazeX,
                            gazeY = gazeY,
                            isBlinking = isBlinking,
                            isHappy = isHappyGiggle,
                            isDark = isDark
                        )
                    }
                }

                // Soft grounded floating contact shadow that shrinks as the mascot rises
                Canvas(
                    modifier = Modifier
                        .size(width = 128.dp, height = 22.dp)
                        .alpha((morphProgress.value * 0.85f).coerceIn(0f, 1f))
                ) {
                    val shadowScale = (1f - (idleBobDp / 70f)).coerceIn(0.75f, 1.15f)
                    val w = size.width * shadowScale
                    val h = size.height * shadowScale
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (isDark) Color.Black else Color(0xFF3B82F6)).copy(alpha = if (isDark) 0.45f else 0.24f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = w * 0.55f
                        ),
                        topLeft = Offset((size.width - w) / 2f, (size.height - h) / 2f),
                        size = Size(w, h)
                    )
                }
            }

            // Staggered Title, Subtitle & Action Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .alpha(titleProgress.value)
                        .offset { IntOffset(0, ((1f - titleProgress.value) * 28f).dp.roundToPx()) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Meet CineNexus Dot",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = primaryText,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Your cinema companion for instant movie Q&A, mood-matched picks, story remixing, and hands-free voice discovery.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(ctaProgress.value)
                        .offset { IntOffset(0, ((1f - ctaProgress.value) * 32f).dp.roundToPx()) },
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = { onContinue(if (isVoiceLaunch) 2 else 0) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) Color.White else Color(0xFF0F172A),
                            contentColor = if (isDark) Color(0xFF0F172A) else Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("ai_dot_continue_button")
                    ) {
                        Text(
                            text = if (isVoiceLaunch) "Start Voice Chat" else "Continue to AI Studio",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = if (isVoiceLaunch) Icons.Default.Mic else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "Tip: Tap or drag the glowing Dot",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryText.copy(alpha = 0.78f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawPuffyDotMascot(
    morph: Float,
    gazeX: Float,
    gazeY: Float,
    isBlinking: Boolean,
    isHappy: Boolean,
    isDark: Boolean
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val baseRadius = size.minDimension * 0.34f

    // 1. Soft atmospheric aura radiating behind the 3D sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF93C5FD).copy(alpha = 0.58f),
                Color(0xFFC4B5FD).copy(alpha = 0.25f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = baseRadius * 1.55f
        ),
        radius = baseRadius * 1.55f,
        center = Offset(cx, cy)
    )

    // 2. Morph from sleek white ball (morph=0) into soft puffy 3D cloud-dot (morph=1)
    val lobeAmplitude = morph * (baseRadius * 0.095f)
    val path = Path()
    val steps = 72
    for (i in 0..steps) {
        val theta = (i.toDouble() / steps.toDouble()) * (2.0 * PI)
        val cloudWave = (sin(theta * 5.0) * 0.55 + cos(theta * 3.0) * 0.45) * lobeAmplitude
        val r = baseRadius + cloudWave.toFloat()
        val px = cx + (cos(theta) * r).toFloat()
        val py = cy + (sin(theta) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()

    // 3D subsurface pearl-white body shading
    drawPath(
        path = path,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                if (isDark) Color(0xFFE0ECFF) else Color(0xFFF1F7FF),
                if (isDark) Color(0xFF93C5FD) else Color(0xFFBFDBFE)
            ),
            center = Offset(cx - baseRadius * 0.28f, cy - baseRadius * 0.34f),
            radius = baseRadius * 1.48f
        )
    )

    // Subtle cool lower bounce light inside the plush sphere
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF60A5FA).copy(alpha = 0.20f)
            ),
            startY = cy,
            endY = cy + baseRadius * 1.05f
        )
    )

    // Delicate specular rim highlight
    drawPath(
        path = path,
        color = Color.White.copy(alpha = 0.85f),
        style = Stroke(width = 2.dp.toPx())
    )

    // Crisp glossy top-left lens glint
    drawOval(
        color = Color.White.copy(alpha = 0.88f),
        topLeft = Offset(cx - baseRadius * 0.46f, cy - baseRadius * 0.62f),
        size = Size(baseRadius * 0.40f, baseRadius * 0.20f)
    )

    // 3. Expressive blinking eyes (fade in smoothly as ball morphs into Dot)
    val eyeAlpha = ((morph - 0.28f) / 0.55f).coerceIn(0f, 1f)
    if (eyeAlpha > 0.02f) {
        val eyeOffsetX = baseRadius * 0.28f
        val eyeShiftX = gazeX * baseRadius * 0.14f
        val eyeShiftY = gazeY * baseRadius * 0.10f
        val eyeCenterY = cy - baseRadius * 0.04f + eyeShiftY
        val leftEyeX = cx - eyeOffsetX + eyeShiftX
        val rightEyeX = cx + eyeOffsetX + eyeShiftX
        val eyeColor = Color(0xFF0F172A).copy(alpha = eyeAlpha)

        // Subtle rosy cheek blush when happy/giggling
        if (isHappy) {
            val cheekColor = Color(0xFFF472B6).copy(alpha = 0.34f * eyeAlpha)
            drawOval(
                color = cheekColor,
                topLeft = Offset(leftEyeX - baseRadius * 0.20f, eyeCenterY + baseRadius * 0.14f),
                size = Size(baseRadius * 0.28f, baseRadius * 0.14f)
            )
            drawOval(
                color = cheekColor,
                topLeft = Offset(rightEyeX - baseRadius * 0.08f, eyeCenterY + baseRadius * 0.14f),
                size = Size(baseRadius * 0.28f, baseRadius * 0.14f)
            )
        }

        if (isHappy) {
            // Joyful ^ ^ curved smile eyes during giggle
            val arcW = baseRadius * 0.18f
            val arcH = baseRadius * 0.12f
            listOf(leftEyeX, rightEyeX).forEach { ex ->
                val arc = Path().apply {
                    moveTo(ex - arcW, eyeCenterY + arcH * 0.3f)
                    quadraticTo(ex, eyeCenterY - arcH, ex + arcW, eyeCenterY + arcH * 0.3f)
                }
                drawPath(arc, color = eyeColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
            }
        } else if (isBlinking) {
            // Smooth closed blink dash
            val dashW = baseRadius * 0.16f
            listOf(leftEyeX, rightEyeX).forEach { ex ->
                drawLine(
                    color = eyeColor,
                    start = Offset(ex - dashW, eyeCenterY),
                    end = Offset(ex + dashW, eyeCenterY),
                    strokeWidth = 3.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        } else {
            // Expressive glossy pill eyes with catchlight sparkle
            val pillW = baseRadius * 0.145f
            val pillH = baseRadius * 0.28f
            listOf(leftEyeX, rightEyeX).forEach { ex ->
                drawRoundRect(
                    color = eyeColor,
                    topLeft = Offset(ex - pillW / 2f, eyeCenterY - pillH / 2f),
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(pillW / 2f, pillW / 2f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f * eyeAlpha),
                    radius = pillW * 0.22f,
                    center = Offset(ex - pillW * 0.12f, eyeCenterY - pillH * 0.22f)
                )
            }
        }
    }
}
