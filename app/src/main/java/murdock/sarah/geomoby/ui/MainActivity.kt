package murdock.sarah.geomoby.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import murdock.sarah.geomoby.data.repository.BleRepository

//Quick ViewModel factory in lieu of hilt implementation
class MyViewModelFactory(private val bleRepository: BleRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainActivityViewModel(bleRepository) as T
    }
}

class MainActivity : ComponentActivity() {
    //This should be a singleton managed by hilt etc and activity independent
    //For now it is in the Activity so it obeys lifecycle correctly
    //Do not access this from the Activity, only access through ViewModel
    private val bleRepository = BleRepository()

    private val viewModel: MainActivityViewModel by viewModels { MyViewModelFactory(bleRepository) }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            if(it.values.contains(false)) {
                //One or more permissions are not granted
                viewModel.setPermissionGranted(false)
            }
            else {
                viewModel.setPermissionGranted(true)
                viewModel.bindService(this)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //check permissions on each launch
        requestPermissions()

        setContent {
            MaterialTheme {
                val devices by viewModel.devices.collectAsState()
                val permissionsGranted by viewModel.permissionGranted.collectAsState()

                MainScreen(
                    devices = devices,
                    onStart = { viewModel.startScan() },
                    onStop = {  viewModel.stopScan() },
                    permissionsGranted = permissionsGranted
                )
            }
        }
    }

    private fun requestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }

        permissionLauncher.launch(permissions.toTypedArray())
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.stopScan()
        viewModel.unbindService(this)
        Log.d("Geomoby", "Activity Destroyed")
    }
}

