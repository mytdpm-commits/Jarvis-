package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.AnimationQuality
import com.example.ui.model.OrbState
import com.example.ui.model.StartupState
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.TextSecondary

@Composable
fun StartupSplashOverlay(
    startupState: StartupState,
    animationQuality: AnimationQuality,
    onRetry: () -> Unit,
    onContinueOffline: () -> Unit
) {
    val visible = startupState !is StartupState.Dismissed
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)),
        exit = fadeOut(tween(420))
    ) {
        val isInit = startupState is StartupState.Initializing
        val isOnline = startupState is StartupState.Ready && startupState.isOnline
        val scale by animateFloatAsState(
            targetValue = if (isInit) 0.94f else 1.0f,
            animationSpec = tween(700, easing = FastOutSlowInEasing),
            label = "splash_scale"
        )
        val orbState = when {
            isInit -> OrbState.THINKING
            isOnline -> OrbState.IDLE
            else -> OrbState.SPEAKING
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            HudBackground(animationQuality = animationQuality) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    UltronOrb(
                        state = orbState,
                        audioLevel = if (isInit) 0.4f else 0.15f,
                        animationQuality = animationQuality,
                        onClick = {},
                        modifier = Modifier
                            .size(210.dp)
                            .scale(scale),
                        accessibilityDescription = "ULTRON Startup Hologram"
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "ULTRON",
                        style = MaterialTheme.typography.displayLarge.copy(
                            letterSpacing = 8.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ElectricCyan
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = when (startupState) {
                            StartupState.Initializing -> "INITIALIZING ULTRON…"
                            is StartupState.Ready -> if (startupState.isOnline) {
                                "SYSTEM ONLINE"
                            } else {
                                "AI CONNECTION UNAVAILABLE"
                            }
                            StartupState.Dismissed -> ""
                        },
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.4.sp),
                        color = when {
                            isInit -> MaterialTheme.colorScheme.primary
                            isOnline -> OnlineEmerald
                            else -> AlertCoral
                        },
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isInit) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .widthIn(max = 240.dp)
                                .fillMaxWidth()
                                .height(4.dp),
                            color = ElectricCyan,
                            trackColor = ElectricCyan.copy(alpha = 0.16f),
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Verifying Gemini AI Logic & secure App Check…",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    } else if (startupState is StartupState.Ready) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (startupState.isOnline) Icons.Filled.Verified else Icons.Filled.CloudOff,
                                contentDescription = null,
                                tint = if (startupState.isOnline) OnlineEmerald else AlertCoral,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = startupState.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 290.dp)
                            )
                        }

                        if (!startupState.isOnline) {
                            Spacer(modifier = Modifier.height(28.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = onRetry,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ElectricCyan,
                                        contentColor = ObsidianBlack
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("startup_retry_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Retry", fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(
                                    onClick = onContinueOffline,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("startup_continue_offline_button")
                                ) {
                                    Text("Continue Offline")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = "PRIVACY-FIRST • NO API KEYS IN APK",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary.copy(alpha = 0.65f),
                        modifier = Modifier.alpha(0.85f)
                    )
                }
            }
        }
    }
}
