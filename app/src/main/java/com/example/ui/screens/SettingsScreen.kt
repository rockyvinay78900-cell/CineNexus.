package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AiProviderMode
import com.example.data.model.TextureIntensity
import com.example.data.model.TextureThemeId
import com.example.ui.CineNexusViewModel
import com.example.ui.components.CineNexusCard
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.LocalCineNexusVisualStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: CineNexusViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val account by viewModel.account.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val creds by viewModel.credentialsStatus.collectAsStateWithLifecycle()
    val visualStyle = LocalCineNexusVisualStyle.current

    var tmdbApiKeyInput by remember { mutableStateOf("") }
    var tmdbReadTokenInput by remember { mutableStateOf("") }
    var geminiKeyInput by remember { mutableStateOf("") }
    var groqKeyInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen")
    ) {
        TopAppBar(
            title = { Text("Settings & Visual Studio") },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Account & Cloud Sync
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Account & Cloud Sync", style = MaterialTheme.typography.titleMedium)
                        if (account != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(account?.displayName ?: "Member", style = MaterialTheme.typography.titleSmall)
                                    Text(account?.email ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.signOut(context) },
                                    enabled = !authBusy,
                                    modifier = Modifier.testTag("settings_sign_out_button")
                                ) {
                                    Text("Sign Out")
                                }
                            }
                        } else {
                            Text(
                                text = "Currently using Guest Mode (saved locally in Room). Sign in with Google to sync Watchlist, Reviews, Alerts, and Smart Filters via Firebase Firestore.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { viewModel.signInWithGoogle(context) },
                                enabled = !authBusy,
                                modifier = Modifier.testTag("settings_google_signin_button")
                            ) {
                                Text("Continue with Google")
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Auth scope note: Other social sign-in buttons (Apple, Facebook, Instagram, X) and Phone/Email OTP shown in the web prototype are intentionally omitted rather than simulated. Only real Google Sign-In + Firebase Auth is connected.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // 2. Editorial Theme & Motion Preferences
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Theme & Motion", style = MaterialTheme.typography.titleMedium)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dark Editorial Mode", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (prefs.textureEnabled) "Overridden while Texture Studio palette is active" else "Switch between Editorial Light and Dark",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.darkTheme,
                                onCheckedChange = { viewModel.setDarkTheme(it) },
                                modifier = Modifier.testTag("settings_dark_theme_switch")
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Motion Intensity", style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = prefs.motionMode == "kinetic",
                                    onClick = { viewModel.setMotionMode("kinetic") },
                                    label = { Text("Kinetic") }
                                )
                                FilterChip(
                                    selected = prefs.motionMode == "subtle",
                                    onClick = { viewModel.setMotionMode("subtle") },
                                    label = { Text("Subtle / Reduced") }
                                )
                            }
                            if (visualStyle.reducedMotion) {
                                Text(
                                    text = "Reduced motion active (honors Android accessibility & Subtle mode).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // 3. Texture & Design Studio (6 Procedural Canvas Themes)
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Texture & Design Studio", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "6 procedural Compose Canvas backdrops with custom font pairs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.textureEnabled,
                                onCheckedChange = { viewModel.setTextureEnabled(it) },
                                modifier = Modifier.testTag("settings_texture_switch")
                            )
                        }

                        TextureThemeId.entries.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { theme ->
                                    val selected = prefs.textureEnabled && prefs.textureTheme == theme
                                    Surface(
                                        onClick = { viewModel.setTextureTheme(theme) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("texture_theme_${theme.id}"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(theme.accentHex))
                                                )
                                                Text(theme.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                            }
                                            Text(theme.fontPairLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }

                        if (prefs.textureEnabled) {
                            Text("Texture Intensity", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextureIntensity.entries.forEach { intensity ->
                                    FilterChip(
                                        selected = prefs.textureIntensity == intensity,
                                        onClick = { viewModel.setTextureIntensity(intensity) },
                                        label = { Text(intensity.label) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Liquid Glass Surfaces
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Liquid Glass Surfaces", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Translucent frosted editorial cards with specular borders",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.liquidGlassEnabled,
                                onCheckedChange = { viewModel.setLiquidGlassEnabled(it) },
                                modifier = Modifier.testTag("settings_liquid_glass_switch")
                            )
                        }
                        if (prefs.liquidGlassEnabled) {
                            Text(
                                text = "Frost & Translucency: ${(prefs.liquidGlassFrost * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Slider(
                                value = prefs.liquidGlassFrost,
                                onValueChange = { viewModel.setLiquidGlassFrost(it) },
                                valueRange = 0.2f..1.0f
                            )
                        }
                    }
                }
            }

            // 5. Language, Currency & Streaming Region
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Locale, Currency & Streaming Region", style = MaterialTheme.typography.titleMedium)

                        Text("Preferred Language", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val langs = listOf("EN" to "English", "TE" to "తెలుగు", "HI" to "हिन्दी", "TA" to "தமிழ்", "KN" to "ಕನ್ನಡ", "ML" to "മലയാളം", "KO" to "한국어", "JA" to "日本語")
                            items(langs) { (code, label) ->
                                FilterChip(
                                    selected = prefs.uiLanguage == code,
                                    onClick = { viewModel.setUiLanguage(code) },
                                    label = { Text("$code • $label") }
                                )
                            }
                        }

                        Text("Box Office Currency", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = prefs.currency == "USD", onClick = { viewModel.setCurrency("USD") }, label = { Text("USD ($)") })
                            FilterChip(selected = prefs.currency == "INR", onClick = { viewModel.setCurrency("INR") }, label = { Text("INR (₹ Crores)") })
                        }

                        Text("OTT Watch Provider Region", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("IN", "US", "GB", "CA", "AU")) { region ->
                                FilterChip(
                                    selected = prefs.ottRegion == region,
                                    onClick = { viewModel.setOttRegion(region) },
                                    label = { Text(region) }
                                )
                            }
                        }
                    }
                }
            }

            // 6. AI Studio Provider Mode
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("AI Studio Provider", style = MaterialTheme.typography.titleMedium)
                        AiProviderMode.entries.forEach { mode ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = prefs.aiProviderMode == mode,
                                    onClick = { viewModel.setAiProviderMode(mode) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mode.label, style = MaterialTheme.typography.titleSmall)
                                    Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // 7. Encrypted API Credentials (Android Keystore)
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("API Credentials (Keystore Vault)", style = MaterialTheme.typography.titleMedium)
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Credentials entered here are encrypted on-device using Android Keystore (AES-256-GCM) and are never hardcoded in source code. For a production consumer app, routing third-party API calls through a backend proxy server is safer than storing client-side API keys.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VaultStatusBadge("TMDB", creds.hasTmdbKeyOrToken)
                            VaultStatusBadge("User Gemini", creds.hasUserGeminiKey)
                            VaultStatusBadge("User Groq", creds.hasUserGroqKey)
                        }

                        OutlinedTextField(
                            value = tmdbApiKeyInput,
                            onValueChange = { tmdbApiKeyInput = it },
                            label = { Text("TMDB v3 API Key (optional)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_tmdb_key_input")
                        )

                        OutlinedTextField(
                            value = tmdbReadTokenInput,
                            onValueChange = { tmdbReadTokenInput = it },
                            label = { Text("TMDB Read Access Token (Bearer)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_tmdb_token_input")
                        )

                        OutlinedTextField(
                            value = geminiKeyInput,
                            onValueChange = { geminiKeyInput = it },
                            label = { Text("User Gemini API Key (optional)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = groqKeyInput,
                            onValueChange = { groqKeyInput = it },
                            label = { Text("User Groq API Key (optional)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.saveApiCredentials(
                                        tmdbApiKey = tmdbApiKeyInput,
                                        tmdbReadToken = tmdbReadTokenInput,
                                        geminiKey = geminiKeyInput,
                                        groqKey = groqKeyInput
                                    )
                                    tmdbApiKeyInput = ""
                                    tmdbReadTokenInput = ""
                                    geminiKeyInput = ""
                                    groqKeyInput = ""
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_save_credentials_button")
                            ) {
                                Text("Save to Keystore")
                            }
                            OutlinedButton(
                                onClick = { viewModel.clearAllApiCredentials() },
                                modifier = Modifier.testTag("settings_clear_credentials_button")
                            ) {
                                Text("Clear All")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun VaultStatusBadge(label: String, configured: Boolean) {
    Surface(
        color = if (configured) EmeraldLive.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (configured) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(13.dp))
            }
            Text(
                text = "$label: ${if (configured) "Set" else "None"}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (configured) EmeraldLive else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
