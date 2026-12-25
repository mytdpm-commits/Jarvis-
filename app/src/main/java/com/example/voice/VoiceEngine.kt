package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class VoiceOption(
    val id: String,
    val displayName: String,
    val languageTag: String,
    val localeLabel: String,
    val isFemaleLikely: Boolean,
    val isTelugu: Boolean,
    val isHindi: Boolean,
    val isEnglish: Boolean,
    val isNetworkRequired: Boolean
)

/**
 * Manages on-device Speech-to-Text and Text-to-Speech cleanly on the main thread.
 * Provides real-time RMS audio levels for the ULTRON Orb waveform animation.
 */
class VoiceEngine(private val context: Context) {

    companion object {
        private const val TAG = "VoiceEngine"
        private val FEMALE_HINTS = listOf(
            "female", "woman", "sfg", "tpd", "tpf", "iol", "iog", "siri",
            "tef", "hif", "enf", "kanya", "lekha", "veena", "aria", "jenny",
            "zira", "samantha", "nicole", "linda", "priya", "neha", "ananya",
            "shruti", "mohan_f", "cma", "gbg", "gbd", "enc", "tpc", "ind-f"
        )
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var availableNativeVoices: Map<String, Voice> = emptyMap()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError: StateFlow<String?> = _voiceError.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<VoiceOption>>(emptyList())
    val availableVoices: StateFlow<List<VoiceOption>> = _availableVoices.asStateFlow()

    private val _isTtsReady = MutableStateFlow(false)
    val isTtsReady: StateFlow<Boolean> = _isTtsReady.asStateFlow()

    val isSpeechRecognitionAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    _isTtsReady.value = true
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                            _audioLevel.value = 0.65f
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                            _audioLevel.value = 0f
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                            _audioLevel.value = 0f
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _isSpeaking.value = false
                            _audioLevel.value = 0f
                        }
                    })
                    refreshVoices()
                } else {
                    Log.w(TAG, "TextToSpeech init returned status $status")
                    _isTtsReady.value = false
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize TextToSpeech", e)
            _isTtsReady.value = false
        }
    }

    fun refreshVoices() {
        val engine = tts ?: return
        if (!ttsReady) return
        try {
            val voices = engine.voices.orEmpty()
            availableNativeVoices = voices.associateBy { it.name }
            val mapped = voices
                .filter { v ->
                    val lang = v.locale.language.lowercase()
                    lang in listOf("te", "en", "hi")
                }
                .sortedWith(
                    compareByDescending<Voice> { it.locale.language.equals("te", ignoreCase = true) }
                        .thenByDescending { it.locale.country.equals("IN", ignoreCase = true) }
                        .thenBy { it.isNetworkConnectionRequired }
                        .thenBy { it.name }
                )
                .map { voice ->
                    val lowerName = voice.name.lowercase()
                    val langCode = voice.locale.language.lowercase()
                    val isFemale = FEMALE_HINTS.any { it in lowerName }
                    val localeLabel = voice.locale.displayName.ifBlank { voice.locale.toLanguageTag() }
                    val cleanName = buildFriendlyVoiceName(voice, isFemale)
                    VoiceOption(
                        id = voice.name,
                        displayName = cleanName,
                        languageTag = voice.locale.toLanguageTag(),
                        localeLabel = localeLabel,
                        isFemaleLikely = isFemale,
                        isTelugu = langCode == "te",
                        isHindi = langCode == "hi",
                        isEnglish = langCode == "en",
                        isNetworkRequired = voice.isNetworkConnectionRequired
                    )
                }
            _availableVoices.value = mapped
        } catch (e: Exception) {
            Log.e(TAG, "Error listing TTS voices", e)
        }
    }

    private fun buildFriendlyVoiceName(voice: Voice, isFemale: Boolean): String {
        val langTitle = when (voice.locale.language.lowercase()) {
            "te" -> "Telugu"
            "hi" -> "Hindi"
            "en" -> if (voice.locale.country.equals("IN", true)) "English (India)" else "English (${voice.locale.country.ifBlank { "Global" }})"
            else -> voice.locale.displayLanguage
        }
        val tag = voice.name.substringAfterLast('-').uppercase().take(6)
        val style = if (isFemale) "Voice F" else "Voice"
        val mode = if (voice.isNetworkConnectionRequired) "HD" else "Local"
        return "$langTitle • $style $tag ($mode)"
    }

    fun startListening(
        bcp47Locale: String,
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit = {}
    ) {
        mainHandler.post {
            stopSpeaking()
            _voiceError.value = null
            _partialTranscript.value = ""

            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                val msg = "Speech recognition service is not available on this device."
                _voiceError.value = msg
                onError(msg)
                return@post
            }

            try {
                speechRecognizer?.destroy()
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            _isListening.value = true
                            _audioLevel.value = 0.15f
                        }

                        override fun onBeginningOfSpeech() {
                            _isListening.value = true
                        }

                        override fun onRmsChanged(rmsdB: Float) {
                            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                            _audioLevel.value = normalized
                        }

                        override fun onBufferReceived(buffer: ByteArray?) = Unit

                        override fun onEndOfSpeech() {
                            _isListening.value = false
                            _audioLevel.value = 0f
                        }

                        override fun onError(error: Int) {
                            _isListening.value = false
                            _audioLevel.value = 0f
                            val message = when (error) {
                                SpeechRecognizer.ERROR_AUDIO -> "Audio capture error. Check your microphone."
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                                    "Voice network timeout. Try again."
                                SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Tap the Orb and speak again."
                                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out."
                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Wait a moment."
                                else -> "Voice input error ($error)."
                            }
                            _voiceError.value = message
                            onError(message)
                        }

                        override fun onResults(results: Bundle?) {
                            _isListening.value = false
                            _audioLevel.value = 0f
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val spoken = matches?.firstOrNull()?.trim().orEmpty()
                            _partialTranscript.value = spoken
                            if (spoken.isNotEmpty()) {
                                onFinalResult(spoken)
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val partial = matches?.firstOrNull()?.trim().orEmpty()
                            if (partial.isNotEmpty()) {
                                _partialTranscript.value = partial
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) = Unit
                    })
                }

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, bcp47Locale)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, bcp47Locale)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
                speechRecognizer?.startListening(intent)
                _isListening.value = true
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start listening", e)
                _isListening.value = false
                val msg = e.localizedMessage ?: "Could not start microphone."
                _voiceError.value = msg
                onError(msg)
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
                speechRecognizer?.cancel()
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping recognizer", e)
            }
            _isListening.value = false
            _audioLevel.value = 0f
        }
    }

    fun speak(
        rawText: String,
        languageCode: String,
        selectedVoiceId: String,
        speechRate: Float,
        speechVolume: Float
    ) {
        val engine = tts ?: return
        if (!ttsReady) return

        val cleanText = rawText
            .replace(Regex("```[\\s\\S]*?```"), "Code block omitted.")
            .replace(Regex("[*_#`>]+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleanText.isEmpty()) return

        mainHandler.post {
            try {
                val chosenVoice = selectedVoiceId.takeIf { it.isNotBlank() }?.let { availableNativeVoices[it] }
                if (chosenVoice != null && (languageCode == "auto" || chosenVoice.locale.language.equals(languageCode, true))) {
                    engine.voice = chosenVoice
                } else {
                    val targetLocale = when (languageCode) {
                        "te" -> Locale.forLanguageTag("te-IN")
                        "hi" -> Locale.forLanguageTag("hi-IN")
                        else -> Locale.forLanguageTag("en-IN")
                    }
                    val matchingVoice = availableNativeVoices.values.firstOrNull {
                        it.locale.language.equals(targetLocale.language, true)
                    }
                    if (matchingVoice != null) {
                        engine.voice = matchingVoice
                    } else {
                        engine.language = targetLocale
                    }
                }
                engine.setSpeechRate(speechRate.coerceIn(0.6f, 1.8f))
                engine.setPitch(1.02f)

                val params = Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, speechVolume.coerceIn(0.1f, 1.0f))
                }
                val utteranceId = UUID.randomUUID().toString()
                engine.speak(cleanText.take(2400), TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to speak response", e)
                _isSpeaking.value = false
            }
        }
    }

    fun stopSpeaking() {
        mainHandler.post {
            try {
                tts?.stop()
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping TTS", e)
            }
            _isSpeaking.value = false
            _audioLevel.value = 0f
        }
    }

    fun clearError() {
        _voiceError.value = null
    }

    fun release() {
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
                speechRecognizer = null
            } catch (_: Exception) {
            }
            try {
                tts?.stop()
                tts?.shutdown()
                tts = null
            } catch (_: Exception) {
            }
        }
    }
}
