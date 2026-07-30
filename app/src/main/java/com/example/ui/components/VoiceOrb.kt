package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AccentPink
import com.example.ui.theme.PrimaryCyan
import com.example.ui.theme.SecondaryPurple

@Composable
fun VoiceOrb(
    isListening: Boolean,
    isSpeaking: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isListening || isSpeaking) 1.25f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 600 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val auraScale by infiniteTransition.animateFloat(
        initialValue = 1.1f,
        targetValue = if (isListening || isSpeaking) 1.5f else 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 800 else 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraScale"
    )

    val orbGradient = when {
        isListening -> listOf(PrimaryCyan, SecondaryPurple, AccentPink)
        isSpeaking -> listOf(SecondaryPurple, PrimaryCyan, Color(0xFF38BDF8))
        else -> listOf(PrimaryCyan.copy(alpha = 0.8f), SecondaryPurple.copy(alpha = 0.8f))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .testTag("voice_orb_container")
            .size(140.dp)
            .clickable { onClick() }
    ) {
        // Outer pulsing ring
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(auraScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            if (isListening) PrimaryCyan.copy(alpha = 0.35f) else SecondaryPurple.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Inner glowing sphere
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(90.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(Brush.linearGradient(orbGradient))
                .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                .padding(16.dp)
        ) {
            val icon = when {
                isSpeaking -> Icons.Default.VolumeUp
                isListening -> Icons.Default.Mic
                else -> Icons.Default.Mic
            }

            Icon(
                imageVector = icon,
                contentDescription = "Voice Assistant Trigger",
                tint = Color.White,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}
