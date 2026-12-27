package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.model.TextureIntensity
import com.example.data.model.TextureThemeId
import kotlin.math.cos
import kotlin.math.sin

private class DeterministicRng(seedInit: Int) {
    private var seed: Long = seedInit.toLong().coerceAtLeast(1L)
    fun nextFloat(): Float {
        seed = (seed * 16807L) % 2147483647L
        return (seed - 1L).toFloat() / 2147483646f
    }
}

@Composable
fun ProceduralTextureBackdrop(
    textureTheme: TextureThemeId,
    intensity: TextureIntensity,
    modifier: Modifier = Modifier
) {
    val alphaMult = intensity.alphaMultiplier
    Canvas(modifier = modifier.fillMaxSize()) {
        when (textureTheme) {
            TextureThemeId.AUTUMN -> drawAutumnCanopy(alphaMult)
            TextureThemeId.SCRATCHED -> drawNoirCelluloid(alphaMult)
            TextureThemeId.NEWSPAPER -> drawBroadsheetPress(alphaMult)
            TextureThemeId.FILMDUST -> drawFilmDust(alphaMult)
            TextureThemeId.PLASTER -> drawStuccoPlaster(alphaMult)
            TextureThemeId.WRINKLED -> drawCrumpledPaper(alphaMult)
        }
    }
}

private fun DrawScope.drawAutumnCanopy(alphaMult: Float) {
    val rng = DeterministicRng(4109)
    val leafColors = listOf(
        Color(0xFF2E332A), Color(0xFF8A2C22), Color(0xFFA68D78),
        Color(0xFFD4943A), Color(0xFFB56B2A), Color(0xFF6E261E)
    )
    val count = 34
    repeat(count) {
        val cx = rng.nextFloat() * size.width
        val cy = rng.nextFloat() * size.height
        val s = 48f + rng.nextFloat() * 72f
        val angle = rng.nextFloat() * 360f
        val col = leafColors[(rng.nextFloat() * leafColors.size).toInt().coerceIn(0, leafColors.lastIndex)]
        rotate(angle, pivot = Offset(cx, cy)) {
            val path = Path().apply {
                moveTo(cx, cy + s * 0.55f)
                lineTo(cx, cy + s * 0.22f)
                lineTo(cx - s * 0.42f, cy + s * 0.26f)
                lineTo(cx - s * 0.28f, cy + s * 0.06f)
                lineTo(cx - s * 0.58f, cy - s * 0.12f)
                lineTo(cx - s * 0.25f, cy - s * 0.18f)
                lineTo(cx - s * 0.34f, cy - s * 0.45f)
                lineTo(cx - s * 0.1f, cy - s * 0.32f)
                lineTo(cx, cy - s * 0.68f)
                lineTo(cx + s * 0.1f, cy - s * 0.32f)
                lineTo(cx + s * 0.34f, cy - s * 0.45f)
                lineTo(cx + s * 0.25f, cy - s * 0.18f)
                lineTo(cx + s * 0.58f, cy - s * 0.12f)
                lineTo(cx + s * 0.28f, cy + s * 0.06f)
                lineTo(cx + s * 0.42f, cy + s * 0.26f)
                close()
            }
            drawPath(path, color = col.copy(alpha = (0.34f * alphaMult).coerceAtMost(0.75f)))
            drawLine(
                color = Color(0xFFFFEBCD).copy(alpha = (0.14f * alphaMult).coerceAtMost(0.32f)),
                start = Offset(cx, cy + s * 0.35f),
                end = Offset(cx, cy - s * 0.52f),
                strokeWidth = 1.4f
            )
        }
    }
}

private fun DrawScope.drawNoirCelluloid(alphaMult: Float) {
    val rng = DeterministicRng(7919)
    // Silver-halide micro grain
    repeat(320) {
        val x = rng.nextFloat() * size.width
        val y = rng.nextFloat() * size.height
        val a = ((0.05f + rng.nextFloat() * 0.12f) * alphaMult).coerceAtMost(0.32f)
        drawCircle(Color.White.copy(alpha = a), radius = 1.2f + rng.nextFloat() * 1.4f, center = Offset(x, y))
    }
    // Fine vertical & diagonal celluloid scratches
    repeat(32) {
        val x1 = rng.nextFloat() * size.width
        val y1 = rng.nextFloat() * size.height
        val len = 80f + rng.nextFloat() * 260f
        val drift = (rng.nextFloat() - 0.5f) * 34f
        val a = ((0.06f + rng.nextFloat() * 0.14f) * alphaMult).coerceAtMost(0.35f)
        drawLine(
            color = Color.White.copy(alpha = a),
            start = Offset(x1, y1),
            end = Offset(x1 + drift, y1 + len),
            strokeWidth = 0.8f + rng.nextFloat() * 1.2f
        )
    }
    // Crimson projector flare accent
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF2A4B).copy(alpha = (0.10f * alphaMult).coerceAtMost(0.22f)), Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.12f),
            radius = size.maxDimension * 0.55f
        )
    )
}

