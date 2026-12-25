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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhonelinkSetup
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.control.AccessibilitySnapshot
import com.example.data.preferences.UltronSettings
import com.example.security.KeystoreStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalUltronAccent
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PrivacyScreen(
    settings: UltronSettings,
    hasMicPermission: Boolean,
    accessibilitySnapshot: AccessibilitySnapshot,
    keystoreStatus: KeystoreStatus,
    onRequestMicPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleDeviceControl: (Boolean) -> Unit,
    onToggleConfirmSensitive: (Boolean) -> Unit,
    onRecheckKeystore: () -> Unit
) {
    val accent = LocalUltronAccent.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Shield Overview
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = OnlineEmerald.copy(alpha = 0.40f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = OnlineEmerald,
                        modifier = Modifier.size(34.dp)
                    )
                    Column {
                        Text(
                            text = "PRIVACY SHIELD ACTIVE",
                            style = MaterialTheme.typography.headlineSmall,
                            color = OnlineEmerald
                        )
                        Text(
                            text = "Zero hidden recording • Local Room chats • Zero hardcoded API keys",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Permission Manager
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("PERMISSION MANAGER", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                Spacer(modifier = Modifier.height(12.dp))

                // Microphone
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, tint = accent.primary)
                        Column {
                            Text("Microphone", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Used only when you tap Speak", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    StatusPill(
                        label = if (hasMicPermission) "GRANTED" else "NOT SET",
                        dotColor = if (hasMicPermission) OnlineEmerald else SolarGold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!hasMicPermission) {
                        Button(
                            onClick = onRequestMicPermission,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent.primary,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("privacy_request_mic_button")
                        ) { Text("Grant Mic", fontWeight = FontWeight.SemiBold) }
                    }
                    OutlinedButton(
                        onClick = onOpenAppSettings,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("App Permissions")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // AccessibilityService
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PhonelinkSetup, contentDescription = null, tint = accent.primary)
                        Column {
                            Text("Accessibility Control", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Optional • user-enabled only", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    StatusPill(
                        label = if (accessibilitySnapshot.isConnected) "ON" else "OFF",
                        dotColor = if (accessibilitySnapshot.isConnected) OnlineEmerald else TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenAccessibilitySettings,
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Open Accessibility Settings") }
            }
        }

        // Security Controls
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("SECURITY CONTROLS", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable Device Control Module", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Turn off to completely disable app-launch & global actions", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = settings.deviceControlEnabled,
                        onCheckedChange = onToggleDeviceControl,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = accent.primary
                        ),
                        modifier = Modifier.testTag("privacy_device_control_switch")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Require Action Confirmations", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Ask before opening apps or triggering device actions", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = settings.confirmSensitiveActions,
                        onCheckedChange = onToggleConfirmSensitive,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = accent.primary
                        )
                    )
                }
            }
        }

        // Hardware Keystore Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = accent.primary, modifier = Modifier.size(18.dp))
                        Text("ANDROID KEYSTORE", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                    }
                    StatusPill(
                        label = if (keystoreStatus.isAvailable) "VERIFIED" else "CHECK",
                        dotColor = if (keystoreStatus.isAvailable) OnlineEmerald else SolarGold,
                        onClick = onRecheckKeystore
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(keystoreStatus.algorithm, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(keystoreStatus.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        // Explicit Guarantees
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = accent.primary, modifier = Modifier.size(18.dp))
                    Text("PRIVACY GUARANTEES", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                listOf(
                    "No hidden microphone recording or background surveillance.",
                    "No unauthorized screen capture or overlay tapping.",
                    "No API keys hardcoded in Kotlin code or APK resources.",
                    "Never accesses passwords, OTPs, lock screens, or banking apps.",
                    "All conversation history stays inside your device's Room database."
                ).forEach { line ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = OnlineEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(line, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}
