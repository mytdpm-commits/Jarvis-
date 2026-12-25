package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.preferences.UltronSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UltronOrb
import com.example.ui.model.ConnectionUiState
import com.example.ui.model.OrbState
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalUltronAccent
import com.example.ui.theme.NeonPink
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class QuickPrompt(val label: String, val prompt: String)

private val QUICK_PROMPTS = listOf(
    QuickPrompt("తెలుగులో చెప్పు", "నమస్కారం అల్ట్రాన్! ఈ రోజు నేను ఎలా మెరుగ్గా పని చేయవచ్చో తెలుగులో 3 చిట్కాలు చెప్పు."),
    QuickPrompt("Daily Brief", "Give me a crisp futuristic morning briefing checklist for maximum focus."),
    QuickPrompt("हिन्दी में बात करें", "नमस्ते अल्ट्रॉन! मेरी प्रोडक्टिविटी बढ़ाने के लिए 3 स्मार्ट सुझाव दो।"),
    QuickPrompt("Hinglish Tip", "Bhai, aaj ka day productive banane ke liye ek quick plan batao.")
)

@Composable
fun HomeOrbScreen(
    orbState: OrbState,
    audioLevel: Float,
    connectionState: ConnectionUiState,
    settings: UltronSettings,
    partialTranscript: String,
    streamingText: String,
    lastAssistantMessage: String,
    errorMessage: String?,
    onOrbClick: () -> Unit,
    onStopAction: () -> Unit,
    onOpenChat: () -> Unit,
    onQuickPrompt: (String) -> Unit,
    onRetryConnection: () -> Unit,
    onOpenVoice: () -> Unit
) {
    val accent = LocalUltronAccent.current
    val stateColor by animateColorAsState(
        targetValue = when (orbState) {
            OrbState.IDLE -> accent.primary
            OrbState.LISTENING -> ElectricCyan
            OrbState.THINKING -> PlasmaPurple
            OrbState.SPEAKING -> NeonPink
        },
        animationSpec = tween(400),
        label = "home_state_color"
    )

    val connectionColor = when (connectionState) {
        is ConnectionUiState.Online -> OnlineEmerald
        ConnectionUiState.Checking -> accent.primary
        is ConnectionUiState.Offline -> AlertCoral
    }
    val connectionLabel = when (connectionState) {
        is ConnectionUiState.Online -> "SYSTEM ONLINE"
        ConnectionUiState.Checking -> "CHECKING LINK…"
        is ConnectionUiState.Offline -> "OFFLINE"
    }

    val isActive = orbState != OrbState.IDLE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top HUD Status Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                label = connectionLabel,
                dotColor = connectionColor,
                onClick = onRetryConnection,
                modifier = Modifier.testTag("home_connection_pill")
            )
            StatusPill(
                label = settings.language.nativeLabel,
                dotColor = accent.secondary,
                onClick = onOpenVoice,
                modifier = Modifier.testTag("home_language_pill")
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Massive Centerpiece Animated 3D Holographic Orb
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 320.dp),
            contentAlignment = Alignment.Center
        ) {
            UltronOrb(
                state = orbState,
                audioLevel = audioLevel,
                animationQuality = settings.animationQuality,
                onClick = if (isActive) onStopAction else onOrbClick,
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .testTag("ultron_orb_button"),
                accessibilityDescription = stringResource(R.string.cd_orb)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Live State Readout
        AnimatedContent(
            targetState = orbState,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(200)) },
            label = "orb_state_text"
        ) { target ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = target.displayLabel,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = stateColor,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (target) {
                        OrbState.IDLE -> "Tap the Orb or press Speak • Wake phrase: \"${settings.wakePhrase}\""
                        OrbState.LISTENING -> partialTranscript.ifBlank { "Speak naturally in Telugu, English, Hindi or Hinglish…" }
                        OrbState.THINKING -> "Synthesizing response via Gemini AI Logic…"
                        OrbState.SPEAKING -> "Tap Stop to interrupt playback anytime"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Live Response / Error Glass HUD Card
        val displayBody = when {
            errorMessage != null -> "⚠️ $errorMessage"
            orbState == OrbState.LISTENING && partialTranscript.isNotBlank() -> partialTranscript
            streamingText.isNotBlank() -> streamingText
            else -> lastAssistantMessage
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .testTag("home_response_card"),
            borderColor = if (errorMessage != null) AlertCoral.copy(alpha = 0.55f) else stateColor.copy(alpha = 0.35f),
            contentPadding = PaddingValues(16.dp),
            onClick = onOpenChat
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (orbState == OrbState.SPEAKING) Icons.Filled.VolumeUp else Icons.Filled.Translate,
                        contentDescription = null,
                        tint = stateColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (streamingText.isNotBlank()) "LIVE STREAM" else "ULTRON FEED",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                        color = stateColor
                    )
                }
                Text(
                    text = "OPEN CHAT →",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = displayBody,
                style = MaterialTheme.typography.bodyLarge,
                color = if (errorMessage != null) AlertCoral else TextPrimary,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Primary Action Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = if (isActive) onStopAction else onOrbClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) AlertCoral else accent.primary,
                    contentColor = if (isActive) TextPrimary else ObsidianBlack
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("home_speak_button")
            ) {
                Icon(
                    imageVector = if (isActive) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (isActive) "Stop" else "Speak",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            OutlinedButton(
                onClick = onOpenChat,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("home_chat_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = null,
                    tint = accent.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Chat",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Multilingual Quick Prompt Carousel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "QUICK COMMANDS",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QUICK_PROMPTS) { qp ->
                FilterChip(
                    selected = false,
                    onClick = { onQuickPrompt(qp.prompt) },
                    label = {
                        Text(
                            text = qp.label,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = TextPrimary
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = accent.secondary.copy(alpha = 0.14f)
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = false,
                        borderColor = accent.primary.copy(alpha = 0.30f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
