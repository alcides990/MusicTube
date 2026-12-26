/*
 * SPDX-FileCopyrightText: 2026 MusicTube contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Network state observer used by MusicTube playback recovery.
 */
package org.schabi.newpipe.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import java.util.concurrent.CopyOnWriteArraySet

/**
 * Observes validated Internet connectivity without polling.
 *
 * Listeners are notified when the device gains or loses validated Internet access.
 * This observer deliberately does not switch playback sources itself: the player must
 * verify that a matching, complete local download exists before attempting a fallback.
 */
object NetworkMonitor {
    fun interface Listener {
        fun onConnectivityChanged(isOnline: Boolean)
    }

    private val listeners = CopyOnWriteArraySet<Listener>()

    @Volatile
    var isOnline: Boolean = false
        private set

    @Volatile
    private var registered = false

    private var connectivityManager: ConnectivityManager? = null

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refreshState()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            refreshState()
        }

        override fun onLost(network: Network) {
            refreshState()
        }
    }

    @Synchronized
    fun start(context: Context) {
        if (registered) return
        val manager = context.applicationContext
            .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        connectivityManager = manager
        isOnline = hasValidatedInternet(manager)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                manager.registerDefaultNetworkCallback(callback)
            } else {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                manager.registerNetworkCallback(request, callback)
            }
            registered = true
        } catch (_: RuntimeException) {
            connectivityManager = null
        }
    }

    fun addListener(listener: Listener) {
        listeners.add(listener)
        listener.onConnectivityChanged(isOnline)
    }

    fun removeListener(listener: Listener) {
        listeners.remove(listener)
    }

    private fun refreshState() {
        val manager = connectivityManager ?: return
        val online = hasValidatedInternet(manager)
        if (online == isOnline) return
        isOnline = online
        listeners.forEach { listener ->
            runCatching { listener.onConnectivityChanged(online) }
        }
    }

    @Suppress("DEPRECATION")
    private fun hasValidatedInternet(manager: ConnectivityManager): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = manager.activeNetwork ?: return false
            val capabilities = manager.getNetworkCapabilities(network) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            manager.activeNetworkInfo?.isConnected == true
        }
    }
}
