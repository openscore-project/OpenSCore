package com.openscoreproject.openscore.ui

import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import com.openscoreproject.openscore.features.soundcoredevice.service.ConnectionStatus
import com.openscoreproject.openscore.features.soundcoredevice.service.DeviceService
import java.lang.ref.WeakReference
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DeviceServiceConnection : ServiceConnection {
    val connectionStatusFlow = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Disconnected)
    private var serviceConnectionScope: CoroutineScope? = null
    private var service: WeakReference<DeviceService>? = null

    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
        val myServiceBinder = binder as DeviceService.MyBinder
        val service = myServiceBinder.getService()
        this.service = WeakReference(service)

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
        onServiceDisconnected(name)
    }

    override fun onNullBinding(name: ComponentName?) {
        onServiceDisconnected(name)
    }

    override fun onServiceDisconnected(name: ComponentName?) {
        serviceConnectionScope?.cancel()
        serviceConnectionScope = null
        this.service = null
        connectionStatusFlow.value = ConnectionStatus.Disconnected
    }

    /** Called after the client explicitly unbinds; no callback is delivered in that case. */
    fun onUnbound() {
        serviceConnectionScope?.cancel()
        serviceConnectionScope = null
        service = null
        connectionStatusFlow.value = ConnectionStatus.Disconnected
    }
}
