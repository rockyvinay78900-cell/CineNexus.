package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AiProviderMode
import com.example.data.model.TextureIntensity
import com.example.data.model.TextureThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cineNexusDataStore: DataStore<Preferences> by preferencesDataStore(name = "cinenexus_preferences")

data class CineNexusPreferences(
    val darkTheme: Boolean = true,
    val textureEnabled: Boolean = false,
    val textureTheme: TextureThemeId = TextureThemeId.NEWSPAPER,
    val textureIntensity: TextureIntensity = TextureIntensity.BALANCED,
    val liquidGlassEnabled: Boolean = true,
    val liquidGlassFrost: Float = 0.65f,
    val uiLanguage: String = "EN",
    val currency: String = "USD", // "USD" or "INR"
    val ottRegion: String = "IN", // "IN", "US", "GB", "CA", "AU"
    val motionMode: String = "kinetic", // "kinetic" or "subtle"
    val aiProviderMode: AiProviderMode = AiProviderMode.FIREBASE
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val TEXTURE_ENABLED = booleanPreferencesKey("texture_enabled")
        val TEXTURE_ID = stringPreferencesKey("texture_id")
        val TEXTURE_INTENSITY = stringPreferencesKey("texture_intensity")
        val LIQUID_GLASS_ENABLED = booleanPreferencesKey("liquid_glass_enabled")
        val LIQUID_GLASS_FROST = floatPreferencesKey("liquid_glass_frost")
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
        val CURRENCY = stringPreferencesKey("currency")
        val OTT_REGION = stringPreferencesKey("ott_region")
        val MOTION_MODE = stringPreferencesKey("motion_mode")
        val AI_PROVIDER_MODE = stringPreferencesKey("ai_provider_mode")
    }

    val preferencesFlow: Flow<CineNexusPreferences> = context.cineNexusDataStore.data.map { prefs ->
        CineNexusPreferences(
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            textureEnabled = prefs[Keys.TEXTURE_ENABLED] ?: false,
            textureTheme = TextureThemeId.fromId(prefs[Keys.TEXTURE_ID] ?: TextureThemeId.NEWSPAPER.id),
            textureIntensity = TextureIntensity.fromId(prefs[Keys.TEXTURE_INTENSITY] ?: TextureIntensity.BALANCED.id),
            liquidGlassEnabled = prefs[Keys.LIQUID_GLASS_ENABLED] ?: true,
            liquidGlassFrost = (prefs[Keys.LIQUID_GLASS_FROST] ?: 0.65f).coerceIn(0.2f, 1.0f),
            uiLanguage = prefs[Keys.UI_LANGUAGE] ?: "EN",
            currency = prefs[Keys.CURRENCY] ?: "USD",
            ottRegion = prefs[Keys.OTT_REGION] ?: "IN",
            motionMode = prefs[Keys.MOTION_MODE] ?: "kinetic",
            aiProviderMode = AiProviderMode.fromId(prefs[Keys.AI_PROVIDER_MODE] ?: AiProviderMode.FIREBASE.id)
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.cineNexusDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setTextureEnabled(enabled: Boolean) {
        context.cineNexusDataStore.edit { it[Keys.TEXTURE_ENABLED] = enabled }
    }

    suspend fun setTextureTheme(theme: TextureThemeId) {
        context.cineNexusDataStore.edit {
            it[Keys.TEXTURE_ID] = theme.id
            it[Keys.TEXTURE_ENABLED] = true
        }
    }

    suspend fun setTextureIntensity(intensity: TextureIntensity) {
        context.cineNexusDataStore.edit { it[Keys.TEXTURE_INTENSITY] = intensity.id }
    }

    suspend fun setLiquidGlassEnabled(enabled: Boolean) {
        context.cineNexusDataStore.edit { it[Keys.LIQUID_GLASS_ENABLED] = enabled }
    }

    suspend fun setLiquidGlassFrost(frost: Float) {
        context.cineNexusDataStore.edit { it[Keys.LIQUID_GLASS_FROST] = frost.coerceIn(0.2f, 1.0f) }
    }

    suspend fun setUiLanguage(code: String) {
        context.cineNexusDataStore.edit { it[Keys.UI_LANGUAGE] = code }
    }

    suspend fun setCurrency(currency: String) {
        context.cineNexusDataStore.edit { it[Keys.CURRENCY] = currency }
    }

    suspend fun setOttRegion(region: String) {
        context.cineNexusDataStore.edit { it[Keys.OTT_REGION] = region }
    }

    suspend fun setMotionMode(mode: String) {
        context.cineNexusDataStore.edit { it[Keys.MOTION_MODE] = mode }
    }

    suspend fun setAiProviderMode(mode: AiProviderMode) {
        context.cineNexusDataStore.edit { it[Keys.AI_PROVIDER_MODE] = mode.id }
    }
}
