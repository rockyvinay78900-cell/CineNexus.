package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

/**
 * 4-beat CineNexus logo splash modeled on the GetYourGuide splash animation:
 *
 * - Beat 1 (0–300ms): Solid crimson stage with crisp white C-dot monogram lock-in.
 * - Beat 2 (300–720ms): Monogram widens & morphs cleanly into uppercase "CINE NEXUS".
 * - Beat 3 (720–960ms): Wordmark snaps inward into a single crisp white center dot.
 * - Beat 4 (960–1280ms): White dot pops radially into a sharp circular iris revealing
 *   the already-mounted live Discover feed underneath.
 *
 * Tapping anywhere accelerates dismissal in 130ms.
 * Respects system animator duration scale (160ms static fade when reduced motion is on).
 */
@Composable
fun CineModeIntroOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reducedMotion = remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        scale == 0f
    }

    // Beat 1: C-dot monogram
    val monogramScale = remember { Animatable(if (reducedMotion) 1f else 0.84f) }
    val monogramAlpha = remember { Animatable(if (reducedMotion) 0f else 1f) }

    // Beat 2: Uppercase CINE NEXUS wordmark
    val wordmarkAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val wordmarkScaleX = remember { Animatable(if (reducedMotion) 1f else 0.68f) }
    val wordmarkScaleY = remember { Animatable(if (reducedMotion) 1f else 0.88f) }

    // Beat 3: Single white center dot
    val dotScale = remember { Animatable(0f) }
    val dotAlpha = remember { Animatable(0f) }

    // Beat 4: Crisp radial portal cutout + overall fade
    val irisProgress = remember { Animatable(0f) }
    val veilAlpha = remember { Animatable(1f) }
    var dismissed by remember { mutableStateOf(false) }

    val finishOnce: () -> Unit = remember(onFinished) {
        {
            if (!dismissed) {
                dismissed = true
                onFinished()
            }
        }
    }

    val triggerSkip: () -> Unit = {
        if (!dismissed) {
            scope.launch {
                veilAlpha.animateTo(0f, tween(130, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
                finishOnce()
            }
        }
    }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            delay(80)
            veilAlpha.animateTo(0f, tween(160, easing = LinearEasing))
            finishOnce()
            return@LaunchedEffect
        }

        val fastOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
        val snapIn = CubicBezierEasing(0.55f, 0f, 0.9f, 0.35f)
        val portalEase = CubicBezierEasing(0.38f, 0f, 0.14f, 1f)

        // Beat 1 (0–300ms): Crisp C-dot monogram pops in & holds briefly
        monogramScale.animateTo(1f, tween(210, easing = fastOut))
        delay(90)

        // Beat 2 (300–720ms): Monogram widens & hands off cleanly to uppercase CINE NEXUS
        coroutineScope {
            launch {
                monogramScale.animateTo(1.22f, tween(150, easing = fastOut))
            }
            launch {
                monogramAlpha.animateTo(0f, tween(130, easing = LinearEasing))
            }
            launch {
                delay(40)
                wordmarkAlpha.animateTo(1f, tween(160, easing = fastOut))
            }
            launch {
                delay(40)
                wordmarkScaleX.animateTo(1f, tween(220, easing = fastOut))
            }
            launch {
                delay(40)
                wordmarkScaleY.animateTo(1f, tween(220, easing = fastOut))
            }
        }
        delay(160)

        // Beat 3 (720–960ms): Wordmark collapses straight into a single white center dot
        coroutineScope {
            launch {
                wordmarkScaleX.animateTo(0.08f, tween(170, easing = snapIn))
            }
            launch {
                wordmarkScaleY.animateTo(0.60f, tween(170, easing = snapIn))
            }
            launch {
                delay(70)
                wordmarkAlpha.animateTo(0f, tween(110, easing = LinearEasing))
            }
            launch {
                delay(90)
                dotAlpha.snapTo(1f)
                dotScale.animateTo(1.24f, tween(100, easing = fastOut))
                dotScale.animateTo(1f, tween(70, easing = LinearEasing))
            }
        }

        // Beat 4 (960–1280ms): Single white dot expands radially into the live Discover feed
        coroutineScope {
            launch {
                dotAlpha.animateTo(0f, tween(90, easing = LinearEasing))
            }
            launch {
                irisProgress.animateTo(1f, tween(320, easing = portalEase))
            }
            launch {
                delay(210)
                veilAlpha.animateTo(0f, tween(110, easing = LinearEasing))
            }
        }
        finishOnce()
    }

    val splashCrimson = Color(0xFFE11D48)

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = veilAlpha.value }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClickLabel = "Skip opening animation",
                onClick = triggerSkip
            )
            .semantics { contentDescription = "CineNexus logo splash. Tap to skip." }
            .testTag("cinemode_intro_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Solid CineNexus crimson canvas with sharp expanding dot-portal cutout
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.5f, h * 0.5f)
            val maxRadius = hypot(w, h) * 0.58f
            val baseDotRadius = 8.dp.toPx()

            drawRect(
                color = splashCrimson,
                size = size
            )

            // Crisp expanding portal punched cleanly through crimson to the live home feed
            val ip = irisProgress.value
            if (ip > 0f) {
                val portalRadius = baseDotRadius + (maxRadius - baseDotRadius) * ip
                drawCircle(
                    color = Color.Black,
                    radius = portalRadius,
                    center = center,
                    blendMode = BlendMode.DstOut
                )
            }
        }

        // Beat 1: Geometric white C + cinema dot monogram (echoing reference frame 00:00)
        if (monogramAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer {
                        alpha = monogramAlpha.value
                        scaleX = monogramScale.value
                        scaleY = monogramScale.value
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = size.minDimension * 0.24f
                    val inset = strokeW * 0.5f
                    val arcSize = size.minDimension - strokeW
                    // Bold circular C opening cleanly on the right
                    drawArc(
                        color = Color.White,
                        startAngle = 36f,
                        sweepAngle = 288f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                    )
                    // Signature centered-left white dot nestled inside the monogram
                    drawCircle(
                        color = Color.White,
                        radius = size.minDimension * 0.135f,
                        center = Offset(size.width * 0.44f, size.height * 0.5f)
                    )
                    // Crisp horizontal crossbar accent completing the geometric cinema emblem
                    val barW = size.width * 0.24f
                    val barH = strokeW * 0.72f
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(size.width * 0.62f, size.height * 0.5f - barH * 0.5f),
                        size = Size(barW, barH)
                    )
                }
            }
        }

        // Beat 2: Bold uppercase CINE NEXUS wordmark (echoing reference frame 00:01)
        if (wordmarkAlpha.value > 0.01f) {
            Text(
                text = "CINE NEXUS",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 27.sp,
                    letterSpacing = 1.8.sp,
                    color = Color.White
                ),
                modifier = Modifier.graphicsLayer {
                    alpha = wordmarkAlpha.value
                    scaleX = wordmarkScaleX.value
                    scaleY = wordmarkScaleY.value
                }
            )
        }

        // Beat 3: Single crisp white center dot before portal expansion (echoing reference frame 00:02)
        if (dotAlpha.value > 0.01f && dotScale.value > 0.01f) {
            Canvas(
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer {
                        alpha = dotAlpha.value
                        scaleX = dotScale.value
                        scaleY = dotScale.value
                    }
            ) {
                drawCircle(color = Color.White)
            }
        }
    }
}
