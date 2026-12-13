package com.example.baenhi.presentation.common

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

/**
 * One motion language for the whole app (Material 3 expressive, but light):
 * - entrances fade + rise + settle with a soft spring, staggered by index;
 * - presses scale down a touch and spring back;
 * - nothing loops forever, so low-end phones stay smooth and battery stays put.
 */
object AppMotion {
    /** Soft settle used by entrances and indicator movement. */
    fun <T> settle() = spring<T>(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)

    /** Playful overshoot for toggles and the selected tab icon. */
    fun <T> bounce() = spring<T>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)

    /** Quick fade used by screen transitions. */
    fun <T> fade() = tween<T>(durationMillis = 220)

    const val STAGGER_MS = 45L
    const val STAGGER_MAX_MS = 360L
}

/**
 * Staggered entrance: content fades in, rises 18px and settles from 97% scale.
 * [index] orders siblings (0, 1, 2, …); the delay is capped so long lists
 * never keep the user waiting. Runs once per composition of the item.
 */
@Composable
fun Modifier.entrance(index: Int = 0): Modifier {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (index > 0) delay((index * AppMotion.STAGGER_MS).coerceAtMost(AppMotion.STAGGER_MAX_MS))
        shown = true
    }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = AppMotion.settle(),
        label = "entrance"
    )
    return this.graphicsLayer {
        alpha = progress.coerceIn(0f, 1f)
        translationY = (1f - progress) * 42f
        val scale = 0.97f + 0.03f * progress
        scaleX = scale
        scaleY = scale
    }
}

/** Press feedback: scales to [pressedScale] while [interactionSource] is pressed. */
@Composable
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.965f
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = AppMotion.bounce(),
        label = "pressScale"
    )
    return this.graphicsLayer { scaleX = scale; scaleY = scale }
}
