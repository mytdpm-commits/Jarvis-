package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.UltronSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalUltronAccent
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.VoiceOption

private enum class VoiceFilter(val label: String) {
    ALL("All"),
    TELUGU("Telugu"),
    FEMALE("Female"),
    HINDI("Hindi"),
    ENGLISH("English")
}

private val WAKE_PHRASES = listOf("Hey ULTRON", "OK ULTRON", "ULTRON")

@Composable
fun VoiceScreen(
    settings: UltronSettings,
    voices: List<VoiceOption>,
    isTtsReady: Boolean,
    onSelectVoice: (String) -> Unit,
    onPreviewVoice: (VoiceOption) -> Unit,
    onRefreshVoices: () -> Unit,
    onRateChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onAutoSpeakChange: (Boolean) -> Unit,
    onWakePhraseChange: (String) -> Unit
) {
    val accent = LocalUltronAccent.current
    var filter by remember { mutableStateOf(VoiceFilter.ALL) }

    val filteredVoices = remember(voices, filter) {
        when (filter) {
            VoiceFilter.ALL -> voices
            VoiceFilter.TELUGU -> voices.filter { it.isTelugu }
            VoiceFilter.FEMALE -> voices.filter { it.isFemaleLikely }
            VoiceFilter.HINDI -> voices.filter { it.isHindi }
            VoiceFilter.ENGLISH -> voices.filter { it.isEnglish }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // TTS Tuning Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SPEECH SYNTHESIS",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent.primary
                    )
                    StatusPill(
                        label = if (isTtsReady) "TTS READY" else "INIT…",
                        dotColor = if (isTtsReady) OnlineEmerald else SolarGold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Speech Speed", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text("${String.format("%.2f", settings.speechRate)}x", style = MaterialTheme.typography.labelLarge, color = accent.primary)
                }
                Slider(
                    value = settings.speechRate,
                    onValueChange = onRateChange,
                    valueRange = 0.6f..1.8f,
                    colors = SliderDefaults.colors(
                        thumbColor = accent.primary,
                        activeTrackColor = accent.primary
                    ),
                    modifier = Modifier.testTag("voice_rate_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Speech Volume", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text("${(settings.speechVolume * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = accent.primary)
                }
                Slider(
                    value = settings.speechVolume,
                    onValueChange = onVolumeChange,
                    valueRange = 0.1f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = accent.primary,
                        activeTrackColor = accent.primary
                    ),
                    modifier = Modifier.testTag("voice_volume_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-Speak Replies", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Read ULTRON answers aloud automatically", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = settings.autoSpeakReplies,
                        onCheckedChange = onAutoSpeakChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = accent.primary
                        ),
                        modifier = Modifier.testTag("voice_autospeak_switch")
                    )
                }
            }
        }

        // Honest Wake Phrase Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = SolarGold.copy(alpha = 0.35f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = SolarGold, modifier = Modifier.size(18.dp))
                    Text("WAKE PHRASE MODE", style = MaterialTheme.typography.labelMedium, color = SolarGold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Select your preferred trigger phrase when speaking inside the app. In compliance with Android battery and privacy restrictions, background always-on hotword recording is NOT active.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WAKE_PHRASES) { phrase ->
                        val selected = settings.wakePhrase == phrase
                        FilterChip(
                            selected = selected,
                            onClick = { onWakePhraseChange(phrase) },
                            label = { Text(phrase, style = MaterialTheme.typography.bodySmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SolarGold.copy(alpha = 0.22f),
                                selectedLabelColor = SolarGold
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        // Voice Library Header & Filters
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AVAILABLE VOICES (${filteredVoices.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent.primary
                )
                IconButton(onClick = onRefreshVoices) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh voices", tint = TextSecondary)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VoiceFilter.entries) { f ->
                    val selected = filter == f
                    FilterChip(
                        selected = selected,
                        onClick = { filter = f },
                        label = { Text(f.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.primary.copy(alpha = 0.22f),
                            selectedLabelColor = accent.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        if (filteredVoices.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No voices matched this filter on your device yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Install Google Speech Services Telugu/Hindi packs in Android Settings → Text-to-speech output for expanded regional voices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(filteredVoices, key = { it.id }) { voice ->
                val isSelected = settings.selectedVoiceName == voice.id
                GlassCard(
                    onClick = { onSelectVoice(voice.id) },
                    borderColor = if (isSelected) accent.primary else null,
                    contentPadding = PaddingValues(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = if (isSelected) accent.primary else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = voice.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = buildString {
                                    append(voice.localeLabel)
                                    if (voice.isFemaleLikely) append(" • Female profile")
                                    if (voice.isNetworkRequired) append(" • Online HD")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = { onPreviewVoice(voice) }) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Preview voice",
                                tint = accent.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
