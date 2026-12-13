package com.example.baenhi.presentation.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Sun icon using the user requested 🌞 / ☀️ emojis
 */
@Composable
fun RealisticSunIcon(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "🌞",
            fontSize = (size.value * 0.72f).sp
        )
    }
}

/**
 * Moon icon using the user requested 🌕 / 🌑 emojis
 */
@Composable
fun RealisticMoonIcon(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "🌕",
            fontSize = (size.value * 0.72f).sp
        )
    }
}

/**
 * Combined Sun & Moon badge for cards using 🌞 and 🌕
 */
@Composable
fun RealisticSunMoonBadge(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "🌞",
                fontSize = (size.value * 0.58f).sp
            )
            Text(
                text = "🌕",
                fontSize = (size.value * 0.58f).sp
            )
        }
    }
}

/**
 * Sunrise Icon using 🌞
 */
@Composable
fun RealisticSunriseIcon(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "🌞",
            fontSize = (size.value * 0.82f).sp
        )
    }
}

/**
 * Sunset Icon using ☀️
 */
@Composable
fun RealisticSunsetIcon(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "☀️",
            fontSize = (size.value * 0.82f).sp
        )
    }
}

