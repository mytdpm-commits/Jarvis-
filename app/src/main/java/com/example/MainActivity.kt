package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.control.AppLauncherHelper
import com.example.ui.UltronViewModel
import com.example.ui.components.HudBackground
import com.example.ui.components.MiniOrbBadge
import com.example.ui.components.StartupSplashOverlay
import com.example.ui.model.AppRoute
import com.example.ui.model.ConnectionUiState
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DeviceControlScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeOrbScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VoiceScreen
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.LocalUltronAccent
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UltronTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { AppContainer(applicationContext) }
    private val viewModel: UltronViewModel by viewModels { UltronViewModel.Factory(appContainer) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // CRITICAL: Configure Firebase App Check with launch Intent BEFORE any UI, ViewModel, or AI calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            UltronTheme(accentPreset = settings.accentPreset) {
                UltronAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun UltronAppRoot(viewModel: UltronViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
    val startupState by viewModel.startupState.collectAsStateWithLifecycle()
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val orbState by viewModel.orbState.collectAsStateWithLifecycle()
    val audioLevel by viewModel.audioLevel.collectAsStateWithLifecycle()
    val partialTranscript by viewModel.partialTranscript.collectAsStateWithLifecycle()
    val streamingText by viewModel.streamingText.collectAsStateWithLifecycle()
    val isThinking by viewModel.isThinking.collectAsStateWithLifecycle()
    val lastAssistantMessage by viewModel.lastAssistantMessage.collectAsStateWithLifecycle()
    val activeModelLabel by viewModel.activeModelLabel.collectAsStateWithLifecycle()
    val errorBanner by viewModel.errorBanner.collectAsStateWithLifecycle()
    val voiceError by viewModel.voiceError.collectAsStateWithLifecycle()
    val statusToast by viewModel.statusToast.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val availableVoices by viewModel.availableVoices.collectAsStateWithLifecycle()
    val isTtsReady by viewModel.isTtsReady.collectAsStateWithLifecycle()
    val keystoreStatus by viewModel.keystoreStatus.collectAsStateWithLifecycle()
    val accessibilitySnapshot by viewModel.accessibilitySnapshot.collectAsStateWithLifecycle()

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    var pendingVoiceAfterPermission by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            if (pendingVoiceAfterPermission) {
                pendingVoiceAfterPermission = false
                viewModel.startVoiceListening()
            } else {
                viewModel.postToast("Microphone permission granted")
            }
        } else {
            pendingVoiceAfterPermission = false
            viewModel.postToast("Microphone permission denied. You can still type in Chat.")
        }
    }

    fun requestMicAndListen() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        hasMicPermission = granted
        if (granted) {
            viewModel.startVoiceListening()
        } else {
            pendingVoiceAfterPermission = true
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(statusToast) {
        statusToast?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    BackHandler(enabled = drawerState.isOpen || currentRoute != AppRoute.HOME) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.navigateBack()
        }
    }

    val accent = LocalUltronAccent.current
    val bottomRoutes = remember { AppRoute.entries.filter { it.showInBottomBar } }

    Box(modifier = Modifier.fillMaxSize()) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = DeepSpaceNavy,
                    drawerContentColor = TextPrimary,
                    modifier = Modifier.width(292.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 14.dp, vertical = 22.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            MiniOrbBadge(state = orbState, modifier = Modifier.size(48.dp))
                            Column {
                                Text(
                                    text = "ULTRON",
                                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 3.sp),
                                    color = accent.primary
                                )
                                Text(
                                    text = when (connectionState) {
                                        is ConnectionUiState.Online -> "SYSTEM ONLINE"
                                        ConnectionUiState.Checking -> "CHECKING…"
                                        is ConnectionUiState.Offline -> "OFFLINE"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (connectionState) {
                                        is ConnectionUiState.Online -> OnlineEmerald
                                        ConnectionUiState.Checking -> accent.primary
                                        is ConnectionUiState.Offline -> AlertCoral
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        AppRoute.entries.forEach { route ->
                            val selected = currentRoute == route
                            NavigationDrawerItem(
                                label = {
                                    Column {
                                        Text(
                                            text = route.title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        )
                                        Text(
                                            text = route.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) route.selectedIcon else route.unselectedIcon,
                                        contentDescription = route.title
                                    )
                                },
                                selected = selected,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    viewModel.navigateTo(route)
                                },
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = accent.primary.copy(alpha = 0.16f),
                                    selectedIconColor = accent.primary,
                                    selectedTextColor = TextPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "Local Room History • App Check Secured",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpanded = maxWidth >= 700.dp

                HudBackground(animationQuality = settings.animationQuality) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (isExpanded) {
                            NavigationRail(
                                containerColor = ObsidianBlack.copy(alpha = 0.84f),
                                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))
                                AppRoute.entries.forEach { route ->
                                    val selected = currentRoute == route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) route.selectedIcon else route.unselectedIcon,
                                                contentDescription = route.title
                                            )
                                        },
                                        label = { Text(route.title, maxLines = 1) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = accent.primary,
                                            selectedTextColor = accent.primary,
                                            indicatorColor = accent.primary.copy(alpha = 0.18f),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        )
                                    )
                                }
                            }
                        }

                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (currentRoute == AppRoute.PRIVACY || currentRoute == AppRoute.DEVICE_CONTROL) {
                                        IconButton(onClick = { viewModel.navigateBack() }) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Back",
                                                tint = accent.primary
                                            )
                                        }
                                    } else {
                                        IconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            modifier = Modifier.testTag("top_menu_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Menu,
                                                contentDescription = stringResource(R.string.cd_menu),
                                                tint = accent.primary
                                            )
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (currentRoute == AppRoute.HOME) "ULTRON" else currentRoute.title.uppercase(),
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                letterSpacing = 2.6.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = currentRoute.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            },
                            bottomBar = {
                                if (!isExpanded) {
                                    NavigationBar(
                                        containerColor = ObsidianBlack.copy(alpha = 0.92f),
                                        modifier = Modifier.navigationBarsPadding()
                                    ) {
                                        bottomRoutes.forEach { route ->
                                            val selected = currentRoute == route
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { viewModel.navigateTo(route) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) route.selectedIcon else route.unselectedIcon,
                                                        contentDescription = route.title
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = route.title,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = accent.primary,
                                                    selectedTextColor = accent.primary,
                                                    indicatorColor = accent.primary.copy(alpha = 0.16f),
                                                    unselectedIconColor = TextSecondary,
                                                    unselectedTextColor = TextSecondary
                                                ),
                                                modifier = Modifier.testTag("nav_${route.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (currentRoute) {
                                    AppRoute.HOME -> HomeOrbScreen(
                                        orbState = orbState,
                                        audioLevel = audioLevel,
                                        connectionState = connectionState,
                                        settings = settings,
                                        partialTranscript = partialTranscript,
                                        streamingText = streamingText,
                                        lastAssistantMessage = lastAssistantMessage,
                                        errorMessage = errorBanner ?: voiceError,
                                        onOrbClick = { requestMicAndListen() },
                                        onStopAction = { viewModel.stopGenerationOrSpeech() },
                                        onOpenChat = { viewModel.navigateTo(AppRoute.CHAT) },
                                        onQuickPrompt = { prompt ->
                                            viewModel.sendPrompt(prompt)
                                            viewModel.navigateTo(AppRoute.CHAT)
                                        },
                                        onRetryConnection = { viewModel.testConnection() },
                                        onOpenVoice = { viewModel.navigateTo(AppRoute.VOICE) }
                                    )

                                    AppRoute.CHAT -> ChatScreen(
                                        messages = messages,
                                        streamingText = streamingText,
                                        isThinking = isThinking,
                                        orbState = orbState,
                                        activeLanguage = settings.language,
                                        activeModelLabel = activeModelLabel,
                                        onSendMessage = { viewModel.sendPrompt(it) },
                                        onVoiceInput = { requestMicAndListen() },
                                        onStop = { viewModel.stopGenerationOrSpeech() },
                                        onRegenerate = { viewModel.regenerateLastResponse() },
                                        onSpeakMessage = { text, lang -> viewModel.speakMessage(text, lang) },
                                        onNewChat = { viewModel.startNewConversation() },
                                        onClearConversation = { viewModel.clearCurrentConversation() },
                                        onCopyToast = { viewModel.postToast(it) }
                                    )

                                    AppRoute.HISTORY -> HistoryScreen(
                                        conversations = conversations,
                                        searchQuery = searchQuery,
                                        onSearchChange = { viewModel.updateSearchQuery(it) },
                                        onOpenConversation = { viewModel.openConversation(it) },
                                        onRenameConversation = { id, title -> viewModel.renameConversation(id, title) },
                                        onDeleteConversation = { viewModel.deleteConversation(it) },
                                        onClearAll = { viewModel.clearAllHistory() }
                                    )

                                    AppRoute.VOICE -> VoiceScreen(
                                        settings = settings,
                                        voices = availableVoices,
                                        isTtsReady = isTtsReady,
                                        onSelectVoice = { viewModel.setVoiceName(it) },
                                        onPreviewVoice = { viewModel.previewVoice(it) },
                                        onRefreshVoices = { viewModel.voiceEngine.refreshVoices() },
                                        onRateChange = { viewModel.setSpeechRate(it) },
                                        onVolumeChange = { viewModel.setSpeechVolume(it) },
                                        onAutoSpeakChange = { viewModel.setAutoSpeak(it) },
                                        onWakePhraseChange = { viewModel.setWakePhrase(it) }
                                    )

                                    AppRoute.SETTINGS -> SettingsScreen(
                                        settings = settings,
                                        connectionState = connectionState,
                                        activeModelLabel = activeModelLabel,
                                        onTestConnection = { viewModel.testConnection() },
                                        onSelectLanguage = { viewModel.setLanguage(it) },
                                        onSelectAnimationQuality = { viewModel.setAnimationQuality(it) },
                                        onSelectAccentPreset = { viewModel.setAccentPreset(it) },
                                        onOpenPrivacy = { viewModel.navigateTo(AppRoute.PRIVACY) },
                                        onOpenDeviceControl = { viewModel.navigateTo(AppRoute.DEVICE_CONTROL) },
                                        onClearCache = { viewModel.clearCache(context) },
                                        onClearHistory = { viewModel.clearAllHistory() }
                                    )

                                    AppRoute.PRIVACY -> PrivacyScreen(
                                        settings = settings,
                                        hasMicPermission = hasMicPermission,
                                        accessibilitySnapshot = accessibilitySnapshot,
                                        keystoreStatus = keystoreStatus,
                                        onRequestMicPermission = {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        },
                                        onOpenAppSettings = { AppLauncherHelper.openAppDetailsSettings(context) },
                                        onOpenAccessibilitySettings = { AppLauncherHelper.openAccessibilitySettings(context) },
                                        onToggleDeviceControl = { viewModel.setDeviceControlEnabled(it) },
                                        onToggleConfirmSensitive = { viewModel.setConfirmSensitiveActions(it) },
                                        onRecheckKeystore = {
                                            viewModel.refreshKeystoreStatus()
                                            viewModel.postToast("Keystore self-check complete")
                                        }
                                    )

                                    AppRoute.DEVICE_CONTROL -> DeviceControlScreen(
                                        settings = settings,
                                        accessibilitySnapshot = accessibilitySnapshot,
                                        onEnableModule = { viewModel.setDeviceControlEnabled(it) },
                                        onOpenAccessibilitySettings = { AppLauncherHelper.openAccessibilitySettings(context) },
                                        onToast = { viewModel.postToast(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Animated Startup Hologram Sequence
        StartupSplashOverlay(
            startupState = startupState,
            animationQuality = settings.animationQuality,
            onRetry = { viewModel.runStartupSequence() },
            onContinueOffline = { viewModel.dismissStartupOverlay() }
        )
    }
}
