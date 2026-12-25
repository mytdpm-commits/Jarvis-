package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalUltronAccent

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color? = null,
    backgroundColor: Color = GlassSurface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val accent = LocalUltronAccent.current
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveBorder = borderColor ?: accent.primary.copy(alpha = 0.28f)

    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        backgroundColor.copy(alpha = 0.88f),
                        backgroundColor.copy(alpha = 0.68f)
                    )
                )
            )
            .border(
                BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            effectiveBorder,
                            accent.secondary.copy(alpha = 0.14f),
                            effectiveBorder.copy(alpha = 0.55f)
                        )
                    )
                ),
                shape = shape
            )
            .then(clickModifier)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun StatusPill(
    label: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(50)
    val pillContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(dotColor.copy(alpha = 0.14f))
                .border(1.dp, dotColor.copy(alpha = 0.45f), shape)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(dotColor)
                        .padding(3.5.dp)
                )
                androidx.compose.material3.Text(
                    text = label,
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                    color = dotColor
                )
            }
        }
    }

    if (onClick != null) {
        Box(
            modifier = modifier
                .minimumInteractiveComponentSize()
                .clickable(onClick = onClick),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            pillContent()
        }
    } else {
        Box(modifier = modifier, contentAlignment = androidx.compose.ui.Alignment.Center) {
            pillContent()
        }
    }
}

@Composable
fun GlassSurfaceBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = LocalUltronAccent.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(GlassSurface.copy(alpha = 0.76f))
            .border(1.dp, borderColor ?: accent.primary.copy(alpha = 0.25f), shape),
        content = content
    )
}
