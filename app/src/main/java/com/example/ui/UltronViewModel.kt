package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.control.UltronAccessibilityService
import com.example.data.ai.ConnectionCheckResult
import com.example.data.local.ConversationEntity
import com.example.data.local.MessageEntity
import com.example.data.preferences.AnimationQuality
import com.example.data.preferences.LanguagePreference
import com.example.data.preferences.UltronSettings
import com.example.security.KeystoreHelper
import com.example.security.KeystoreStatus
import com.example.ui.model.AppRoute
import com.example.ui.model.ConnectionUiState
import com.example.ui.model.OrbState
import com.example.ui.model.StartupState
import com.example.ui.theme.AccentPreset
import com.example.voice.VoiceOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class UltronViewModel(private val container: AppContainer) : ViewModel() {

    companion object {
        private const val TAG = "UltronViewModel"
    }

    private val chatRepo = container.chatRepository
    private val settingsStore = container.settingsDataStore
    private val geminiRepo = container.geminiRepository
    val voiceEngine = container.voiceEngine

    private val _currentRoute = MutableStateFlow(AppRoute.HOME)
    val currentRoute: StateFlow<AppRoute> = _currentRoute.asStateFlow()

    private val _routeStack = MutableStateFlow<List<AppRoute>>(emptyList())

    private val _startupState = MutableStateFlow<StartupState>(StartupState.Initializing)
    val startupState: StateFlow<StartupState> = _startupState.asStateFlow()

    private val _connectionState = MutableStateFlow<ConnectionUiState>(ConnectionUiState.Checking)
    val connectionState: StateFlow<ConnectionUiState> = _connectionState.asStateFlow()

    private val _activeConversationId = MutableStateFlow<Long?>(null)
    val activeConversationId: StateFlow<Long?> = _activeConversationId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

    private val _streamingText = MutableStateFlow("")
    val streamingText: StateFlow<String> = _streamingText.asStateFlow()

    private val _lastAssistantMessage = MutableStateFlow(
        "I am online and ready. Tap the Orb or speak in Telugu, English, Hindi, or Hinglish."
    )
    val lastAssistantMessage: StateFlow<String> = _lastAssistantMessage.asStateFlow()

    private val _activeModelLabel = MutableStateFlow("gemini-4-hydrogen")
    val activeModelLabel: StateFlow<String> = _activeModelLabel.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    private val _keystoreStatus = MutableStateFlow(KeystoreHelper.runSelfCheck())
    val keystoreStatus: StateFlow<KeystoreStatus> = _keystoreStatus.asStateFlow()

    val settings: StateFlow<UltronSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UltronSettings())

    val conversations: StateFlow<List<ConversationEntity>> = _searchQuery
        .flatMapLatest { q -> chatRepo.observeConversations(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messages: StateFlow<List<MessageEntity>> = _activeConversationId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else chatRepo.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioLevel: StateFlow<Float> = voiceEngine.audioLevel
    val partialTranscript: StateFlow<String> = voiceEngine.partialTranscript
    val availableVoices: StateFlow<List<VoiceOption>> = voiceEngine.availableVoices
    val isTtsReady: StateFlow<Boolean> = voiceEngine.isTtsReady
    val voiceError: StateFlow<String?> = voiceEngine.voiceError
    val accessibilitySnapshot = UltronAccessibilityService.snapshot

    val orbState: StateFlow<OrbState> = combine(
        voiceEngine.isListening,
        _isThinking,
        voiceEngine.isSpeaking
    ) { listening, thinking, speaking ->
        when {
            listening -> OrbState.LISTENING
            thinking -> OrbState.THINKING
            speaking -> OrbState.SPEAKING
            else -> OrbState.IDLE
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OrbState.IDLE)

    private var generationJob: Job? = null

    init {
        runStartupSequence()
    }

    fun runStartupSequence() {
        viewModelScope.launch {
            _startupState.value = StartupState.Initializing
            _connectionState.value = ConnectionUiState.Checking
            delay(850L) // Brief hologram activation choreography
            when (val result = geminiRepo.checkConnection()) {
                is ConnectionCheckResult.Online -> {
                    _connectionState.value = ConnectionUiState.Online(result.modelName, result.latencyMs)
                    _activeModelLabel.value = result.modelName
                    _startupState.value = StartupState.Ready(
                        isOnline = true,
                        detail = "Gemini AI Logic verified • ${result.latencyMs}ms"
                    )
                    delay(1000L)
                    _startupState.value = StartupState.Dismissed
                }
                is ConnectionCheckResult.Offline -> {
                    _connectionState.value = ConnectionUiState.Offline(result.reason)
                    _startupState.value = StartupState.Ready(
                        isOnline = false,
                        detail = result.reason
                    )
                }
            }
        }
    }

    fun dismissStartupOverlay() {
        _startupState.value = StartupState.Dismissed
    }

    fun testConnection() {
        viewModelScope.launch {
            _connectionState.value = ConnectionUiState.Checking
            when (val result = geminiRepo.checkConnection()) {
                is ConnectionCheckResult.Online -> {
                    _connectionState.value = ConnectionUiState.Online(result.modelName, result.latencyMs)
                    _activeModelLabel.value = result.modelName
                    postToast("SYSTEM ONLINE • ${result.latencyMs}ms")
                }
                is ConnectionCheckResult.Offline -> {
                    _connectionState.value = ConnectionUiState.Offline(result.reason)
                    postToast("Offline: ${result.reason}")
                }
            }
        }
    }

    fun navigateTo(route: AppRoute) {
        val current = _currentRoute.value
        if (current == route) return
        if (route == AppRoute.HOME) {
            _routeStack.value = emptyList()
        } else {
            _routeStack.value = (_routeStack.value + current).takeLast(8)
        }
        _currentRoute.value = route
    }

    fun navigateBack(): Boolean {
        val stack = _routeStack.value
        return if (stack.isNotEmpty()) {
            _currentRoute.value = stack.last()
            _routeStack.value = stack.dropLast(1)
            true
        } else if (_currentRoute.value != AppRoute.HOME) {
            _currentRoute.value = AppRoute.HOME
            true
        } else {
            false
        }
    }

    fun startNewConversation() {
        generationJob?.cancel()
        _isThinking.value = false
        _streamingText.value = ""
        _activeConversationId.value = null
        _errorBanner.value = null
        voiceEngine.stopSpeaking()
        postToast("New session ready")
    }

    fun openConversation(conversationId: Long) {
        _activeConversationId.value = conversationId
        _errorBanner.value = null
        navigateTo(AppRoute.CHAT)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun sendPrompt(rawPrompt: String, fromVoice: Boolean = false) {
        val cleaned = stripWakePhrase(rawPrompt.trim())
        if (cleaned.isEmpty()) return

        generationJob?.cancel()
        voiceEngine.stopSpeaking()
        _errorBanner.value = null

        generationJob = viewModelScope.launch {
            val currentSettings = settings.value
            val detectedLang = geminiRepo.detectLanguageCode(cleaned, currentSettings.language)

            val conversationId = _activeConversationId.value ?: run {
                val newId = chatRepo.createConversation(cleaned, detectedLang)
                _activeConversationId.value = newId
                newId
            }

            val historySnapshot = chatRepo.getMessagesOnce(conversationId)
            chatRepo.appendMessage(
                conversationId = conversationId,
                role = "user",
                content = cleaned,
                languageTag = detectedLang
            )

            _isThinking.value = true
            _streamingText.value = ""

            try {
                val (replyText, modelUsed) = geminiRepo.streamReply(
                    historyMessages = historySnapshot,
                    userPrompt = cleaned,
                    languagePreference = currentSettings.language,
                    onChunk = { accumulated, activeModel ->
                        _streamingText.value = accumulated
                        _activeModelLabel.value = activeModel
                    }
                )
                _activeModelLabel.value = modelUsed
                _connectionState.value = ConnectionUiState.Online(modelUsed, 0L)
                val replyLang = geminiRepo.detectLanguageCode(replyText, currentSettings.language)

                chatRepo.appendMessage(
                    conversationId = conversationId,
                    role = "model",
                    content = replyText,
                    languageTag = replyLang
                )
                _lastAssistantMessage.value = replyText
                _streamingText.value = ""
                _isThinking.value = false

                if (currentSettings.autoSpeakReplies || fromVoice) {
                    voiceEngine.speak(
                        rawText = replyText,
                        languageCode = replyLang,
                        selectedVoiceId = currentSettings.selectedVoiceName,
                        speechRate = currentSettings.speechRate,
                        speechVolume = currentSettings.speechVolume
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini stream timed out", e)
                val msg = "Response timed out. Please check your connection and try again."
                handleAiError(conversationId, msg)
            } catch (e: CancellationException) {
                _isThinking.value = false
                _streamingText.value = ""
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini generation failed", e)
                val msg = e.localizedMessage?.take(220) ?: "AI connection failed. Please retry."
                _connectionState.value = ConnectionUiState.Offline(msg)
                handleAiError(conversationId, msg)
            }
        }
    }

    private suspend fun handleAiError(conversationId: Long, message: String) {
        _isThinking.value = false
        _streamingText.value = ""
        _errorBanner.value = message
        chatRepo.appendMessage(
            conversationId = conversationId,
            role = "model",
            content = "⚠️ $message",
            isError = true
        )
    }

    fun regenerateLastResponse() {
        val convId = _activeConversationId.value ?: return
        viewModelScope.launch {
            val all = chatRepo.getMessagesOnce(convId)
            val lastUser = all.lastOrNull { it.role == "user" } ?: return@launch
            val lastModel = all.lastOrNull { it.role == "model" }
            if (lastModel != null) {
                chatRepo.deleteMessage(lastModel.id, convId)
            }
            sendPrompt(lastUser.content)
        }
    }

    fun stopGenerationOrSpeech() {
        generationJob?.cancel()
        _isThinking.value = false
        _streamingText.value = ""
        voiceEngine.stopSpeaking()
        voiceEngine.stopListening()
    }

    fun startVoiceListening() {
        val locale = settings.value.language.bcp47
        voiceEngine.startListening(
            bcp47Locale = locale,
            onFinalResult = { spoken ->
                sendPrompt(spoken, fromVoice = true)
            },
            onError = { err ->
                _errorBanner.value = err
            }
        )
    }

    fun speakMessage(text: String, languageTag: String) {
        val s = settings.value
        val lang = if (languageTag == "auto") {
            geminiRepo.detectLanguageCode(text, s.language)
        } else languageTag
        voiceEngine.speak(
            rawText = text,
            languageCode = lang,
            selectedVoiceId = s.selectedVoiceName,
            speechRate = s.speechRate,
            speechVolume = s.speechVolume
        )
    }

    fun previewVoice(option: VoiceOption) {
        val s = settings.value
        val sample = when {
            option.isTelugu -> "నమస్కారం! నేను అల్ట్రాన్, మీ వ్యక్తిగత ఏఐ అసిస్టెంట్."
            option.isHindi -> "नमस्ते! मैं अल्ट्रॉन हूँ, आपका पर्सनल एआई असिस्टेंट।"
            else -> "Systems online. I am ULTRON, your personal holographic assistant."
        }
        val lang = when {
            option.isTelugu -> "te"
            option.isHindi -> "hi"
            else -> "en"
        }
        voiceEngine.speak(
            rawText = sample,
            languageCode = lang,
            selectedVoiceId = option.id,
            speechRate = s.speechRate,
            speechVolume = s.speechVolume
        )
    }

    fun clearCurrentConversation() {
        val id = _activeConversationId.value ?: return
        viewModelScope.launch {
            chatRepo.clearConversationMessages(id)
            _lastAssistantMessage.value = "Conversation cleared. Ready for your next command."
            postToast("Conversation cleared")
        }
    }

    fun renameConversation(id: Long, newTitle: String) {
        viewModelScope.launch {
            chatRepo.renameConversation(id, newTitle)
            postToast("Conversation renamed")
        }
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            chatRepo.deleteConversation(id)
            if (_activeConversationId.value == id) {
                _activeConversationId.value = null
            }
            postToast("Conversation deleted")
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            chatRepo.clearAllHistory()
            _activeConversationId.value = null
            _lastAssistantMessage.value = "All local chat history wiped."
            postToast("Local history cleared")
        }
    }

    fun clearCache(context: Context) {
        runCatching {
            context.cacheDir?.deleteRecursively()
        }
        postToast("App cache cleared")
    }

    // Settings updates
    fun setLanguage(language: LanguagePreference) = viewModelScope.launch { settingsStore.setLanguage(language) }
    fun setVoiceName(name: String) = viewModelScope.launch { settingsStore.setVoiceName(name) }
    fun setSpeechRate(rate: Float) = viewModelScope.launch { settingsStore.setSpeechRate(rate) }
    fun setSpeechVolume(volume: Float) = viewModelScope.launch { settingsStore.setSpeechVolume(volume) }
    fun setAutoSpeak(enabled: Boolean) = viewModelScope.launch { settingsStore.setAutoSpeak(enabled) }
    fun setWakePhrase(phrase: String) = viewModelScope.launch { settingsStore.setWakePhrase(phrase) }
    fun setAnimationQuality(quality: AnimationQuality) = viewModelScope.launch { settingsStore.setAnimationQuality(quality) }
    fun setAccentPreset(preset: AccentPreset) = viewModelScope.launch { settingsStore.setAccentPreset(preset) }
    fun setDeviceControlEnabled(enabled: Boolean) = viewModelScope.launch { settingsStore.setDeviceControlEnabled(enabled) }
    fun setConfirmSensitiveActions(enabled: Boolean) = viewModelScope.launch { settingsStore.setConfirmSensitiveActions(enabled) }

    fun refreshKeystoreStatus() {
        _keystoreStatus.value = KeystoreHelper.runSelfCheck()
    }

    fun clearError() {
        _errorBanner.value = null
        voiceEngine.clearError()
    }

    fun postToast(message: String) {
        _statusToast.value = message
    }

    fun consumeToast() {
        _statusToast.value = null
    }

    private fun stripWakePhrase(input: String): String {
        val prefixes = listOf("hey ultron", "ok ultron", "okay ultron", "ultron")
        val lower = input.lowercase()
        for (p in prefixes) {
            if (lower == p) return "Hello ULTRON"
            if (lower.startsWith("$p ") || lower.startsWith("$p,")) {
                return input.drop(p.length).trimStart(',', ' ', ':')
            }
        }
        return input
    }

    override fun onCleared() {
        super.onCleared()
        generationJob?.cancel()
        voiceEngine.release()
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(UltronViewModel::class.java)) {
                return UltronViewModel(container) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
