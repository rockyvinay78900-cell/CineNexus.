package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.LocalCineNexusVisualStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Animated post-launch popup inviting signed-out users to connect their real Google Account
 * via Credential Manager + Firebase Auth. Features a spring-fanned 3-tile icon stack with
 * ambient depth, tactile drag/tap tilt, and live connected-state confirmation.
 */
@Composable
fun GoogleConnectStackPopup(
    isBusy: Boolean,
    isConnected: Boolean,
    connectedName: String? = null,
    onContinueWithGoogle: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalCineNexusVisualStyle.current
    val reducedMotion = style.reducedMotion
    val isDark = style.isDark
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    BackHandler(enabled = !isBusy) { onDismiss() }

    // Entrance choreography animatables
    val cardProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val centerTile = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val leftFan = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val rightFan = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val textProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val ctaProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    // Interactive tilt/fan boost on touch or drag
    val tiltX = remember { Animatable(0f) }
    val tiltY = remember { Animatable(0f) }
    val fanBoost = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (reducedMotion) return@LaunchedEffect
        launch {
            cardProgress.animateTo(1f, spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow))
        }
        launch {
            delay(80)
            centerTile.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium))
        }
        launch {
            delay(150)
            leftFan.animateTo(1f, spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow))
        }
        launch {
            delay(200)
            rightFan.animateTo(1f, spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow))
        }
        launch {
            delay(220)
            textProgress.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            delay(300)
            ctaProgress.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
    }

    // Playful fan-out pulse when user taps the icon stack
    fun bounceStack() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (reducedMotion) return
        scope.launch {
            fanBoost.animateTo(1f, tween(130, easing = FastOutSlowInEasing))
            fanBoost.animateTo(0f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium))
        }
    }

    // Gentle idle vertical float & aura pulse
    val infinite = rememberInfiniteTransition(label = "google_stack_idle")
    val floatPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stack_float_phase"
    )
    val idleBobDp = if (reducedMotion) 0f else sin(floatPhase) * 4f
    val statusBadgeColor by animateColorAsState(
        targetValue = if (isConnected) EmeraldLive else MaterialTheme.colorScheme.primary,
        animationSpec = tween(240),
        label = "google_badge_color"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isDark) 0.58f else 0.40f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (!isBusy) onDismiss() }
            )
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("google_connect_popup"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    val p = cardProgress.value
                    scaleX = 0.90f + 0.10f * p
                    scaleY = 0.90f + 0.10f * p
                    translationY = (1f - p) * 64.dp.toPx()
                    alpha = p.coerceIn(0f, 1f)
                }
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = if (isDark) Color.Black else Color(0xFF0F172A).copy(alpha = 0.25f),
                    spotColor = Color(0xFF4285F4).copy(alpha = 0.26f)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.94f else 0.96f),
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.24f else 0.96f),
                        Color(0xFF4285F4).copy(alpha = 0.22f),
                        Color.White.copy(alpha = if (isDark) 0.10f else 0.60f)
                    )
                )
            )
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Close button in top right
                IconButton(
                    onClick = onDismiss,
                    enabled = !isBusy,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .testTag("google_connect_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // ==================== 3-TILE ANIMATED ICON STACK ====================
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { bounceStack() }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragEnd = {
                                        bounceStack()
                                        scope.launch {
                                            launch { tiltX.animateTo(0f, spring(dampingRatio = 0.48f)) }
                                            launch { tiltY.animateTo(0f, spring(dampingRatio = 0.48f)) }
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch {
                                            launch { tiltX.animateTo(0f, spring(dampingRatio = 0.55f)) }
                                            launch { tiltY.animateTo(0f, spring(dampingRatio = 0.55f)) }
                                        }
                                    },
                                    onDrag = { change, drag ->
                                        change.consume()
                                        scope.launch {
                                            tiltX.snapTo((tiltX.value + drag.x * 0.45f).coerceIn(-36f, 36f))
                                            tiltY.snapTo((tiltY.value + drag.y * 0.35f).coerceIn(-22f, 22f))
                                        }
                                    }
                                )
                            }
                            .testTag("google_connect_icon_stack"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Ambient radial aura behind the stack
                        Canvas(modifier = Modifier.size(210.dp)) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        (if (isConnected) EmeraldLive else Color(0xFF4285F4)).copy(
                                            alpha = if (isDark) 0.30f else 0.18f
                                        ),
                                        Color(0xFFE11D48).copy(alpha = if (isDark) 0.12f else 0.08f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = size.minDimension * 0.52f
                                )
                            )
                        }

                        // Back-Left Tile: Watchlist Bookmark (-13°)
                        val lProg = leftFan.value
                        val boost = fanBoost.value
                        StackAccentTile(
                            icon = Icons.Default.Bookmark,
                            contentDescription = "Watchlist Sync",
                            containerColor = Color(0xFFF59E0B),
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = ((-66f - 14f * boost) * lProg + tiltX.value * 0.45f).dp.roundToPx(),
                                        y = ((8f - idleBobDp * 0.6f) * lProg + tiltY.value * 0.35f).dp.roundToPx()
                                    )
                                }
                                .graphicsLayer {
                                    rotationZ = (-14f - 6f * boost) * lProg + tiltX.value * 0.14f
                                    scaleX = 0.65f + 0.35f * lProg
                                    scaleY = 0.65f + 0.35f * lProg
                                    alpha = lProg.coerceIn(0f, 1f)
                                }
                        )

                        // Back-Right Tile: Reviews & Alerts (+13°)
                        val rProg = rightFan.value
                        StackAccentTile(
                            icon = Icons.Default.Star,
                            contentDescription = "Reviews & Alerts Sync",
                            containerColor = Color(0xFFE11D48),
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = ((66f + 14f * boost) * rProg + tiltX.value * 0.45f).dp.roundToPx(),
                                        y = ((8f + idleBobDp * 0.6f) * rProg + tiltY.value * 0.35f).dp.roundToPx()
                                    )
                                }
                                .graphicsLayer {
                                    rotationZ = (14f + 6f * boost) * rProg + tiltX.value * 0.14f
                                    scaleX = 0.65f + 0.35f * rProg
                                    scaleY = 0.65f + 0.35f * rProg
                                    alpha = rProg.coerceIn(0f, 1f)
                                }
                        )

                        // Center Foreground Tile: Multi-Color Google "G" + Sync/Connected Badge
                        val cProg = centerTile.value
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (tiltX.value * 0.8f).dp.roundToPx(),
                                        y = (idleBobDp + tiltY.value * 0.6f - 6f * boost).dp.roundToPx()
                                    )
                                }
                                .graphicsLayer {
                                    val s = (0.55f + 0.45f * cProg) * (1f + 0.06f * boost)
                                    scaleX = s
                                    scaleY = s
                                    rotationZ = tiltX.value * 0.10f
                                    alpha = cProg.coerceIn(0f, 1f)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(90.dp)
                                    .shadow(
                                        elevation = 18.dp,
                                        shape = RoundedCornerShape(26.dp),
                                        ambientColor = Color(0xFF4285F4).copy(alpha = 0.35f),
                                        spotColor = Color(0xFF4285F4).copy(alpha = 0.45f)
                                    ),
                                shape = RoundedCornerShape(26.dp),
                                color = if (isDark) Color(0xFF1E293B) else Color.White,
                                border = BorderStroke(
                                    1.4.dp,
                                    if (isConnected) EmeraldLive.copy(alpha = 0.7f) else Color.White.copy(alpha = if (isDark) 0.25f else 0.95f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AnimatedContent(
                                        targetState = isConnected,
                                        transitionSpec = {
                                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.72f)) togetherWith
                                                (fadeOut(tween(140)) + scaleOut(targetScale = 0.8f))
                                        },
                                        label = "center_google_tile_state"
                                    ) { connected ->
                                        if (connected) {
                                            Icon(
                                                imageVector = Icons.Default.CloudDone,
                                                contentDescription = "Google Account Connected",
                                                tint = EmeraldLive,
                                                modifier = Modifier.size(44.dp)
                                            )
                                        } else {
                                            GoogleMultiColorG(modifier = Modifier.size(44.dp))
                                        }
                                    }
                                }
                            }

                            // Floating Sync / Check Corner Badge
                            Surface(
                                shape = CircleShape,
                                color = statusBadgeColor,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 6.dp, y = 4.dp)
                                    .size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isConnected) Icons.Default.Check else Icons.Default.Sync,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }

                    // ==================== STAGGERED COPY & SYNC PILLS ====================
                    Column(
                        modifier = Modifier
                            .alpha(textProgress.value)
                            .offset { IntOffset(0, ((1f - textProgress.value) * 14f).dp.roundToPx()) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isConnected) "You're Connected!" else "Connect your Google Account",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isConnected) {
                                "Signed in as ${connectedName ?: "your Google Account"}. Syncing your cinema archive now."
                            } else {
                                "Back up your watchlist, ratings, reviews, and release alerts securely with Firebase Cloud Sync."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SyncBenefitChip(Icons.Default.Bookmark, "Watchlist")
                            SyncBenefitChip(Icons.Default.Star, "Reviews")
                            SyncBenefitChip(Icons.Default.NotificationsActive, "Alerts")
                        }
                    }

                    // ==================== REAL GOOGLE SIGN-IN CTA ====================
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(ctaProgress.value)
                            .offset { IntOffset(0, ((1f - ctaProgress.value) * 16f).dp.roundToPx()) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!isConnected) {
                            Button(
                                onClick = onContinueWithGoogle,
                                enabled = !isBusy,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) Color.White else Color(0xFF0F172A),
                                    contentColor = if (isDark) Color(0xFF0F172A) else Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("google_connect_continue_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = if (isDark) Color(0xFF0F172A) else Color.White
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text("Connecting…", fontWeight = FontWeight.Bold)
                                } else {
                                    GoogleMultiColorG(modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text("Continue with Google", fontWeight = FontWeight.Bold)
                                }
                            }

                            TextButton(
                                onClick = onDismiss,
                                enabled = !isBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("google_connect_guest_button")
                            ) {
                                Text(
                                    text = "Not now — Continue as Guest",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = EmeraldLive.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 13.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Cloud Sync Active", color = EmeraldLive, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StackAccentTile(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(66.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = containerColor.copy(alpha = 0.35f),
                spotColor = containerColor.copy(alpha = 0.45f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.55f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun SyncBenefitChip(icon: ImageVector, label: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Crisp vector-drawn 4-color Google "G" emblem so no external image asset is required.
 */
@Composable
private fun GoogleMultiColorG(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeW = size.minDimension * 0.21f
        val inset = strokeW * 0.55f
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val topLeft = Offset(inset, inset)

        // Red top arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 212f,
            sweepAngle = 112f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 148f,
            sweepAngle = 68f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 36f,
            sweepAngle = 116f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Blue right arc
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -14f,
            sweepAngle = 54f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Blue horizontal crossbar
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.50f, size.height * 0.50f),
            end = Offset(size.width - inset * 0.72f, size.height * 0.50f),
            strokeWidth = strokeW * 0.92f,
            cap = StrokeCap.Butt
        )
    }
}
