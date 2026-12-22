package com.openautolink.app.ui.components

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
import com.openautolink.app.ui.projection.ProjectionUiState
import com.openautolink.app.ui.testing.createOalComposeRule
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.ConscryptMode

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [32], qualifiers = "w1200dp-h900dp-mdpi")
@ConscryptMode(ConscryptMode.Mode.OFF)
class CarPlayLogoHideTest {
    @get:Rule val compose = createOalComposeRule()
    private val active = mutableStateOf(true)
    private var holds = 0

    @Before fun clear() {
        RuntimeEnvironment.getApplication().getSharedPreferences("overlay_positions", Context.MODE_PRIVATE)
            .edit().clear().commit()
        RuntimeEnvironment.getApplication().getSharedPreferences("overlay_onboarding", Context.MODE_PRIVATE)
            .edit().clear().putBoolean("menu_drag_hint_dismissed", true).commit()
    }

    private fun show(autoHide: Boolean) = compose.setContent {
        var request by remember { mutableIntStateOf(0) }
        MaterialTheme {
            Box(Modifier.size(900.dp, 400.dp).threeFingerHold { holds++; request++ }.testTag("viewport")) {
                ProjectionOverlayControls(ProjectionUiState(overlayButtonAutoHide = autoHide), {}, {}, null,
                    allowFullScreenPosition = true, autoHideActive = active.value, menuRequest = request)
            }
        }
    }

    private fun touch(fingers: Int, holdMs: Long) = compose.onNodeWithTag("viewport").performTouchInput {
        repeat(fingers) { down(it, Offset(100f + it * 60f, 100f)) }
        advanceEventTime(holdMs)
        repeat(fingers) { updatePointerBy(it, Offset(0f, 0f)) }
        move()
        repeat(fingers) { up(it) }
    }

    @Test fun `hidden logo is reachable with a three finger hold and returns when video stops`() {
        show(autoHide = true)
        compose.onNodeWithTag("settingsButton").assertExists()
        compose.mainClock.advanceTimeBy(LOGO_AUTO_HIDE_MS + 500)
        compose.onNodeWithTag("settingsButton").assertDoesNotExist()
        touch(3, THREE_FINGER_HOLD_MS + 300)
        compose.onNodeWithTag("overlayRecoveryAction:Settings").assertExists()
        compose.onNodeWithTag("overlayRecoveryAction:Restore button positions").assertExists()
        compose.runOnIdle { active.value = false }
        compose.onNodeWithTag("settingsButton").assertExists()
    }

    @Test fun `default keeps the logo and ordinary touches never open the menu`() {
        show(autoHide = false)
        compose.mainClock.advanceTimeBy(LOGO_AUTO_HIDE_MS + 500)
        compose.onNodeWithTag("settingsButton").assertExists()
        touch(2, THREE_FINGER_HOLD_MS + 300)
        touch(3, 200)
        compose.runOnIdle { assertEquals(0, holds) }
        compose.onNodeWithTag("overlayRecoveryScroll").assertDoesNotExist()
    }
}
