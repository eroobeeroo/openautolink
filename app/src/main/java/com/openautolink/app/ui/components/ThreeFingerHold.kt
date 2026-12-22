package com.openautolink.app.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

internal const val THREE_FINGER_HOLD_MS = 800L

/** Observes only; never consumes, so projected touch behavior is unchanged. */
internal fun Modifier.threeFingerHold(onHold: () -> Unit): Modifier = composed {
    val current by rememberUpdatedState(onHold)
    pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var fired = false
            do {
                var event = awaitPointerEvent(PointerEventPass.Initial)
                if (!fired && event.changes.count { it.pressed } >= 3) {
                    val released = withTimeoutOrNull(THREE_FINGER_HOLD_MS) {
                        do { event = awaitPointerEvent(PointerEventPass.Initial) }
                        while (event.changes.count { it.pressed } >= 3)
                        true
                    }
                    if (released == null) { fired = true; current() }
                }
            } while (event.changes.any { it.pressed })
        }
    }
}
