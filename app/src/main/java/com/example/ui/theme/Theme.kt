package com.example.ui.theme

import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.TextureIntensity
import com.example.data.model.TextureThemeId
import com.example.data.preferences.CineNexusPreferences

data class CineNexusVisualStyle(
    val isDark: Boolean = false,
    val textureEnabled: Boolean = false,
    val textureTheme: TextureThemeId = TextureThemeId.NEWSPAPER,
    val textureIntensity: TextureIntensity = TextureIntensity.BALANCED,
    val liquidGlassEnabled: Boolean = false,
    val liquidGlassFrost: Float = 0.65f,
    val reducedMotion: Boolean = false,
    val cardCornerRadius: Dp = 18.dp,
    val strongInkBorder: Boolean = false
)

val LocalCineNexusVisualStyle = staticCompositionLocalOf { CineNexusVisualStyle() }

@Composable
fun CineNexusTheme(
    preferences: CineNexusPreferences,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemReducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }

    val effectiveDark = if (preferences.textureEnabled) {
        preferences.textureTheme.isDarkPalette
    } else {
        preferences.darkTheme
    }

    val colorScheme = remember(preferences.darkTheme, preferences.textureEnabled, preferences.textureTheme) {
        if (preferences.textureEnabled) {
            textureColorScheme(preferences.textureTheme)
        } else if (preferences.darkTheme) {
            EditorialDarkColorScheme
        } else {
            EditorialLightColorScheme
        }
    }

    val typography = remember(preferences.textureEnabled, preferences.textureTheme) {
        val (display, body) = fontPairFor(preferences.textureEnabled, preferences.textureTheme)
        buildCineNexusTypography(display, body)
    }

    val cornerRadius = remember(preferences.textureEnabled, preferences.textureTheme) {
        if (!preferences.textureEnabled) 18.dp
        else when (preferences.textureTheme) {
            TextureThemeId.SCRATCHED, TextureThemeId.NEWSPAPER -> 4.dp
            TextureThemeId.FILMDUST -> 8.dp
            TextureThemeId.WRINKLED -> 10.dp
            TextureThemeId.PLASTER -> 14.dp
            TextureThemeId.AUTUMN -> 16.dp
        }
    }

    val visualStyle = CineNexusVisualStyle(
        isDark = effectiveDark,
        textureEnabled = preferences.textureEnabled,
        textureTheme = preferences.textureTheme,
        textureIntensity = preferences.textureIntensity,
        liquidGlassEnabled = preferences.liquidGlassEnabled,
        liquidGlassFrost = preferences.liquidGlassFrost,
        reducedMotion = systemReducedMotion || preferences.motionMode == "subtle",
        cardCornerRadius = cornerRadius,
        strongInkBorder = preferences.textureEnabled && preferences.textureTheme == TextureThemeId.NEWSPAPER
    )

    CompositionLocalProvider(LocalCineNexusVisualStyle provides visualStyle) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
