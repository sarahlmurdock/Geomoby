This app is built using the default Android project in Android Studio Otter 2 Feature Drop | 2025.2.2 Patch 1

This project can be run by opening it in Android Studio, downloading dependencies and then tapping the Play icon at the top of the screen to run it. This app produces a lot of logging to show that it is detecting devices in the background. Each time a Beacon is detected, it logs a message to “Log.d” with the tag “Geomoby”. This means there is a lot of logs but is the easiest way to show that the app continues to detect devices in the background


Notes:
This app is configured with the Android Studio defaults for a Jetpack Compose project. Android studio automatically added theme.xml and similar files that are not used. 

This app is written using a quick project approximation of MVVM. Dependency Injection and Application Lifecycle methods are NOT implemented. In my experience, these parts can be tricky to implement and debug even in new projects and can be a significant time sink that is beyond the scope of this project. 

Within a production app, the service would be started and controlled by the Application itself so it is Activity independent. The BLE Service and helper classes would also be implemented using a Singleton pattern and injected into Repositories and ViewModels as appropriate. 

This app uses a version of the Repository pattern, that is, the ViewModel itself is not directly accessing the service. Ideally, Repositories should be injected into ViewModels via Hilt, but to keep this app simple, it is created within the Activity and then passed into the ViewModel. The Repository is not created within the ViewModel itself as dependencies should not be instantiated directly within ViewModels as their lifecycles different from the general Activity and App lifecycle. 

With the above in mind, the general architecture of this app is as follows:

MainActivity -> MainActivityViewModel -> BLE Repository -> BLE Service

Permissions:
This app correctly asks for Permissions on the UI layer and will not start the background service if permissions are not granted. Due to this, there are @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN) annotations within the service, as it cannot be started without the permissions being granted. In a production app, the service should check for these permissions and handle them not being granted. This requires alot of error handling and would be outside the timeboxed scope of this task

Background Scanning Limitations:

The background BLE scanning in this app is implemented using a foreground service which continually scans even when the app is backgrounded or screen is off. 
The service is started with a persistent notification to prevent Android from throttling or killing the service when in the background.
Detected devices are emitted via a StateFlow to allow real-time updates in the UI.

Despite using modern APIs and architecture, there are still Android platform limitations that impact BLE background scanning:

- The Foreground Service helps to maintain BLE scanning, but Android enforces throttling when the app is not actively in the foreground, particularly when the screen is off or the app is not in use. Scan results may be delayed or suppressed.
- Manufacturers like Samsung, Xiaomi, and Huawei often implement aggressive battery optimisation. This can cause BLE scanning to be delayed or entirely suppressed in the background, making it unreliable in certain device environments. I have encountered this on my own phones and the battery optimisation needs to be turned off in order for scanning to work correctly. 
- On Android 13 (API 33) and above, additional restrictions are placed on foreground services. Apps must declare foregroundServiceType="connectedDevice" in the manifest and show a visible notification to maintain the service. Users can disable notifications or restrict background activity, causing scanning to be unreliable.


iBeacon Parsing:
I reused a parser that I have written previously using the iBeacon packet definition to complete this in the quickest time possible. In a production environment, I would probably use an external library for this to ensure simple compatibility if the format is to ever change or be expanded upon. 


RSSI Filter: The RSSI filter in this app is implemented on UI side. If the device’s RSSI value is greater than the slider value, then it is shown. For this application there is very little benefit to filtering at the service level as it would just increase complexity and potentially introduce bugs when a ui based implementation works fine. 




