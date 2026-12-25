package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MessageEntity
import com.example.data.preferences.LanguagePreference
import com.example.ui.components.GlassCard
import com.example.ui.components.MarkdownText
import com.example.ui.components.MiniOrbBadge
import com.example.ui.model.OrbState
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalUltronAccent
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ChatScreen(
    messages: List<MessageEntity>,
    streamingText: String,
    isThinking: Boolean,
    orbState: OrbState,
    activeLanguage: LanguagePreference,
    activeModelLabel: String,
    onSendMessage: (String) -> Unit,
    onVoiceInput: () -> Unit,
    onStop: () -> Unit,
    onRegenerate: () -> Unit,
    onSpeakMessage: (String, String) -> Unit,
    onNewChat: () -> Unit,
    onClearConversation: () -> Unit,
    onCopyToast: (String) -> Unit
) {
    val accent = LocalUltronAccent.current
    val clipboard = LocalClipboardManager.current
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    val totalItems = messages.size + if (isThinking || streamingText.isNotBlank()) 1 else 0
    LaunchedEffect(totalItems, streamingText.length) {
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Sub-header toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MODEL • ${activeModelLabel.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent.primary
                )
                Text(
                    text = "Language: ${activeLanguage.nativeLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Row {
                IconButton(
                    onClick = onNewChat,
                    modifier = Modifier.testTag("chat_new_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddComment,
                        contentDescription = "New conversation",
                        tint = accent.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.testTag("chat_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Clear conversation",
                            tint = TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Message stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty() && !isThinking && streamingText.isBlank()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MiniOrbBadge(state = OrbState.IDLE, modifier = Modifier.size(84.dp))
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Start a Neural Session",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Ask anything in Telugu (తెలుగు), English, Hindi (हिन्दी), or Hinglish. ULTRON remembers your conversation context and saves it locally.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isLastModel = msg.role == "model" && msg.id == messages.lastOrNull { it.role == "model" }?.id
                ChatBubble(
                    message = msg,
                    showRegenerate = isLastModel && !isThinking,
                    onCopy = {
                        clipboard.setText(AnnotatedString(msg.content))
                        onCopyToast("Copied to clipboard")
                    },
                    onSpeak = { onSpeakMessage(msg.content, msg.languageTag) },
                    onRegenerate = onRegenerate
                )
            }

            if (isThinking || streamingText.isNotBlank()) {
                item(key = "streaming_bubble") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .widthIn(max = 520.dp),
                        borderColor = PlasmaPurple.copy(alpha = 0.50f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = PlasmaPurple,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = if (streamingText.isBlank()) "ULTRON is thinking…" else "STREAMING…",
                                style = MaterialTheme.typography.labelSmall,
                                color = PlasmaPurple
                            )
                        }
                        if (streamingText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            MarkdownText(markdown = streamingText)
                        }
                    }
                }
            }
        }

        // Bottom Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianBlack.copy(alpha = 0.90f))
                .border(1.dp, accent.primary.copy(alpha = 0.16f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        text = "Ask ULTRON in Telugu, English, Hindi…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent.primary,
                    unfocusedBorderColor = accent.primary.copy(alpha = 0.25f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = accent.primary,
                    focusedContainerColor = GlassSurface.copy(alpha = 0.65f),
                    unfocusedContainerColor = GlassSurface.copy(alpha = 0.45f)
                ),
                shape = RoundedCornerShape(18.dp),
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputText.isNotBlank()) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )

            val isBusy = orbState != OrbState.IDLE
            if (isBusy) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(AlertCoral),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onStop,
                        modifier = Modifier.testTag("chat_stop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = stringResource(R.string.cd_stop_voice),
                            tint = TextPrimary
                        )
                    }
                }
            } else {
                IconButton(
                    onClick = onVoiceInput,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ElectricCyan.copy(alpha = 0.16f))
                        .border(1.dp, ElectricCyan.copy(alpha = 0.45f), CircleShape)
                        .testTag("chat_mic_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = stringResource(R.string.cd_voice_input),
                        tint = ElectricCyan
                    )
                }
            }

            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        onSendMessage(inputText)
                        inputText = ""
                    }
                },
                enabled = inputText.isNotBlank() && !isThinking,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (inputText.isNotBlank() && !isThinking) accent.primary else GlassSurface
                    )
                    .testTag("chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.cd_send_message),
                    tint = if (inputText.isNotBlank() && !isThinking) ObsidianBlack else TextSecondary
                )
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = GlassSurface,
            title = { Text("Clear Conversation?", color = TextPrimary) },
            text = { Text("All messages in this chat session will be permanently removed from local storage.", color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearConversation()
                    }
                ) { Text("Clear", color = AlertCoral) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun ChatBubble(
    message: MessageEntity,
    showRegenerate: Boolean,
    onCopy: () -> Unit,
    onSpeak: () -> Unit,
    onRegenerate: () -> Unit
) {
    val accent = LocalUltronAccent.current
    val isUser = message.role == "user"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (isUser) {
            Box(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accent.secondary.copy(alpha = 0.85f),
                                accent.primary.copy(alpha = 0.65f)
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ObsidianBlack
                )
            }
        } else {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 520.dp),
                cornerRadius = 18.dp,
                borderColor = if (message.isError) AlertCoral.copy(alpha = 0.55f) else accent.primary.copy(alpha = 0.28f),
                contentPadding = PaddingValues(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 6.dp)
            ) {
                Text(
                    text = if (message.isError) "SYSTEM ALERT" else "ULTRON • ${message.languageTag.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (message.isError) AlertCoral else accent.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                MarkdownText(
                    markdown = message.content,
                    textColor = if (message.isError) AlertCoral else TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_message),
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (!message.isError) {
                        IconButton(onClick = onSpeak) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.cd_speak_message),
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (showRegenerate) {
                        IconButton(onClick = onRegenerate) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.cd_regenerate_message),
                                tint = accent.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
