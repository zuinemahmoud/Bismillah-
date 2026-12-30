package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay

/**
 * Lifecycle-aware wall-clock ticker that updates immediately when the screen enters STARTED
 * and completely suspends when backgrounded/screen-off to eliminate wasted CPU & battery drain.
 */
@Composable
fun rememberLifecycleTimeMillis(intervalMs: Long = 1_000L): Long {
    val safeInterval = intervalMs.coerceAtLeast(250L)
    val lifecycleOwner = LocalLifecycleOwner.current
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(lifecycleOwner, safeInterval) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                nowMs = System.currentTimeMillis()
                delay(safeInterval)
            }
        }
    }
    return nowMs
}
