package murdock.sarah.geomoby.service

import android.Manifest
import android.app.*
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.*
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import murdock.sarah.geomoby.data.model.BleBeacon
import murdock.sarah.geomoby.data.model.toBeacon

class BleScanService : Service() {

    companion object {
        private const val TAG = "Geomoby"
        private const val NOTIFICATION_CHANNEL_ID = "ble_scan_channel"
        private const val NOTIFICATION_ID = 1
    }

    private val binder = LocalBinder()

    inner class LocalBinder : Binder() {
        fun getService(): BleScanService = this@BleScanService
    }

    private val scope = CoroutineScope(Dispatchers.IO)

    //Scan results
    private val _devices = MutableStateFlow<List<BleBeacon>>(emptyList())
    val devices: StateFlow<List<BleBeacon>> = _devices

    private var isScanning = false

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = getSystemService(BluetoothManager::class.java)
        manager?.adapter
    }

    private val scanner: BluetoothLeScanner?
        get() = bluetoothAdapter?.bluetoothLeScanner

    private val deviceMap = mutableMapOf<String, BleBeacon>()

    private val scanCallback = object : ScanCallback() {
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            if (result != null) {

                val beacon = result.toBeacon()

                Log.d(TAG, "Beacon Detected " + beacon.uuid)

                deviceMap[beacon.address] = beacon

                scope.launch {
                    //Emit devices to listening repository
                    _devices.emit(deviceMap.values.toList())
                }
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "Scan failed with errorCode: $errorCode")
            isScanning = false
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification("Scanning for BLE devices"))
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    fun startScan() {
        if (!isScanning) {
            val adapter = bluetoothAdapter

            if (adapter == null || !adapter.isEnabled) {
                Log.e(TAG, "Bluetooth is disabled or unavailable")
                return
            }

            val scanner = adapter.bluetoothLeScanner
            if (scanner == null) {
                Log.e(TAG, "Bluetooth LE Scanner unavailable")
                return
            }

            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()

            scanner.startScan(null, settings, scanCallback)
            isScanning = true

            Log.d(TAG, "BLE scan started")
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    fun stopScan() {
        if (isScanning) {
            scanner?.stopScan(scanCallback)
            isScanning = false
            Log.d(TAG, "BLE scan stopped")
        }
    }

    fun unBindService() {
        _devices.value = emptyList()
    }

    private fun buildNotification(content: String): Notification {
        val intent = Intent(this, Class.forName("murdock.sarah.geomoby.ui.MainActivity"))
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("BLE Scanner")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "BLE Scanning",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}