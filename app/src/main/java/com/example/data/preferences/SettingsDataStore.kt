package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ultronDataStore: DataStore<Preferences> by preferencesDataStore(name = "ultron_settings")

enum class LanguagePreference(val code: String, val label: String, val nativeLabel: String, val bcp47: String) {
    AUTO("auto", "Auto Detect", "Auto (TE/EN/HI)", "te-IN"),
    TELUGU("te", "Telugu", "తెలుగు", "te-IN"),
    ENGLISH("en", "English", "English", "en-IN"),
    HINDI("hi", "Hindi", "हिन्दी", "hi-IN"),
    HINGLISH("hinglish", "Hinglish", "Hinglish", "en-IN")
}

enum class AnimationQuality(val label: String, val detail: String, val particleCount: Int, val fpsScale: Float) {
    FULL("Full 120Hz", "Max holographic depth & particles", 48, 1f),
    BALANCED("Balanced", "Smooth rings & moderate particles", 28, 0.85f),
    ECO("Battery Eco", "Minimal glow & slow pulse", 12, 0.55f)
}

data class UltronSettings(
    val language: LanguagePreference = LanguagePreference.AUTO,
    val selectedVoiceName: String = "",
    val speechRate: Float = 1.0f,
    val speechVolume: Float = 1.0f,
    val autoSpeakReplies: Boolean = true,
    val wakePhrase: String = "Hey ULTRON",
    val animationQuality: AnimationQuality = AnimationQuality.FULL,
    val accentPreset: AccentPreset = AccentPreset.ARC_CYAN,
    val deviceControlEnabled: Boolean = false,
    val confirmSensitiveActions: Boolean = true,
    val saveHistoryLocally: Boolean = true
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val VOICE_NAME = stringPreferencesKey("voice_name")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val SPEECH_VOLUME = floatPreferencesKey("speech_volume")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val WAKE_PHRASE = stringPreferencesKey("wake_phrase")
        val ANIMATION_QUALITY = stringPreferencesKey("animation_quality")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val DEVICE_CONTROL_ENABLED = booleanPreferencesKey("device_control_enabled")
        val CONFIRM_SENSITIVE = booleanPreferencesKey("confirm_sensitive")
        val SAVE_HISTORY = booleanPreferencesKey("save_history")
    }

    val settingsFlow: Flow<UltronSettings> = context.ultronDataStore.data.map { prefs ->
        val lang = prefs[Keys.LANGUAGE]?.let { code ->
            LanguagePreference.entries.firstOrNull { it.code == code }
        } ?: LanguagePreference.AUTO

        val anim = prefs[Keys.ANIMATION_QUALITY]?.let { name ->
            runCatching { AnimationQuality.valueOf(name) }.getOrNull()
        } ?: AnimationQuality.FULL

        val accent = prefs[Keys.ACCENT_PRESET]?.let { name ->
            runCatching { AccentPreset.valueOf(name) }.getOrNull()
        } ?: AccentPreset.ARC_CYAN

        UltronSettings(
            language = lang,
            selectedVoiceName = prefs[Keys.VOICE_NAME].orEmpty(),
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 1.0f).coerceIn(0.6f, 1.8f),
            speechVolume = (prefs[Keys.SPEECH_VOLUME] ?: 1.0f).coerceIn(0.1f, 1.0f),
            autoSpeakReplies = prefs[Keys.AUTO_SPEAK] ?: true,
            wakePhrase = prefs[Keys.WAKE_PHRASE] ?: "Hey ULTRON",
            animationQuality = anim,
            accentPreset = accent,
            deviceControlEnabled = prefs[Keys.DEVICE_CONTROL_ENABLED] ?: false,
            confirmSensitiveActions = prefs[Keys.CONFIRM_SENSITIVE] ?: true,
            saveHistoryLocally = prefs[Keys.SAVE_HISTORY] ?: true
        )
    }

    suspend fun setLanguage(language: LanguagePreference) {
        context.ultronDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setVoiceName(name: String) {
        context.ultronDataStore.edit { it[Keys.VOICE_NAME] = name }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.ultronDataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.8f) }
    }

    suspend fun setSpeechVolume(volume: Float) {
        context.ultronDataStore.edit { it[Keys.SPEECH_VOLUME] = volume.coerceIn(0.1f, 1.0f) }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.ultronDataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun setWakePhrase(phrase: String) {
        context.ultronDataStore.edit { it[Keys.WAKE_PHRASE] = phrase }
    }

    suspend fun setAnimationQuality(quality: AnimationQuality) {
        context.ultronDataStore.edit { it[Keys.ANIMATION_QUALITY] = quality.name }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.ultronDataStore.edit { it[Keys.ACCENT_PRESET] = preset.name }
    }

    suspend fun setDeviceControlEnabled(enabled: Boolean) {
        context.ultronDataStore.edit { it[Keys.DEVICE_CONTROL_ENABLED] = enabled }
    }

    suspend fun setConfirmSensitiveActions(enabled: Boolean) {
        context.ultronDataStore.edit { it[Keys.CONFIRM_SENSITIVE] = enabled }
    }

    suspend fun setSaveHistoryLocally(enabled: Boolean) {
        context.ultronDataStore.edit { it[Keys.SAVE_HISTORY] = enabled }
    }
}
