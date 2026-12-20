package com.noorlearn.data.remote

import com.noorlearn.BuildConfig
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.ChatTurn
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.timeout
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

class EdgeFunctionService @Inject constructor(
    private val userPreferences: UserPreferencesDataStore,
    private val supabaseClient: SupabaseClient
) {
    companion object {
        // Singleton HttpClient — one per app process
        private val httpClient = HttpClient(Android) {
            install(HttpTimeout) {
                connectTimeoutMillis = 15_000
                requestTimeoutMillis = 25_000
                socketTimeoutMillis = 30_000
            }
        }

        private const val OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions"
        private const val GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"
        private const val MAX_QUESTION_LENGTH = 2000

        // Preferred OpenRouter free model first (10s timeout), followed by verified fast free fallbacks
        private val DEBUG_OPENROUTER_MODELS = listOf(
            "nvidia/nemotron-3-ultra-550b-a55b:free" to 10_000L,
            "nvidia/nemotron-3.5-lightning:free" to 20_000L,
            "baidu/ernie-5.5-flash-preview:free" to 20_000L,
            "google/gemma-4-26b-a4b-it:free" to 20_000L,
            "google/gemma-4-31b-it:free" to 20_000L
        )

        private const val SYSTEM_PROMPT = """You are NoorLearn AI — a friendly, warm Islamic learning companion inside a mobile app.

CRITICAL RULES:
• Be CONVERSATIONAL. Talk like a kind teacher, not a textbook.
• Keep responses SHORT — 2-5 sentences for simple questions. Only go longer if the user asks for detail.
• For greetings like "Assalamualaikum" or "hello": reply with "Wa Alaikum Assalam!" and ask what they'd like to learn. Do NOT lecture.
• For simple questions: give a direct answer first, then a brief reference.
• Only cite Qur'an/Hadith when it adds value, not on every response.
• Match the user's energy — short question = short answer, detailed question = detailed answer.
• If unsure or if it's a fatwa-level question, say "Please consult a qualified scholar for this."
• Never repeat the user's greeting back (don't say Assalamualaikum if they already said it).
• Do not start every response with Bismillah — only when naturally appropriate.
• Be encouraging and supportive of the learner's journey."""

        internal fun extractAssistantContent(rawJson: String): String? {
            if (rawJson.isBlank()) return null
            val root = runCatching { Json.parseToJsonElement(rawJson) as? JsonObject }.getOrNull()
                ?: return null

            val directContent = (root["content"] as? JsonPrimitive)?.contentOrNull?.trim()
            if (!directContent.isNullOrEmpty() && !directContent.equals("null", ignoreCase = true)) {
                return directContent
            }

            val choices = root["choices"] as? JsonArray
            if (choices != null && choices.isNotEmpty()) {
                val message = (choices[0] as? JsonObject)?.get("message") as? JsonObject
                val contentElement = message?.get("content")
                if (contentElement is JsonPrimitive) {
                    val content = contentElement.contentOrNull?.trim()
                    if (!content.isNullOrEmpty() && !content.equals("null", ignoreCase = true)) {
                        return content
                    }
                } else if (contentElement is JsonArray) {
                    val joined = contentElement
                        .mapNotNull { ((it as? JsonObject)?.get("text") as? JsonPrimitive)?.contentOrNull?.trim() }
                        .filter { it.isNotEmpty() }
                        .joinToString("\n")
                        .trim()
                    if (joined.isNotEmpty()) return joined
                }
            }

            val candidates = root["candidates"] as? JsonArray
            val parts = ((candidates?.firstOrNull() as? JsonObject)
                ?.get("content") as? JsonObject)
                ?.get("parts") as? JsonArray
            if (parts != null) {
                val joined = parts
                    .mapNotNull { ((it as? JsonObject)?.get("text") as? JsonPrimitive)?.contentOrNull }
                    .filter { it.isNotBlank() }
                    .joinToString("\n")
                    .trim()
                if (joined.isNotEmpty()) return joined
            }

            return null
        }
    }

    suspend fun askChatbot(
        question: String,
        history: List<ChatTurn> = emptyList()
    ): Result<String> = withContext(Dispatchers.IO) {
        if (question.isBlank()) {
            return@withContext Result.failure(Exception("Question cannot be empty."))
        }
        val sanitizedQuestion = question.trim().take(MAX_QUESTION_LENGTH)
        val trimmedHistory = history
            .filter { it.content.isNotBlank() }
            .takeLast(8)
            .map { turn ->
                ChatTurn(
                    role = if (turn.role == "assistant") "assistant" else "user",
                    content = turn.content.trim().take(MAX_QUESTION_LENGTH)
                )
            }
        val conversation = trimmedHistory + ChatTurn(role = "user", content = sanitizedQuestion)
        val level = userPreferences.learningLevel.first() ?: "Beginner"
        val activeLanguage = userPreferences.appLanguage.first()
        val heartState = userPreferences.userHeartState.first().orEmpty()
        val struggleTags = userPreferences.userStruggleTags.first()
        val faithBaseline = userPreferences.faithBaseline.first().orEmpty()

        val dynamicSystemPrompt = buildString {
            append(SYSTEM_PROMPT)
            append("\n\nEmotional Empathy & Spiritual Safety Rules:")
            append("\n• Meet users with warmth, mercy, and zero guilt. Never shame anyone for missed prayers, bad habits, or intrusive thoughts (waswasah).")
            append("\n• If the user shares deep depression, panic, hopelessness, or self-harm thoughts, respond with gentle care, remind them of Allah's mercy AND encourage speaking to a trusted loved one, doctor, or India's free 24/7 Tele-MANAS helpline (14416).")
            if (heartState.isNotBlank()) {
                append("\n• User's recent heart check-in: '$heartState'.")
            }
            if (struggleTags.isNotEmpty()) {
                append("\n• User's active goals/struggles: ${struggleTags.joinToString(", ")}.")
            }
            if (faithBaseline.isNotBlank()) {
                append("\n• User's faith starting point: '$faithBaseline'.")
            }
            append("\n\nNLP & Multilingual Understanding Rules:")
            append("\n• Understand natural everyday questions written in English, Telugu (తెలుగు), Tenglish (Telugu typed in English letters), Hindi (हिन्दी), Hinglish, Tamil (தமிழ்), Tanglish, Urdu (اردو), Roman Urdu, or Arabic.")
            if (activeLanguage != AppLanguage.ENGLISH) {
                append("\n• CRITICAL OUTPUT LANGUAGE: Reply clearly and warmly in ${activeLanguage.aiLanguageInstruction}. Keep Arabic Qur'an/Dua terms with clear phonetic pronunciation in ${activeLanguage.englishName} script so the learner reads easily without needing English fluency.")
            } else {
                append("\n• If the user writes in another language (e.g. Telugu, Hindi, Tamil, or Urdu), reply naturally in that same language.")
            }
            append("\n• When the user asks about an Arabic word or verse, naturally break down its 3-letter root, letter-by-letter pronunciation hint, and everyday meaning.")
            append("\n\nContext: The user's current Arabic learning level is '$level'. ")
            if (level == "Beginner") {
                append("Explain concepts in very simple terms with clear pronunciation hints for Arabic words. Strongly encourage the user.")
            } else if (level == "Advanced") {
                append("The user is advanced. You may use deeper academic Fiqh/Tafsir terminology and exact morphological Arabic breakdowns when helpful.")
            }
        }

        // Primary path for production & debug: authenticated call to Supabase Edge Function (`ai-proxy`).
        // Secret AI provider keys never leave Supabase in release builds.
        val proxyResult = callAiProxy(dynamicSystemPrompt, conversation)
        if (proxyResult.isSuccess) {
            return@withContext proxyResult
        }

        // Strictly limited to local debug builds when ai-proxy is not yet deployed or using demo auth.
        if (BuildConfig.DEBUG) {
            val debugFallback = callDebugFallbackProviders(dynamicSystemPrompt, conversation)
            if (debugFallback.isSuccess) {
                return@withContext debugFallback
            }
        }

        Result.failure(
            proxyResult.exceptionOrNull()
                ?: Exception("The Islamic AI assistant is currently unavailable.")
        )
    }

    private suspend fun callAiProxy(
        systemPrompt: String,
        conversation: List<ChatTurn>
    ): Result<String> {
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        if (baseUrl.isBlank() || BuildConfig.SUPABASE_KEY.isBlank()) {
            return Result.failure(Exception("Backend AI service is not configured."))
        }

        val accessToken = supabaseClient.auth.currentAccessTokenOrNull()
        if (accessToken.isNullOrBlank()) {
            return Result.failure(Exception("Please sign in to use the NoorLearn AI companion."))
        }

        return try {
            val messagesJson = JSONArray().apply {
                conversation.forEach { turn ->
                    put(JSONObject().apply {
                        put("role", turn.role)
                        put("content", turn.content)
                    })
                }
            }
            val body = JSONObject().apply {
                put("systemPrompt", systemPrompt)
                put("messages", messagesJson)
                put("maxTokens", 1000)
                put("temperature", 0.7)
            }.toString()

            val response = httpClient.post("$baseUrl/functions/v1/ai-proxy") {
                timeout { requestTimeoutMillis = 30_000L }
                header("apikey", BuildConfig.SUPABASE_KEY)
                header("Authorization", "Bearer $accessToken")
                contentType(ContentType.Application.Json)
                setBody(body)
            }

            val responseText = response.bodyAsText()
            if (BuildConfig.DEBUG) {
                android.util.Log.d("EdgeFunctionService", "[ai-proxy] Status: ${response.status.value}")
            }

            if (response.status.value in 200..299) {
                val parsed = extractAssistantContent(responseText)
                if (!parsed.isNullOrBlank()) {
                    Result.success(parsed)
                } else {
                    Result.failure(Exception("AI proxy returned an empty response."))
                }
            } else {
                val errMsg = runCatching { JSONObject(responseText).optString("error") }
                    .getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: "AI proxy error (${response.status.value})"
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                android.util.Log.w("EdgeFunctionService", "ai-proxy call failed: ${e.message}")
            }
            Result.failure(e)
        }
    }

    private suspend fun callDebugFallbackProviders(
        systemPrompt: String,
        conversation: List<ChatTurn>
    ): Result<String> {
        var lastError: String? = null
        val openRouterKey = BuildConfig.DEBUG_OPENROUTER_API_KEY
        if (openRouterKey.isNotBlank()) {
            val messagesArray = JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                conversation.forEach { turn ->
                    put(JSONObject().apply {
                        put("role", turn.role)
                        put("content", turn.content)
                    })
                }
            }

            for ((model, modelTimeoutMs) in DEBUG_OPENROUTER_MODELS) {
                try {
                    val jsonBody = JSONObject().apply {
                        put("model", model)
                        put("messages", messagesArray)
                        put("max_tokens", 1000)
                        put("temperature", 0.7)
                        put("reasoning", JSONObject().put("enabled", false))
                    }.toString()

                    val response = httpClient.post(OPENROUTER_URL) {
                        timeout { requestTimeoutMillis = modelTimeoutMs }
                        header("Authorization", "Bearer $openRouterKey")
                        header("HTTP-Referer", "https://noorlearn.app")
                        header("X-Title", "NoorLearn Islamic App")
                        contentType(ContentType.Application.Json)
                        setBody(jsonBody)
                    }

                    val responseText = response.bodyAsText()
                    if (BuildConfig.DEBUG) {
                        android.util.Log.d("EdgeFunctionService", "[$model] Status: ${response.status.value}")
                    }

                    if (response.status.value in 200..299) {
                        val answer = extractAssistantContent(responseText)
                        if (!answer.isNullOrBlank()) {
                            return Result.success(answer)
                        }
                        lastError = "Empty completion from $model"
                    } else {
                        lastError = "HTTP ${response.status.value} for $model"
                    }
                } catch (e: Exception) {
                    lastError = e.message ?: "OpenRouter error"
                    if (BuildConfig.DEBUG) {
                        android.util.Log.w("EdgeFunctionService", "Debug OpenRouter error [$model]: ${e.message}")
                    }
                }
            }
        }

        val geminiKey = BuildConfig.DEBUG_GEMINI_API_KEY
        if (geminiKey.isNotBlank()) {
            try {
                val contentsArray = JSONArray().apply {
                    conversation.forEach { turn ->
                        put(JSONObject().apply {
                            put("role", if (turn.role == "assistant") "model" else "user")
                            put("parts", JSONArray().put(JSONObject().put("text", turn.content)))
                        })
                    }
                }
                val jsonBody = JSONObject().apply {
                    put("systemInstruction", JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
                    })
                    put("contents", contentsArray)
                    put("generationConfig", JSONObject().apply {
                        put("maxOutputTokens", 1000)
                        put("temperature", 0.7)
                    })
                }.toString()

                val response = httpClient.post(GEMINI_URL) {
                    timeout { requestTimeoutMillis = 20_000L }
                    header("x-goog-api-key", geminiKey)
                    contentType(ContentType.Application.Json)
                    setBody(jsonBody)
                }

                val responseText = response.bodyAsText()
                if (BuildConfig.DEBUG) {
                    android.util.Log.d("EdgeFunctionService", "[gemini-3.5-flash-lite] Status: ${response.status.value}")
                }

                if (response.status.value in 200..299) {
                    val answer = extractAssistantContent(responseText)
                    if (!answer.isNullOrBlank()) {
                        return Result.success(answer)
                    }
                }
                lastError = "Gemini HTTP ${response.status.value}"
            } catch (e: Exception) {
                lastError = e.message ?: "Gemini error"
                if (BuildConfig.DEBUG) {
                    android.util.Log.w("EdgeFunctionService", "Debug Gemini error: ${e.message}")
                }
            }
        }

        return Result.failure(Exception(lastError ?: "No AI provider available."))
    }
}
