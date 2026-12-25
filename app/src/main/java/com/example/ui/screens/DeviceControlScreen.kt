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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.control.AccessibilitySnapshot
import com.example.control.AppLauncherHelper
import com.example.control.UltronAccessibilityService
import com.example.data.preferences.UltronSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalUltronAccent
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class PendingConfirmation(
    val title: String,
    val description: String,
    val action: () -> Unit
)

@Composable
fun DeviceControlScreen(
    settings: UltronSettings,
    accessibilitySnapshot: AccessibilitySnapshot,
    onEnableModule: (Boolean) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val accent = LocalUltronAccent.current
    var pending by remember { mutableStateOf<PendingConfirmation?>(null) }

    fun requestOrRun(title: String, desc: String, action: () -> Unit) {
        if (!settings.deviceControlEnabled) {
            onToast("Device Control is disabled in Privacy settings.")
            return
        }
        if (accessibilitySnapshot.emergencyStopped) {
            onToast("Emergency Stop is active. Tap Resume to continue.")
            return
        }
        if (settings.confirmSensitiveActions) {
            pending = PendingConfirmation(title, desc, action)
        } else {
            action()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Emergency Stop Banner
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = AlertCoral.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (accessibilitySnapshot.emergencyStopped) "EMERGENCY STOP ACTIVE" else "SAFETY KILL SWITCH",
                            style = MaterialTheme.typography.labelMedium,
                            color = AlertCoral
                        )
                        Text(
                            text = if (accessibilitySnapshot.emergencyStopped) {
                                "All device-control actions are locked."
                            } else {
                                "Instantly halt all optional screen-control actions."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                    if (accessibilitySnapshot.emergencyStopped) {
                        Button(
                            onClick = {
                                UltronAccessibilityService.resumeFromEmergencyStop()
                                onToast("Device control resumed (confirmations active)")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OnlineEmerald,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("control_resume_button")
                        ) {
                            Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Resume", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                UltronAccessibilityService.triggerEmergencyStop()
                                onToast("EMERGENCY STOP ENGAGED")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AlertCoral,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("control_emergency_stop_button")
                        ) {
                            Icon(Icons.Filled.Emergency, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("STOP", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Pre-activation Consent & Accessibility Service Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ACCESSIBILITY SERVICE", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                    StatusPill(
                        label = if (accessibilitySnapshot.isConnected) "CONNECTED" else "INACTIVE",
                        dotColor = if (accessibilitySnapshot.isConnected) OnlineEmerald else SolarGold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "This module is strictly optional. Enabling ULTRON inside Android Accessibility Settings lets you trigger confirmed Back, Home, Recents, and non-sensitive window summaries. It never captures passwords, OTPs, lock screens, or banking actions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenAccessibilitySettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent.primary,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("control_open_accessibility_button")
                    ) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Configure", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { onEnableModule(!settings.deviceControlEnabled) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (settings.deviceControlEnabled) "Disable Module" else "Enable Module")
                    }
                }
            }
        }

        // Permitted Global Navigation Actions
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("GLOBAL NAVIGATION ACTIONS", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (accessibilitySnapshot.isConnected) {
                        "Ready — each action asks for confirmation first."
                    } else {
                        "Enable Accessibility Service above to unlock these system actions."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            requestOrRun("Navigate Back?", "Perform Android global Back action.") {
                                val ok = UltronAccessibilityService.performBack()
                                onToast(if (ok) "Back action executed" else "Enable AccessibilityService first")
                            }
                        },
                        enabled = accessibilitySnapshot.isConnected && settings.deviceControlEnabled,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Back")
                    }
                    OutlinedButton(
                        onClick = {
                            requestOrRun("Go Home?", "Return to Android Home screen.") {
                                val ok = UltronAccessibilityService.performHome()
                                onToast(if (ok) "Home action executed" else "Enable AccessibilityService first")
                            }
                        },
                        enabled = accessibilitySnapshot.isConnected && settings.deviceControlEnabled,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Home")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            requestOrRun("Open Notifications?", "Expand Android notification shade.") {
                                val ok = UltronAccessibilityService.performNotifications()
                                onToast(if (ok) "Notifications opened" else "Enable AccessibilityService first")
                            }
                        },
                        enabled = accessibilitySnapshot.isConnected && settings.deviceControlEnabled,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Alerts")
                    }
                    OutlinedButton(
                        onClick = {
                            requestOrRun("Open Recents?", "Show recent apps switcher.") {
                                val ok = UltronAccessibilityService.performRecents()
                                onToast(if (ok) "Recents opened" else "Enable AccessibilityService first")
                            }
                        },
                        enabled = accessibilitySnapshot.isConnected && settings.deviceControlEnabled,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Apps, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Recents")
                    }
                }
            }
        }

        // Safe UI Summary Reader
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
                        Icon(Icons.Filled.Visibility, contentDescription = null, tint = accent.primary, modifier = Modifier.size(18.dp))
                        Text("SAFE UI INSPECTOR", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                    }
                    TextButton(
                        onClick = {
                            requestOrRun(
                                "Read Public Screen Labels?",
                                "Scans only non-password visible labels. Banking, lock screens, and OTP fields are blocked."
                            ) {
                                val summary = UltronAccessibilityService.scanSafeUiInfo()
                                onToast(summary.lines().firstOrNull() ?: "Scan complete")
                            }
                        },
                        enabled = accessibilitySnapshot.isConnected && settings.deviceControlEnabled
                    ) { Text("Scan", color = accent.primary) }
                }
                Text(
                    text = accessibilitySnapshot.lastSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Approved App Quick-Launchers (Standard Intents, always confirmed)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("USER-APPROVED APP LAUNCHER", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (settings.deviceControlEnabled) {
                        "Tap any utility app to launch with explicit confirmation."
                    } else {
                        "Enable the Device Control module above to launch approved apps."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLauncherHelper.approvedApps.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { app ->
                                OutlinedButton(
                                    onClick = {
                                        requestOrRun("Open ${app.label}?", app.description) {
                                            AppLauncherHelper.launchApprovedApp(context, app.id)
                                                .onSuccess { onToast("Launched ${app.label}") }
                                                .onFailure { onToast(it.localizedMessage ?: "App unavailable") }
                                        }
                                    },
                                    enabled = settings.deviceControlEnabled && !accessibilitySnapshot.emergencyStopped,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(app.label, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Strict Restrictions Footer
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = OnlineEmerald.copy(alpha = 0.28f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = OnlineEmerald, modifier = Modifier.size(18.dp))
                    Text("STRICT RESTRICTIONS", style = MaterialTheme.typography.labelMedium, color = OnlineEmerald)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ULTRON never bypasses lock screens, reads OTPs or passwords, clicks payment buttons, or activates Accessibility permissions silently.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }

    pending?.let { confirmation ->
        AlertDialog(
            onDismissRequest = { pending = null },
            containerColor = GlassSurface,
            title = { Text(confirmation.title, color = TextPrimary) },
            text = { Text(confirmation.description, color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pending = null
                        confirmation.action()
                    },
                    modifier = Modifier.testTag("control_confirm_action_button")
                ) { Text("Confirm", color = accent.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}
