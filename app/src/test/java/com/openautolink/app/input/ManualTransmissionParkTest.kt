// SPDX-License-Identifier: GPL-3.0-only
package com.openautolink.app.input

import org.junit.Assert.*
import org.junit.Test

class ManualTransmissionParkTest {
    @Test fun parkingBrakeCountsOnlyWhileStationaryAndOutOfDrive() {
        for (gear in listOf(null, 0, 1, 16)) assertTrue(ManualTransmissionPark.isStationary(gear, true, 0f))
        assertFalse(ManualTransmissionPark.isStationary(1, false, 0f))
        assertFalse(ManualTransmissionPark.isStationary(1, null, 0f))
        assertFalse(ManualTransmissionPark.isStationary(1, true, null))
        assertFalse(ManualTransmissionPark.isStationary(1, true, 5f))
        assertFalse(ManualTransmissionPark.isStationary(2, true, 0f))
        assertFalse(ManualTransmissionPark.isStationary(8, true, 0f))
    }
}
