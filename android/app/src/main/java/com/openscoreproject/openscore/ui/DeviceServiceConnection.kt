package com.openscoreproject.openscore.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log
import com.openscoreproject.openscore.features.soundcoredevice.service.ConnectionStatus
import com.openscoreproject.openscore.features.soundcoredevice.service.DeviceService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DeviceServiceConnection : ServiceConnection {
    companion object {
        private const val TAG = "DeviceServiceConnection"
    }

    val connectionStatusFlow = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Disconnected)
    private var serviceConnectionScope: CoroutineScope? = null
    private var service: DeviceService? = null

    val isBound: Boolean
        get() = service != null

    /**
     * Binds to the device service. Does nothing if already connected to it.
     * The bound state is derived from the live service reference, so it can never go
     * stale when the service stops itself (e.g. when the earbuds disconnect).
     */
    fun bind(context: Context, intent: Intent): Boolean {
        if (service != null) {
            return true
        }
        return try {
            val bound = context.bindService(intent, this, 0)
            Log.d(TAG, "bind -> $bound")
            bound
        } catch (ex: SecurityException) {
            Log.e(TAG, "failed to bind service", ex)
            false
        }
    }

    fun unbind(context: Context) {
        try {
            context.unbindService(this)
        } catch (ex: IllegalArgumentException) {
            // Not registered, for example because the binding already died with the service.
            Log.d(TAG, "unbind: service was not registered")
        }
        onUnbound()
    }

    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
        Log.d(TAG, "onServiceConnected")
        val myServiceBinder = binder as DeviceService.MyBinder
        val service = myServiceBinder.getService()
        this.service = service

        serviceConnectionScope?.cancel()
        serviceConnectionScope = CoroutineScope(Job() + Dispatchers.Main)

        serviceConnectionScope?.launch {
            service.connectionStatusFlow.first { it is ConnectionStatus.Disconnected }
            connectionStatusFlow.value = ConnectionStatus.Disconnected
        }
        serviceConnectionScope?.launch {
            service.connectionStatusFlow.collectLatest { connectionStatus ->
                this@DeviceServiceConnection.connectionStatusFlow.value = connectionStatus
            }
        }
    }

    override fun onBindingDied(name: ComponentName?) {
        Log.d(TAG, "onBindingDied")
        onServiceDisconnected(name)
    }

    override fun onNullBinding(name: ComponentName?) {
        Log.d(TAG, "onNullBinding")
        onServiceDisconnected(name)
    }

    override fun onServiceDisconnected(name: ComponentName?) {
        Log.d(TAG, "onServiceDisconnected")
        serviceConnectionScope?.cancel()
        serviceConnectionScope = null
        service = null
        connectionStatusFlow.value = ConnectionStatus.Disconnected
    }

    /** Called after the client explicitly unbinds; no callback is delivered in that case. */
    fun onUnbound() {
        Log.d(TAG, "onUnbound")
        serviceConnectionScope?.cancel()
        serviceConnectionScope = null
        service = null
        connectionStatusFlow.value = ConnectionStatus.Disconnected
    }

    /** Asks the service to close the device connection, if it is still alive. */
    fun disconnect() {
        val service = service
        Log.d(TAG, "disconnect service=${service != null}")
        service?.disconnect()
    }
}
