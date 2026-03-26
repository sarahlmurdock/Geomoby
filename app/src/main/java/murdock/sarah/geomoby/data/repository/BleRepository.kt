package murdock.sarah.geomoby.data.repository

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import androidx.annotation.RequiresPermission
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import murdock.sarah.geomoby.data.model.BleBeacon
import murdock.sarah.geomoby.service.BleScanService

class BleRepository() {

    private var bleService: BleScanService? = null

    //Ideally scope is passed in through hilt and managed externally
    private val bleScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    //List of detected devices
    //Use Flow as it is lifecycle independent and LiveData does not always post from the background
    private val _devices = MutableStateFlow<List<BleBeacon>>(emptyList())
    val devices: StateFlow<List<BleBeacon>> = _devices.asStateFlow()

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val localBinder = binder as BleScanService.LocalBinder
            bleService = localBinder.getService()

            bleScope.launch {
                bleService?.devices?.collect { list ->
                    _devices.value = list
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            bleService = null
        }
    }

    fun bindService(context: Context) {
        val intent = Intent(context, BleScanService::class.java)

        //Start service differently depending on SDK ver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun unbindService(context: Context) {
        bleService?.stopScan()
        bleService?.unBindService()
        context.unbindService(serviceConnection)
        bleScope.cancel()
    }

    fun startScan() {
        bleService?.startScan()
    }

    fun stopScan() {
        bleService?.stopScan()
    }
}