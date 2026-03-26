package murdock.sarah.geomoby.data.model

import android.Manifest
import android.bluetooth.le.ScanRecord
import android.bluetooth.le.ScanResult
import androidx.annotation.RequiresPermission
import java.util.UUID

data class IBeacon(val uuid: String? = null,
                   val major: Int? = null,
                   val minor: Int? = null)

data class BleBeacon(
    val name: String?,
    val address: String,
    val rssi: Int,
    val uuid: String? = null,
    val major: Int? = null,
    val minor: Int? = null,
    val isIBeacon: Boolean = false
)

/*
iBeacon Packet
Bytes 0-2 (Prefix/Preamble): 02 01 1A (general BLE advertising data) and FF (Manufacturer Specific).
Bytes 4-5 (Company Identifier): 4C 00 (Apple's Company ID).
Bytes 6-7 (iBeacon Identifier): 02 15 (iBeacon type and length indicator).
Bytes 8-23 (Proximity UUID): The 16-byte (128-bit) unique identifier for the beacon's group.
Bytes 24-25 (Major): A 2-byte integer used to further group beacons within the same UUID.
Bytes 26-27 (Minor): A 2-byte integer used to identify a specific beacon within a major group.
Byte 28 (TX Power): A 1-byte signed integer that indicates the measured RSSI at 1 meter, used for distance calculations
 */

fun ScanRecord.toIBeacon(): IBeacon {
    val bytes = this.bytes

    val uuidBytes = bytes.sliceArray(2..17)
    val major = (bytes[18].toInt() shl 8) or (bytes[19].toInt() and 0xFF)
    val minor = (bytes[20].toInt() shl 8) or (bytes[21].toInt() and 0xFF)

    val uuid = UUID.nameUUIDFromBytes(uuidBytes).toString()

    return IBeacon(
        uuid = uuid,
        major = major,
        minor = minor
    )
}

@RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
fun ScanResult.toBeacon(): BleBeacon {

    val iBeacon = this.scanRecord?.toIBeacon()

    return BleBeacon(
        name = this.device.name,
        address = this.device.address,
        rssi = this.rssi,
        uuid = iBeacon?.uuid,
        major = iBeacon?.major,
        minor = iBeacon?.minor,
        isIBeacon = iBeacon != null
    )
}