package com.example.data.ai

import com.example.data.model.AiMoodPick
import com.example.data.model.AiProviderMode
import com.example.data.model.Movie
import com.example.data.security.KeystoreVault
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed interface AiResult<out T> {
    data class Success<T>(val data: T, val providerUsed: String) : AiResult<T>
    data class Failure(val reason: String, val requiresSetup: Boolean = false) : AiResult<Nothing>
}

data class ParsedSmartFilter(
    val label: String,
    val genre: String,
    val language: String,
    val minRating: Double,
    val maxRuntime: Int
)

interface CineNexusAiEngine {
    suspend fun chatAboutCinema(
        prompt: String,
        catalog: List<Movie>,
        mode: AiProviderMode
    ): AiResult<String>

    suspend fun recommendByMood(
        mood: String,
        preferredLanguage: String,
        maxRuntimeMinutes: Int,
        catalog: List<Movie>,
        mode: AiProviderMode
    ): AiResult<List<AiMoodPick>>

    suspend fun draftReview(
        movie: Movie,
        rating: Int,
        notes: String,
        mode: AiProviderMode
    ): AiResult<String>

    suspend fun summarizeConsensus(
        movie: Movie,
        reviewTexts: List<String>,
        mode: AiProviderMode
    ): AiResult<String>

    suspend fun generateStoryLab(
        movie: Movie,
        labMode: String, // "themes", "what_if", "reel"
        mode: AiProviderMode
    ): AiResult<String>

    suspend fun parseSmartSearch(
        query: String,
        mode: AiProviderMode
    ): AiResult<ParsedSmartFilter>
}

class AiRepository(private val vault: KeystoreVault) : CineNexusAiEngine {

    private val primaryFirebaseModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackFirebaseModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private suspend fun invokeTextPrompt(
        systemPrompt: String,
        userPrompt: String,
        mode: AiProviderMode
    ): AiResult<String> {
        return when (mode) {
            AiProviderMode.FIREBASE -> invokeFirebaseAi("$systemPrompt\n\n$userPrompt")
            AiProviderMode.GEMINI_KEY -> {
                val key = vault.getUserGeminiKey()
                if (key.isBlank()) {
                    AiResult.Failure(
                        "No user Gemini API key saved. Enter your key in Settings or switch to Built-in Gemini (Firebase).",
                        requiresSetup = true
                    )
                } else {
                    invokeUserGeminiKey(key, systemPrompt, userPrompt)
                }
            }
            AiProviderMode.GROQ_KEY -> {
                val key = vault.getUserGroqKey()
                if (key.isBlank()) {
                    AiResult.Failure(
                        "No user Groq API key saved. Enter your key in Settings or switch to Built-in Gemini (Firebase).",
                        requiresSetup = true
                    )
                } else {
                    invokeUserGroqKey(key, systemPrompt, userPrompt)
                }
            }
        }
    }

