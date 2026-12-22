// SPDX-License-Identifier: GPL-3.0-only
package com.openautolink.app.carplay

import com.openautolink.carplaylab.network.ReceiverPorts
import java.net.Inet4Address
import java.net.InetAddress

/** Bounded ports for an explicitly configured car hotspot, not a universal vehicle firewall profile. */
internal object CarHotspotPorts {
    /** Do not reinterpret saved typed endpoints. Network selection still validates both literally. */
    fun family(saved: String, sharedWifi: Boolean, local: String, peer: String): String = when {
        sharedWifi || saved != "auto" -> saved
        ':' in local.substringBefore('%') || ':' in peer.substringBefore('%') -> "ipv6"
        else -> "ipv4"
    }

    fun plan(local: InetAddress, sharedWifi: Boolean): ReceiverPorts? {
        if (sharedWifi) return null
        // PR #245 reports reachable TCP ports on both families but only qualifies IPv4 UDP.
        // Initial SETUP always advertises a timing UDP socket. Don't claim an IPv6-only plan works.
        require(local is Inet4Address) { "Car hotspot port policy requires IPv4; IPv6 UDP ports are unqualified" }
        return ReceiverPorts(local, control = 7000,
            tcp = listOf(5000, 5001, 6030, 6031, 30514, 30515, 1935),
            udp = listOf(5020, 6000, 6003, 6004, 6011),
            // Vehicles with factory CarPlay can keep :7000 bound even with CarPlay switched off. The
            // endpoint offer carries the actual bound port, so reuse ports already reported reachable.
            controlFallbacks = listOf(1935, 30515))
    }
}
