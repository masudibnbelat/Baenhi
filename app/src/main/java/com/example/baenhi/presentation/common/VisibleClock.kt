package com.example.baenhi.presentation.common

import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import java.time.LocalDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/** Refresh immediately on resume, then align to wall-clock boundaries. */
@Composable
fun visibleClock(seconds: Boolean = false): State<LocalDateTime> {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val period = if (seconds) 1000L else 60000L
    return produceState(LocalDateTime.now(), lifecycle, period) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                value = LocalDateTime.now()
                delay(period - System.currentTimeMillis() % period)
            }
        }
    }
}
