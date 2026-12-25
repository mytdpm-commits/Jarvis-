package com.example.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhonelinkSetup
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhonelinkSetup
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class OrbState(val displayLabel: String) {
    IDLE("SYSTEM READY"),
    LISTENING("Listening…"),
    THINKING("ULTRON is thinking…"),
    SPEAKING("ULTRON is speaking…")
}

enum class AppRoute(
    val title: String,
    val subtitle: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val showInBottomBar: Boolean
) {
    HOME(
        title = "Home",
        subtitle = "ULTRON Orb HUD",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        showInBottomBar = true
    ),
    CHAT(
        title = "Chat",
        subtitle = "AI Conversations",
        selectedIcon = Icons.Filled.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline,
        showInBottomBar = true
    ),
    HISTORY(
        title = "History",
        subtitle = "Local Room Archive",
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        showInBottomBar = true
    ),
    VOICE(
        title = "Voice",
        subtitle = "Speech & Profiles",
        selectedIcon = Icons.Filled.GraphicEq,
        unselectedIcon = Icons.Outlined.GraphicEq,
        showInBottomBar = true
    ),
    SETTINGS(
        title = "Settings",
        subtitle = "System Config",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        showInBottomBar = true
    ),
    PRIVACY(
        title = "Privacy",
        subtitle = "Security & Permissions",
        selectedIcon = Icons.Filled.AdminPanelSettings,
        unselectedIcon = Icons.Outlined.AdminPanelSettings,
        showInBottomBar = false
    ),
    DEVICE_CONTROL(
        title = "Control",
        subtitle = "Optional Device Actions",
        selectedIcon = Icons.Filled.PhonelinkSetup,
        unselectedIcon = Icons.Outlined.PhonelinkSetup,
        showInBottomBar = false
    )
}

sealed interface ConnectionUiState {
    data object Checking : ConnectionUiState
    data class Online(val modelName: String, val latencyMs: Long) : ConnectionUiState
    data class Offline(val reason: String) : ConnectionUiState
}

sealed interface StartupState {
    data object Initializing : StartupState
    data class Ready(val isOnline: Boolean, val detail: String) : StartupState
    data object Dismissed : StartupState
}
