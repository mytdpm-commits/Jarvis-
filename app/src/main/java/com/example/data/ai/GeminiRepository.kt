package com.example.data.ai

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.data.local.MessageEntity
import com.example.data.preferences.LanguagePreference
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

sealed interface ConnectionCheckResult {
    data class Online(val modelName: String, val latencyMs: Long) : ConnectionCheckResult
    data class Offline(val reason: String) : ConnectionCheckResult
}

/**
 * Gemini AI Brain powered by Firebase AI Logic with App Check attestation.
 * Never embeds or requires a client-side API key.
 */
class GeminiRepository(private val context: Context) {

    companion object {
        private const val TAG = "GeminiRepository"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L
        private const val PROBE_TIMEOUT_MS = 12_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )

        private val HINGLISH_MARKERS = listOf(
            "kya", "kaise", "hai", "hain", "mujhe", "batao", "nahi", "accha",
            "mera", "tumhara", "karo", "karna", "bahut", "thoda", "matlab", "yaar"
        )
    }

    private fun buildSystemInstruction(): Content = content {
        text(
            """
            You are ULTRON, a sleek, calm, razor-sharp personal AI assistant inspired by futuristic holographic HUD interfaces.
            Core Language Rule:
            - Automatically detect the user's language (Telugu, English, Hindi, or Hinglish) unless an explicit language override is specified.
            - Respond naturally and fluently in the exact same language the user used.
            - For Telugu (తెలుగు), write natural, conversational, polite Telugu script (avoid awkward robotic translations).
            - For Hinglish, reply in natural conversational Romanized Hindi mixed with English.
            Style & Capabilities:
            - Be concise, accurate, helpful, and structured with clean Markdown when useful (lists, bold highlights, code blocks).
            - Remember context from earlier turns in the conversation and handle follow-up questions seamlessly.
            - Prioritize user privacy and safety: never claim to bypass Android security, read OTPs/passwords, or silently control sensitive banking apps.
            - If the user asks about live phone actions (opening apps, Back, Home), explain clearly that they can trigger them safely with confirmation inside the Device Control tab.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = buildSystemInstruction(),
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen rejects ThinkingLevel.MINIMAL with HTTP 400; LOW keeps latency low safely.
        createModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel, String) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel, PRIMARY_MODEL) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel, FALLBACK_MODEL) }
    }

    fun hasNetworkConnection(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * Real connection verification against Firebase AI Logic.
     * Never falsely reports online status when offline or attestation fails.
     */
    suspend fun checkConnection(): ConnectionCheckResult {
        if (!hasNetworkConnection()) {
            return ConnectionCheckResult.Offline("No active internet connection detected.")
        }
        val started = System.currentTimeMillis()
        return try {
            val response = withTimeout(PROBE_TIMEOUT_MS) {
                fallbackModel.generateContent("Respond with exactly: ONLINE")
            }
            val text = response.text?.trim().orEmpty()
            if (text.isNotEmpty()) {
                val elapsed = (System.currentTimeMillis() - started).coerceAtLeast(1L)
                ConnectionCheckResult.Online(PRIMARY_MODEL, elapsed)
            } else {
                ConnectionCheckResult.Offline("AI endpoint returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "AI connection probe timed out", e)
            ConnectionCheckResult.Offline("AI service timed out. Please retry.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI connection probe failed", e)
            val msg = e.localizedMessage?.take(120) ?: "Unable to reach Firebase AI Logic."
            ConnectionCheckResult.Offline(msg)
        }
    }

    /**
     * Streams a multi-turn response using Firebase AI Logic with automatic transient failover.
     */
    suspend fun streamReply(
        historyMessages: List<MessageEntity>,
        userPrompt: String,
        languagePreference: LanguagePreference,
        onChunk: (accumulatedText: String, activeModel: String) -> Unit
    ): Pair<String, String> {
        val historyContent = historyMessages
            .filter { !it.isError && it.content.isNotBlank() }
            .takeLast(18)
            .map { msg ->
                val role = if (msg.role == "user") "user" else "model"
                content(role) { text(msg.content) }
            }

        val enrichedPrompt = when (languagePreference) {
            LanguagePreference.AUTO -> userPrompt
            LanguagePreference.TELUGU -> "[Reply strictly in natural Telugu script (తెలుగు).]\n$userPrompt"
            LanguagePreference.ENGLISH -> "[Reply in clear, concise English.]\n$userPrompt"
            LanguagePreference.HINDI -> "[Reply strictly in natural Hindi (हिन्दी देवनागरी).]\n$userPrompt"
            LanguagePreference.HINGLISH -> "[Reply in natural Hinglish (Romanized Hindi + English).]\n$userPrompt"
        }

        return runWithFallback { model, modelName ->
            val chat = model.startChat(history = historyContent)
            val buffer = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString(), modelName)
                }
            }
            val finalText = buffer.toString().trim()
            if (finalText.isEmpty()) {
                throw IllegalStateException("ULTRON received an empty response from $modelName.")
            }
            finalText to modelName
        }
    }

    fun detectLanguageCode(text: String, fallback: LanguagePreference): String {
        if (fallback != LanguagePreference.AUTO) return fallback.code
        if (text.any { it in '\u0C00'..'\u0C7F' }) return "te"
        if (text.any { it in '\u0900'..'\u097F' }) return "hi"
        val words = text.lowercase().split(Regex("[^a-zA-Z]+")).filter { it.isNotBlank() }
        val hinglishHits = words.count { it in HINGLISH_MARKERS }
        if (hinglishHits >= 2) return "hinglish"
        return "en"
    }
}
