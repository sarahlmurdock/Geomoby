package murdock.sarah.geomoby.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import murdock.sarah.geomoby.R
import murdock.sarah.geomoby.data.model.BleBeacon

@Composable
fun MainScreen(permissionsGranted: Boolean,
               devices: List<BleBeacon>,
               onStart: () -> Unit,
               onStop: () -> Unit) {

    var isScanning by remember {mutableStateOf(false)}

    var sliderEnabled by remember {mutableStateOf(false)}
    var sliderValue by remember { mutableStateOf(-90F) }

    Column(modifier = Modifier.fillMaxSize()
        .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = {
                if(isScanning) {
                    onStop()
                }
                else {
                    onStart()
                }
                isScanning = !isScanning
            }) {
                val text = if(isScanning) {
                    R.string.stop
                }
                else {
                    R.string.start
                }
                Text(stringResource(text) )
            }
        }

        Button(onClick = {sliderEnabled = !sliderEnabled},) {
            val text = if(sliderEnabled) {
                stringResource(R.string.disable_filtering)
            }
            else {
                stringResource(R.string.enable_filtering)
            }
            Text(text)
        }

        Row(modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            val minRange = -90F
            val maxRange = -40F

            Text(minRange.toString(),)

            Column(modifier = Modifier.weight(1F),) {

                if(sliderEnabled) {
                    Text(
                        sliderValue.toInt().toString(),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = minRange..maxRange,
                    enabled = sliderEnabled,
                )
            }

            Text(maxRange.toString()
            )
        }

        if(!permissionsGranted) {
            Text(
                text = stringResource(R.string.permissions_are_not_granted_so_no_devices_can_be_displayed),
                modifier = Modifier.padding(horizontal = 20.dp),
                textAlign = TextAlign.Center
            )
        }
        else {
            if(devices.count() == 0) {
                Text(stringResource(R.string.no_devices_found_you_may_need_to_press_start_scanning),
                    textAlign = TextAlign.Center)
            }
            else {
                BeaconView(devices, sliderEnabled, sliderValue.toInt())
            }
        }
    }
}

@Composable
private fun BeaconView(devices: List<BleBeacon>,
                       filterEnabled: Boolean,
                       filterValue: Int?) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        items(devices, key = { it.address }) { device ->
            if (!filterEnabled || device.rssi > filterValue!!) {
                BeaconItem(device)
            }
        }
    }
}

@Composable
fun BeaconItem(
    device: BleBeacon,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = device.name ?: stringResource(R.string.unknown_device),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)

                Text(
                    text = stringResource(R.string.dbm, device.rssi),
                    style = MaterialTheme.typography.bodyMedium,)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = device.address,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (device.isIBeacon) {
                Spacer(modifier = Modifier.height(8.dp))
                Spacer(modifier = Modifier.height(8.dp))

                Column {
                    InfoRow(label = stringResource(R.string.uuid), value = device.uuid ?: stringResource(R.string.dash))
                    InfoRow(label = stringResource(R.string.major), value = device.major?.toString() ?: stringResource(R.string.dash))
                    InfoRow(label = stringResource(R.string.minor), value = device.minor?.toString() ?: stringResource(R.string.dash))
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}