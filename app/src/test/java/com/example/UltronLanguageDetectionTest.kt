package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.GeminiRepository
import com.example.data.preferences.LanguagePreference
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UltronLanguageDetectionTest {

    @Test
    fun detectsTeluguHindiHinglishAndEnglish() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = GeminiRepository(context)

        assertEquals("te", repo.detectLanguageCode("నమస్కారం అల్ట్రాన్ ఎలా ఉన్నావు", LanguagePreference.AUTO))
        assertEquals("hi", repo.detectLanguageCode("नमस्ते अल्ट्रॉन कैसे हो", LanguagePreference.AUTO))
        assertEquals("hinglish", repo.detectLanguageCode("bhai kya haal hai mujhe batao", LanguagePreference.AUTO))
        assertEquals("en", repo.detectLanguageCode("Summarize my schedule for tomorrow", LanguagePreference.AUTO))
        assertEquals("te", repo.detectLanguageCode("Hello", LanguagePreference.TELUGU))
    }
}
