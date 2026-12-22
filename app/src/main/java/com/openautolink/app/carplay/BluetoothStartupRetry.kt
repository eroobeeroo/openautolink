package com.openautolink.app.carplay

/**
 * At vehicle start the adapter reports ready before the paired phone answers, so the first RFCOMM
 * connect can fail within seconds. Only that transport failure is retried, for a bounded window.
 * Identification, authentication and one-use prepared links keep their existing single attempt.
 */
internal object BluetoothStartupRetry {
    const val WINDOW_MS = 45_000L
    const val PAUSE_MS = 2_500L

    fun shouldRetry(elapsedMs: Long, stage: String, failure: Exception?, preparedLink: Boolean): Boolean =
        !preparedLink && stage == "rfcomm" && failure is java.io.IOException &&
            elapsedMs in 0 until WINDOW_MS - PAUSE_MS
}
