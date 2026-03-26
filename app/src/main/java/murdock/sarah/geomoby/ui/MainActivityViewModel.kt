package murdock.sarah.geomoby.ui

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import murdock.sarah.geomoby.data.model.BleBeacon
import murdock.sarah.geomoby.data.repository.BleRepository

class MainActivityViewModel(private val bleRepository: BleRepository) : ViewModel() {
    val devices: StateFlow<List<BleBeacon>> = bleRepository.devices

    private val _permissionGranted: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val permissionGranted: StateFlow<Boolean> = _permissionGranted

    fun setPermissionGranted(permission: Boolean) {
        _permissionGranted.value = permission
    }

    //These methods should be in the Application and managed independently of this activity
    fun bindService(context: Context) {
        bleRepository.bindService(context)
    }

    fun unbindService(context: Context) {
        bleRepository.unbindService(context)
    }

    fun startScan() {
        bleRepository.startScan()
    }

    fun stopScan() {
        bleRepository.stopScan()
    }
}