private fun DrawScope.drawBroadsheetPress(alphaMult: Float) {
    val rng = DeterministicRng(1928)
    val ink = Color(0xFF181715)
    // Broadsheet column rules
    val cols = 4
    val stepX = size.width / cols
    for (i in 1 until cols) {
        drawLine(
            color = ink.copy(alpha = (0.10f * alphaMult).coerceAtMost(0.24f)),
            start = Offset(stepX * i, 0f),
            end = Offset(stepX * i, size.height),
            strokeWidth = 1.2f
        )
    }
    // Horizontal editorial lines
    var y = 64f
    while (y < size.height) {
        drawLine(
            color = ink.copy(alpha = (0.05f * alphaMult).coerceAtMost(0.14f)),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f
        )
        y += 140f
    }
    // Vintage print ink speckles
    repeat(240) {
        val x = rng.nextFloat() * size.width
        val sy = rng.nextFloat() * size.height
        drawCircle(
            color = ink.copy(alpha = ((0.04f + rng.nextFloat() * 0.08f) * alphaMult).coerceAtMost(0.22f)),
            radius = 1.0f + rng.nextFloat() * 1.6f,
            center = Offset(x, sy)
        )
    }
}

private fun DrawScope.drawFilmDust(alphaMult: Float) {
    val rng = DeterministicRng(3535)
    val speckColor = Color(0xFF18181B)
    // Archival dust flecks
    repeat(220) {
        val x = rng.nextFloat() * size.width
        val y = rng.nextFloat() * size.height
        drawCircle(
            color = speckColor.copy(alpha = ((0.04f + rng.nextFloat() * 0.10f) * alphaMult).coerceAtMost(0.26f)),
            radius = 0.9f + rng.nextFloat() * 2.1f,
            center = Offset(x, y)
        )
    }
    // Curved archival micro-fibers
    repeat(20) {
        val x = rng.nextFloat() * size.width
        val y = rng.nextFloat() * size.height
        val r = 10f + rng.nextFloat() * 26f
        val angle = rng.nextFloat() * 6.28f
        val path = Path().apply {
            moveTo(x, y)
            quadraticTo(
                x + cos(angle) * r,
                y + sin(angle) * r,
                x + cos(angle + 0.8f) * r * 1.6f,
                y + sin(angle + 0.8f) * r * 1.6f
            )
        }
        drawPath(
            path = path,
            color = speckColor.copy(alpha = (0.12f * alphaMult).coerceAtMost(0.28f)),
            style = Stroke(width = 1.1f)
        )
    }
    // Subtle 35mm sprocket guide ticks along right margin
    var sy = 24f
    while (sy < size.height) {
        drawRect(
            color = speckColor.copy(alpha = (0.06f * alphaMult).coerceAtMost(0.16f)),
            topLeft = Offset(size.width - 14f, sy),
            size = Size(8f, 16f)
        )
        sy += 44f
    }
}

private fun DrawScope.drawStuccoPlaster(alphaMult: Float) {
    val rng = DeterministicRng(5501)
    // Soft sculptural trowel sweeps
    repeat(16) {
        val cx = rng.nextFloat() * size.width
        val cy = rng.nextFloat() * size.height
        val radius = 140f + rng.nextFloat() * 260f
        val isLight = rng.nextFloat() > 0.45f
        val tint = if (isLight) Color.White else Color(0xFF8C9289)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tint.copy(alpha = (0.18f * alphaMult).coerceAtMost(0.34f)), Color.Transparent),
                center = Offset(cx, cy),
                radius = radius
            ),
            radius = radius,
            center = Offset(cx, cy)
        )
    }
    // Mineral plaster pores
    repeat(180) {
        val x = rng.nextFloat() * size.width
        val y = rng.nextFloat() * size.height
        drawCircle(
            color = Color(0xFF2F3631).copy(alpha = (0.05f * alphaMult).coerceAtMost(0.14f)),
            radius = 1.2f + rng.nextFloat() * 1.5f,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawCrumpledPaper(alphaMult: Float) {
    val rng = DeterministicRng(9091)
    // Origami crease facets
    repeat(14) {
        val x1 = rng.nextFloat() * size.width
        val y1 = rng.nextFloat() * size.height
        val x2 = x1 + (rng.nextFloat() - 0.5f) * size.width * 0.7f
        val y2 = y1 + (rng.nextFloat() - 0.5f) * size.height * 0.45f
        val x3 = x1 + (rng.nextFloat() - 0.5f) * size.width * 0.55f
        val y3 = y1 + (rng.nextFloat() - 0.5f) * size.height * 0.5f
        val path = Path().apply {
            moveTo(x1, y1)
            lineTo(x2, y2)
            lineTo(x3, y3)
            close()
        }
        val shade = if (it % 2 == 0) Color(0xFF94A3B8) else Color(0xFFCBD5E1)
        drawPath(path, color = shade.copy(alpha = (0.11f * alphaMult).coerceAtMost(0.24f)))
        drawLine(
            color = Color(0xFF475569).copy(alpha = (0.12f * alphaMult).coerceAtMost(0.28f)),
            start = Offset(x1, y1),
            end = Offset(x2, y2),
            strokeWidth = 1.1f
        )
    }
}
