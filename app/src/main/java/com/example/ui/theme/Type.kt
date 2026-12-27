package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.TextureThemeId

val PlayfairDisplayFont = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
val InterFont = FontFamily(Font(R.font.inter, FontWeight.Normal))
val CormorantFont = FontFamily(Font(R.font.cormorant_garamond, FontWeight.Normal))
val LoraFont = FontFamily(Font(R.font.lora, FontWeight.Normal))
val SyneFont = FontFamily(Font(R.font.syne, FontWeight.Normal))
val SpaceMonoFont = FontFamily(Font(R.font.space_mono, FontWeight.Normal))
val NewsreaderFont = FontFamily(Font(R.font.newsreader, FontWeight.Normal))
val InstrumentSerifFont = FontFamily(Font(R.font.instrument_serif, FontWeight.Normal))
val DmSansFont = FontFamily(Font(R.font.dm_sans, FontWeight.Normal))
val CinzelFont = FontFamily(Font(R.font.cinzel, FontWeight.Normal))
val PlusJakartaFont = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val FrauncesFont = FontFamily(Font(R.font.fraunces, FontWeight.Normal))
val SpaceGroteskFont = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))

fun fontPairFor(textureEnabled: Boolean, textureTheme: TextureThemeId): Pair<FontFamily, FontFamily> {
    if (!textureEnabled) return PlayfairDisplayFont to InterFont
    return when (textureTheme) {
        TextureThemeId.AUTUMN -> CormorantFont to LoraFont
        TextureThemeId.SCRATCHED -> SyneFont to SpaceMonoFont
        TextureThemeId.NEWSPAPER -> PlayfairDisplayFont to NewsreaderFont
        TextureThemeId.FILMDUST -> InstrumentSerifFont to DmSansFont
        TextureThemeId.PLASTER -> CinzelFont to PlusJakartaFont
        TextureThemeId.WRINKLED -> FrauncesFont to SpaceGroteskFont
    }
}

fun buildCineNexusTypography(displayFont: FontFamily, bodyFont: FontFamily): Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    titleSmall = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp
    )
)
