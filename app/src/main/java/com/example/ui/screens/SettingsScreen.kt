package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhonelinkSetup
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AnimationQuality
import com.example.data.preferences.LanguagePreference
import com.example.data.preferences.UltronSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.model.ConnectionUiState
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalUltronAccent
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: UltronSettings,
    connectionState: ConnectionUiState,
    activeModelLabel: String,
    onTestConnection: () -> Unit,
    onSelectLanguage: (LanguagePreference) -> Unit,
    onSelectAnimationQuality: (AnimationQuality) -> Unit,
    onSelectAccentPreset: (AccentPreset) -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenDeviceControl: () -> Unit,
    onClearCache: () -> Unit,
    onClearHistory: () -> Unit
) {
    val accent = LocalUltronAccent.current
    var showClearHistoryConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // AI Brain Connection Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                val (label, color, detail) = when (connectionState) {
                    is ConnectionUiState.Online -> Triple(
                        "ONLINE",
                        OnlineEmerald,
                        "Active: ${connectionState.modelName}" + if (connectionState.latencyMs > 0) " (${connectionState.latencyMs}ms)" else ""
                    )
                    ConnectionUiState.Checking -> Triple("CHECKING…", accent.primary, "Probing Gemini AI Logic endpoint…")
                    is ConnectionUiState.Offline -> Triple("UNAVAILABLE", AlertCoral, connectionState.reason)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("AI CONFIGURATION", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                    StatusPill(label = label, dotColor = color)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Powered by Firebase AI Logic & App Check. No API key is embedded inside the APK.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onTestConnection,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent.primary,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("settings_test_connection_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Verify Connection", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Language Settings
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("LANGUAGE ENGINE", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Auto Detect automatically matches Telugu, English, Hindi, or Hinglish.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LanguagePreference.entries) { lang ->
                        val selected = settings.language == lang
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.nativeLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.primary.copy(alpha = 0.22f),
                                selectedLabelColor = accent.primary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        // Animation & Performance (Vivo X200 Pro)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("DISPLAY & ANIMATION", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tune holographic particle density for 120Hz fluidity or battery savings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnimationQuality.entries.forEach { quality ->
                        val selected = settings.animationQuality == quality
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) accent.primary.copy(alpha = 0.16f) else ObsidianBlack.copy(alpha = 0.35f)
                                )
                                .border(
                                    1.dp,
                                    if (selected) accent.primary else accent.primary.copy(alpha = 0.16f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectAnimationQuality(quality) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(quality.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(quality.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (selected) {
                                Icon(Icons.Filled.Verified, contentDescription = "Selected", tint = accent.primary)
                            }
                        }
                    }
                }
            }
        }

        // Theme Accent Preset
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("HOLOGRAPHIC THEME ACCENT", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AccentPreset.entries) { preset ->
                        val selected = settings.accentPreset == preset
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(preset.primary.copy(alpha = if (selected) 0.22f else 0.08f))
                                .border(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = preset.primary.copy(alpha = if (selected) 0.9f else 0.35f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectAccentPreset(preset) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(preset.primary)
                            )
                            Text(
                                text = preset.displayName,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Security & Control Module Links
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
                SettingsNavRow(
                    icon = Icons.Filled.AdminPanelSettings,
                    title = "Privacy & Permissions",
                    subtitle = "Microphone, Keystore vault & security guarantees",
                    onClick = onOpenPrivacy
                )
                SettingsNavRow(
                    icon = Icons.Filled.PhonelinkSetup,
                    title = "Device Control (Optional)",
                    subtitle = "AccessibilityService actions & Emergency Stop",
                    onClick = onOpenDeviceControl
                )
            }
        }

        // Storage & Cache Maintenance
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("STORAGE & MAINTENANCE", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onClearCache,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Clear Cache")
                    }
                    OutlinedButton(
                        onClick = { showClearHistoryConfirm = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Filled.DeleteForever,
                            contentDescription = null,
                            tint = AlertCoral,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Clear Chats", color = AlertCoral)
                    }
                }
            }
        }

        // About Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Memory, contentDescription = null, tint = accent.primary)
                    Column {
                        Text("ULTRON Personal AI Assistant", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("v1.0 • Optimized for Vivo X200 Pro • MVVM + Room + DataStore", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Primary Brain: $activeModelLabel with automatic failover to gemini-3.5-flash-lite on transient timeouts or quota limits.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }

    if (showClearHistoryConfirm) {
        AlertDialog(
            onDismissRequest = { showClearHistoryConfirm = false },
            containerColor = GlassSurface,
            title = { Text("Delete All Chat History?", color = TextPrimary) },
            text = { Text("All saved conversations and messages in local Room storage will be permanently cleared.", color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearHistoryConfirm = false
                        onClearHistory()
                    }
                ) { Text("Clear All", color = AlertCoral) }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryConfirm = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val accent = LocalUltronAccent.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent.primary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.size(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
    }
}
