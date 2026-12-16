package com.sabityildizlar.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.ui.theme.CosmoGold
import com.sabityildizlar.app.ui.theme.NeonCyan

/** Small blinking/pulsing indicator — tap toggles random mode. No explanatory copy. */
@Composable
fun RandomPulseToggle(
    active: Boolean,
    contentDescription: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "randomPulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val alpha by infinite.animateFloat(
        initialValue = if (active) 0.55f else 0.35f,
        targetValue = if (active) 1f else 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    val color = if (active) CosmoGold else NeonCyan
    Box(
        modifier = modifier
            .size(18.dp)
            .scale(if (active) pulse else 1f)
            .semantics { this.contentDescription = contentDescription }
            .border(1.2.dp, color.copy(alpha = alpha), CircleShape)
            .background(color.copy(alpha = if (active) 0.55f else 0.18f), CircleShape)
            .clickable(role = Role.Button, onClick = onToggle)
    )
}
