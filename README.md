# Nur Android Samples
This repository contains Android application project where demonstrating basic features of Nordic ID EXA readers.

- Device connection
- Device properties
- Barcode read
- RFID Inventory
- Tag Write
- Tag Trace 

You can download installation packet (APK) of this sample application into your phone from NurSampleAndroid/app/release/.
These simple samples will help you to develop your own Android app to communicate with Nordic ID devices and build sophisticate data collection applications.
## Creating the Android Studio project
Go trough these steps to learn how to create Android studio project with reader connectivity.
1. [Create project](1_CreateProject.md) Creating simple project including required libraries
2. [Event listener](2_EventListener.md) Add event listener for receiving events from NurApi.
3. [Device connection](3_Device_Connection.md) Connect reader into your application

## Resources
* Development kit [nur_sdk](https://github.com/NordicID/nur_sdk) with the latest [Java and Android libraries](https://github.com/NordicID/nur_sdk/tree/master/java)
* Nordic ID RFID Demo for Android [nur_tools_rfiddemo_android](https://github.com/NordicID/nur_tools_rfiddemo_android)

### Libraries in this project
| Library | Used for | Documentation | Release notes |
| --- | --- | --- | --- |
| nurapi | RFID and reader functions | [NurApi for Java](https://nordicid.github.io/nur_nurapi_java/) | [Release notes](https://github.com/NordicID/nur_sdk/blob/master/java/ReleaseNotes.txt) |
| nurapi-android | Connecting to readers on Android | [NurApi for Android](https://nordicid.github.io/nur_nurapi_android/) | [Release notes](https://github.com/NordicID/nur_sdk/blob/master/java/NurApiAndroid-ReleaseNotes.txt) |
| nurupdate | Firmware update on Android | [NurDeviceUpdate](https://nordicid.github.io/nur_update_android/) | [Release notes](https://github.com/NordicID/nur_sdk/blob/master/java/NurDeviceUpdate-ReleaseNotes.txt) |
| nidulib | Firmware update, used by nurupdate | [NiduLib](https://nordicid.github.io/nur_update_java/) | [Release notes](https://github.com/NordicID/nur_sdk/blob/master/java/NiduLib-ReleaseNotes.txt) |
| nursmartpair | Connecting to the nearest reader | | [Release notes](https://github.com/NordicID/nur_sdk/blob/master/java/NurSmartPair-ReleaseNotes.txt) |
| tdt | GS1 coded tags (included, not used by the sample yet) | [TDT](https://nordicid.github.io/nur_java_tdt/) | [Release notes](https://github.com/NordicID/nur_sdk/blob/master/java/TDT-ReleaseNotes.txt) |
