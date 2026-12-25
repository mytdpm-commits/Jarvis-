# ULTRON — Personal Holographic AI Assistant

ULTRON is a native Android AI assistant built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM + Clean Architecture**, **Room Database**, **DataStore**, and **Firebase AI Logic (Gemini API + App Check)**.

## Key Features
- **Hybrid JARVIS Interface**: Pure obsidian/deep-navy HUD with glassmorphism cards, subtle grid, corner reticles, and a 3D-style animated **ULTRON Orb** with 4 distinct states (`IDLE`, `LISTENING`, `THINKING`, `SPEAKING`).
- **Multilingual Telugu AI Brain**: Automatically detects and responds in **Telugu (తెలుగు)**, **English**, **Hindi (हिन्दी)**, and **Hinglish** using streaming responses via `gemini-4-hydrogen` (`ThinkingLevel.LOW`) with automatic failover to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`).
- **Voice Assistant**: On-device Android `SpeechRecognizer` and `TextToSpeech` with live RMS audio-level waveform reaction, Telugu/English/Hindi/Female voice filtering, adjustable speech speed & volume, interruptible playback, and honest foreground wake-phrase guidance.
- **Chat & Local History**: Streaming Markdown chat bubbles (copy, regenerate, read aloud, clear confirmation) backed locally by **Room Database** with search, rename, delete, and clear-all confirmations.
- **Privacy & Security**: Zero hardcoded API keys in source code or APK (secured via **Firebase AI Logic + App Check**). Includes an **Android Keystore (AES-256-GCM)** helper, transparent permission manager, and explicit privacy guarantees.
- **Optional Device Control**: Opt-in `AccessibilityService` with explicit consent disclosure, **Emergency Stop** kill switch, confirmed app launchers (Settings, Clock, Camera, Calendar, Calculator, Maps), global navigation (Back, Home, Alerts, Recents), and a non-password UI summary scanner.
- **Performance Tuned for Vivo X200 Pro**: Selectable animation density (`Full 120Hz`, `Balanced`, `Battery Eco`), edge-to-edge display handling, and zero unnecessary background services.

## Build & Install APK
1. Open the project in Android Studio (or export via AI Studio) and sync Gradle.
2. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
3. Output path: `app/build/outputs/apk/debug/app-debug.apk`.
4. Transfer `app-debug.apk` to your Vivo X200 Pro and install (enable *Install unknown apps* for your file manager when prompted).

## Security Note
- ULTRON uses **Firebase AI Logic** with **App Check** attestation instead of client-side `GEMINI_API_KEY` secrets.
- Release builds automatically resolve `recaptcha_site_key` from `app/src/main/res/values/firebase_applet_config.xml`.
- Debug builds synchronously configure `FIREBASE_APPCHECK_DEBUG_TOKEN` from launch intent extras in `MainActivity.onCreate()`.
