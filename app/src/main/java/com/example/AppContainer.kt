package com.example

import android.content.Context
import com.example.data.ai.GeminiRepository
import com.example.data.local.ChatRepository
import com.example.data.local.UltronDatabase
import com.example.data.preferences.SettingsDataStore
import com.example.voice.VoiceEngine

/**
 * Manual dependency container for clean MVVM architecture without heavy annotation-processor DI.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: UltronDatabase by lazy {
        UltronDatabase.getInstance(appContext)
    }

    val chatRepository: ChatRepository by lazy {
        ChatRepository(database.chatDao())
    }

    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(appContext)
    }

    val geminiRepository: GeminiRepository by lazy {
        GeminiRepository(appContext)
    }

    val voiceEngine: VoiceEngine by lazy {
        VoiceEngine(appContext)
    }
}