    private suspend fun invokeFirebaseAi(fullPrompt: String): AiResult<String> {
        return try {
            val response = withTimeout(25_000L) {
                primaryFirebaseModel.generateContent(content { text(fullPrompt) })
            }
            val text = response.text?.trim()
            if (!text.isNullOrBlank()) {
                AiResult.Success(text, "Gemini (Firebase AI Logic)")
            } else {
                invokeFirebaseFallback(fullPrompt)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            invokeFirebaseFallback(fullPrompt)
        }
    }

    private suspend fun invokeFirebaseFallback(fullPrompt: String): AiResult<String> {
        return try {
            val response = withTimeout(35_000L) {
                fallbackFirebaseModel.generateContent(content { text(fullPrompt) })
            }
            val text = response.text?.trim()
            if (!text.isNullOrBlank()) {
                AiResult.Success(text, "Gemini Flash-Lite (Firebase AI Logic)")
            } else {
                AiResult.Failure("AI service returned an empty response. Please check your connection and try again.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AiResult.Failure("AI service unavailable (${e.localizedMessage ?: "network error"}). Check your network connection or provider setup in Settings.")
        }
    }

    private suspend fun invokeUserGeminiKey(apiKey: String, systemPrompt: String, userPrompt: String): AiResult<String> =
        withContext(Dispatchers.IO) {
            try {
                val bodyJson = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().put("text", "$systemPrompt\n\n$userPrompt"))
                            })
                        })
                    })
                }
                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                    .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                httpClient.newCall(request).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext AiResult.Failure("User Gemini API error (${resp.code}). Verify your key in Settings.")
                    }
                    val root = JSONObject(raw)
                    val text = root.optJSONArray("candidates")
                        ?.optJSONObject(0)
                        ?.optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?.optJSONObject(0)
                        ?.optString("text")
                        ?.trim()
                    if (text.isNullOrBlank()) {
                        AiResult.Failure("Gemini API returned no text.")
                    } else {
                        AiResult.Success(text, "User Gemini API Key")
                    }
                }
            } catch (e: Exception) {
                AiResult.Failure("Could not reach Gemini API: ${e.localizedMessage ?: "network error"}")
            }
        }

    private suspend fun invokeUserGroqKey(apiKey: String, systemPrompt: String, userPrompt: String): AiResult<String> =
        withContext(Dispatchers.IO) {
            try {
                val bodyJson = JSONObject().apply {
                    put("model", "llama-3.3-70b-versatile")
                    put("messages", JSONArray().apply {
                        put(JSONObject().put("role", "system").put("content", systemPrompt))
                        put(JSONObject().put("role", "user").put("content", userPrompt))
                    })
                }
                val request = Request.Builder()
                    .url("https://api.groq.com/openai/v1/chat/completions")
                    .header("Authorization", "Bearer $apiKey")
                    .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                httpClient.newCall(request).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext AiResult.Failure("Groq API error (${resp.code}). Verify your key in Settings.")
                    }
                    val root = JSONObject(raw)
                    val text = root.optJSONArray("choices")
                        ?.optJSONObject(0)
                        ?.optJSONObject("message")
                        ?.optString("content")
                        ?.trim()
                    if (text.isNullOrBlank()) {
                        AiResult.Failure("Groq API returned no text.")
                    } else {
                        AiResult.Success(text, "User Groq API Key")
                    }
                }
            } catch (e: Exception) {
                AiResult.Failure("Could not reach Groq API: ${e.localizedMessage ?: "network error"}")
            }
        }

    private fun catalogSummary(catalog: List<Movie>): String {
        return catalog.joinToString("\n") { m ->
            "- id=${m.id} | ${m.title} (${m.year}, ${m.language}, ${m.runtime}, Genres: ${m.genres.joinToString("/")}, Dir: ${m.directorName}, Rating: ${"%.1f".format(m.effectiveRating())})"
        }
    }

    override suspend fun chatAboutCinema(prompt: String, catalog: List<Movie>, mode: AiProviderMode): AiResult<String> {
        val system = """
            You are CineNexus AI, an editorial film critic and cinema encyclopedia inside the CineNexus Android app.
            Be insightful, spoiler-aware, concise (under 180 words), and mention relevant titles from the CineNexus catalog below when appropriate.
            Catalog:
            ${catalogSummary(catalog)}
        """.trimIndent()
        return invokeTextPrompt(system, prompt, mode)
    }

    override suspend fun recommendByMood(
        mood: String,
        preferredLanguage: String,
        maxRuntimeMinutes: Int,
        catalog: List<Movie>,
        mode: AiProviderMode
    ): AiResult<List<AiMoodPick>> {
        val system = """
            You are a movie recommendation engine for CineNexus.
            Select 4 movies from the catalog below that best fit the user's mood and constraints.
            Respond ONLY with a valid JSON array of objects with keys: "movieId", "title", "reason" (max 18 words), "matchScore" (integer 75-99).
            No markdown fences or commentary outside JSON.
            Catalog:
            ${catalogSummary(catalog)}
        """.trimIndent()
        val user = "Mood: $mood. Language preference: $preferredLanguage. Max runtime: ${if (maxRuntimeMinutes > 0) "$maxRuntimeMinutes minutes" else "Any"}."
        return when (val res = invokeTextPrompt(system, user, mode)) {
            is AiResult.Failure -> res
            is AiResult.Success -> {
                val parsed = parseMoodPicksJson(res.data, catalog)
                if (parsed.isNotEmpty()) {
                    AiResult.Success(parsed, res.providerUsed)
                } else {
                    AiResult.Failure("AI response could not be parsed into recommendations. Please try again.")
                }
            }
        }
    }

    override suspend fun draftReview(movie: Movie, rating: Int, notes: String, mode: AiProviderMode): AiResult<String> {
        val system = "You are CineNexus Editorial Co-Writer. Write a crisp, vivid, spoiler-free movie review (70-110 words) matching the user's star rating and notes. Plain text only."
        val user = "Movie: ${movie.title} (${movie.year}, directed by ${movie.directorName}). User rating: $rating/10. User notes: ${notes.ifBlank { "Impressive direction, craft, and performances." }}"
        return invokeTextPrompt(system, user, mode)
    }

    override suspend fun summarizeConsensus(movie: Movie, reviewTexts: List<String>, mode: AiProviderMode): AiResult<String> {
        val system = "Summarize audience & critic consensus for a film in 2-3 punchy editorial sentences (under 75 words). No markdown bullets."
        val user = "Movie: ${movie.title} (${movie.year}). Synopsis: ${movie.synopsis}\nReviews:\n${reviewTexts.joinToString("\n- ")}"
        return invokeTextPrompt(system, user, mode)
    }

    override suspend fun generateStoryLab(movie: Movie, labMode: String, mode: AiProviderMode): AiResult<String> {
        val instruction = when (labMode) {
            "themes" -> "Analyze 3 core cinematic themes, visual motifs, and craft choices in this film (120-160 words)."
            "what_if" -> "Pitch a compelling spoiler-safe 'What If?' alternate premise twist for this film and how it transforms the dramatic stakes (110-150 words)."
            else -> "Write a punchy 60-second spoken cinema reel script introducing why movie lovers should watch this film (110-140 words)."
        }
        val system = "You are CineNexus Story Lab, an editorial cinema essayist. $instruction"
        val user = "Film: ${movie.title} (${movie.year}, ${movie.language}, Director: ${movie.directorName}). Genres: ${movie.genres.joinToString(", ")}. Synopsis: ${movie.synopsis}"
        return invokeTextPrompt(system, user, mode)
    }

    override suspend fun parseSmartSearch(query: String, mode: AiProviderMode): AiResult<ParsedSmartFilter> {
        val system = """
            Parse a natural-language movie search into filter fields.
            Respond ONLY with JSON object: {"label":"short 2-4 word title","genre":"All or one of Action,Drama,Sci-Fi,Thriller,Comedy,Crime,Adventure,Fantasy,Animation,Romance,Sports,Historical,Upcoming","language":"All or one of Telugu,Hindi,Tamil,Kannada,Malayalam,English,Korean,Japanese,French,Italian","minRating":0.0,"maxRuntime":0}.
            No markdown fences.
        """.trimIndent()
        return when (val res = invokeTextPrompt(system, query, mode)) {
            is AiResult.Failure -> res
            is AiResult.Success -> {
                try {
                    val clean = extractJsonObject(res.data)
                    val obj = JSONObject(clean)
                    AiResult.Success(
                        ParsedSmartFilter(
                            label = obj.optString("label", query.take(28)).ifBlank { query.take(28) },
                            genre = obj.optString("genre", "All").ifBlank { "All" },
                            language = obj.optString("language", "All").ifBlank { "All" },
                            minRating = obj.optDouble("minRating", 0.0).coerceIn(0.0, 10.0),
                            maxRuntime = obj.optInt("maxRuntime", 0).coerceIn(0, 400)
                        ),
                        res.providerUsed
                    )
                } catch (_: Exception) {
                    AiResult.Failure("Could not parse AI smart filter criteria. Try simpler phrasing.")
                }
            }
        }
    }

    private fun parseMoodPicksJson(raw: String, catalog: List<Movie>): List<AiMoodPick> {
        return runCatching {
            val start = raw.indexOf('[')
            val end = raw.lastIndexOf(']')
            if (start < 0 || end <= start) return emptyList()
            val arr = JSONArray(raw.substring(start, end + 1))
            val out = mutableListOf<AiMoodPick>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.optString("movieId")
                val title = obj.optString("title")
                val resolved = catalog.find { it.id == id }
                    ?: catalog.find { it.title.equals(title, ignoreCase = true) }
                if (resolved != null) {
                    out += AiMoodPick(
                        movieId = resolved.id,
                        title = resolved.title,
                        reason = obj.optString("reason", "Curated match for your mood."),
                        matchScore = obj.optInt("matchScore", 90).coerceIn(70, 99)
                    )
                }
            }
            out
        }.getOrDefault(emptyList())
    }

    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start >= 0 && end > start) raw.substring(start, end + 1) else raw
    }
}
