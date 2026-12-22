// SPDX-License-Identifier: GPL-3.0-only
package com.openautolink.app.input

/**
 * Manual cars never report VehicleGear PARK. Only gates parked connection choices, never driving restrictions.
 * Missing brake or speed data is not parked.
 */
internal object ManualTransmissionPark {
    private const val GEAR_REVERSE = 2
    private const val GEAR_DRIVE = 8

    fun isStationary(gearRaw: Int?, parkingBrake: Boolean?, speedKmh: Float?): Boolean =
        parkingBrake == true && speedKmh != null && kotlin.math.abs(speedKmh) < 0.5f &&
            gearRaw != GEAR_REVERSE && gearRaw != GEAR_DRIVE
}
