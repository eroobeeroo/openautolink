package com.openautolink.app.carplay

import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class BluetoothStartupRetryTest {
    private fun retry(elapsed: Long = 1_500, stage: String = "rfcomm", failure: Exception? = IOException(), prepared: Boolean = false) =
        BluetoothStartupRetry.shouldRetry(elapsed, stage, failure, prepared)

    @Test fun `only an early bluetooth connect failure is retried`() {
        assertTrue(retry())
        assertTrue(retry(elapsed = 40_000))
        assertFalse(retry(elapsed = BluetoothStartupRetry.WINDOW_MS))
        assertFalse(retry(stage = "bootstrap-identification"))
        assertFalse(retry(stage = "bootstrap-authentication"))
        assertFalse(retry(failure = IllegalStateException()))
        assertFalse(retry(failure = null))
        assertFalse(retry(prepared = true))
    }
}
