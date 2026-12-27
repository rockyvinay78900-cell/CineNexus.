package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.data.model.TextureThemeId

val Crimson600 = Color(0xFFE11D48)
val Crimson700 = Color(0xFFBE123C)
val Crimson100 = Color(0xFFFFE4E6)
val AmberGold = Color(0xFFF59E0B)
val EmeraldLive = Color(0xFF10B981)

val EditorialLightColorScheme = lightColorScheme(
    primary = Crimson600,
    onPrimary = Color.White,
    primaryContainer = Crimson100,
    onPrimaryContainer = Color(0xFF881337),
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF0F172A),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = Color(0xFFF8F9FB),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0)
)

val EditorialDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFB7185),
    onPrimary = Color(0xFF4C0519),
    primaryContainer = Color(0xFF881337),
    onPrimaryContainer = Color(0xFFFFE4E6),
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = Color(0xFF0B0F19),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1F2937)
)

fun textureColorScheme(theme: TextureThemeId): ColorScheme = when (theme) {
    TextureThemeId.AUTUMN -> darkColorScheme(
        primary = Color(0xFFE6A23C),
        onPrimary = Color(0xFF231808),
        primaryContainer = Color(0xFF4B3014),
        onPrimaryContainer = Color(0xFFFDE6C2),
        secondary = Color(0xFFC8A98E),
        onSecondary = Color(0xFF23180E),
        secondaryContainer = Color(0xFF33261C),
        onSecondaryContainer = Color(0xFFF4EDE4),
        tertiary = Color(0xFFD97742),
        onTertiary = Color.White,
        background = Color(0xFF181410),
        onBackground = Color(0xFFF4EDE4),
        surface = Color(0xFF231B15),
        onSurface = Color(0xFFF4EDE4),
        surfaceVariant = Color(0xFF2E231B),
        onSurfaceVariant = Color(0xFFC8B4A0),
        outline = Color(0xFF5C4736),
        outlineVariant = Color(0xFF3E3024)
    )
    TextureThemeId.SCRATCHED -> darkColorScheme(
        primary = Color(0xFFFF2A4B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF4A0E1B),
        onPrimaryContainer = Color(0xFFFFD6DC),
        secondary = Color(0xFFD4D4D8),
        onSecondary = Color(0xFF09090B),
        secondaryContainer = Color(0xFF1C1C1F),
        onSecondaryContainer = Color(0xFFFAFAFA),
        tertiary = Color(0xFFF59E0B),
        onTertiary = Color(0xFF1C1917),
        background = Color(0xFF060606),
        onBackground = Color(0xFFFAFAFA),
        surface = Color(0xFF111111),
        onSurface = Color(0xFFFAFAFA),
        surfaceVariant = Color(0xFF1C1C1C),
        onSurfaceVariant = Color(0xFFA1A1AA),
        outline = Color(0xFF52525B),
        outlineVariant = Color(0xFF27272A)
    )
    TextureThemeId.NEWSPAPER -> lightColorScheme(
        primary = Color(0xFFB91C1C),
        onPrimary = Color(0xFFFAF7F0),
        primaryContainer = Color(0xFFFCE7E7),
        onPrimaryContainer = Color(0xFF7F1D1D),
        secondary = Color(0xFF44403C),
        onSecondary = Color(0xFFFAF7F0),
        secondaryContainer = Color(0xFFEBE5D8),
        onSecondaryContainer = Color(0xFF141312),
        tertiary = Color(0xFF92400E),
        onTertiary = Color.White,
        background = Color(0xFFD4CFC4),
        onBackground = Color(0xFF141312),
        surface = Color(0xFFF5F1E8),
        onSurface = Color(0xFF141312),
        surfaceVariant = Color(0xFFEBE5D8),
        onSurfaceVariant = Color(0xFF44403C),
        outline = Color(0xFF181715),
        outlineVariant = Color(0xFF78716C)
    )
    TextureThemeId.FILMDUST -> lightColorScheme(
        primary = Color(0xFFBE123C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE4E6),
        onPrimaryContainer = Color(0xFF881337),
        secondary = Color(0xFF3F3F46),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF4F3EE),
        onSecondaryContainer = Color(0xFF18181B),
        tertiary = Color(0xFFB45309),
        onTertiary = Color.White,
        background = Color(0xFFF6F5F1),
        onBackground = Color(0xFF18181B),
        surface = Color(0xFFFFFDF9),
        onSurface = Color(0xFF18181B),
        surfaceVariant = Color(0xFFECEAE2),
        onSurfaceVariant = Color(0xFF52525B),
        outline = Color(0xFFD4D4D8),
        outlineVariant = Color(0xFFE4E4E7)
    )
    TextureThemeId.PLASTER -> lightColorScheme(
        primary = Color(0xFF2F4F4F),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDCE6E2),
        onPrimaryContainer = Color(0xFF1B2F2F),
        secondary = Color(0xFFA16207),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF1ECE1),
        onSecondaryContainer = Color(0xFF1F2421),
        tertiary = Color(0xFFA16207),
        onTertiary = Color.White,
        background = Color(0xFFE6E7E3),
        onBackground = Color(0xFF1F2421),
        surface = Color(0xFFF6F6F3),
        onSurface = Color(0xFF1F2421),
        surfaceVariant = Color(0xFFEAEBE6),
        onSurfaceVariant = Color(0xFF5B635D),
        outline = Color(0xFFC2C6BE),
        outlineVariant = Color(0xFFD8DBD4)
    )
    TextureThemeId.WRINKLED -> lightColorScheme(
        primary = Color(0xFF2563EB),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF1E3A8A),
        secondary = Color(0xFF475569),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF1F5F9),
        onSecondaryContainer = Color(0xFF111827),
        tertiary = Color(0xFF0EA5E9),
        onTertiary = Color.White,
        background = Color(0xFFFAFAFA),
        onBackground = Color(0xFF111827),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF111827),
        surfaceVariant = Color(0xFFF3F4F6),
        onSurfaceVariant = Color(0xFF4B5563),
        outline = Color(0xFFCBD5E1),
        outlineVariant = Color(0xFFE5E7EB)
    )
}
