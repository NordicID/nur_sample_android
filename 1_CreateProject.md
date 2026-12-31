# Creating new Android Studio project  
Step by step instruction to build "Hello world" type of Android studio project with libraries needed.  
* **nurapi** Java library for RFID and transport operations.  
* **nurapi-android** for Android and device specific operations like BLE and USB connectivity. Brings **nurapi** with it.  
* **nursmartpair** (*optional*) for easy connection into nearest reader.  
* **nurupdate** (*optional*) for updating the firmware of the reader.  
* **tdt** (*optional*) library for dealing with GS1 coded tags  

The libraries are in the Maven repository of [nur_sdk](https://github.com/NordicID/nur_sdk/tree/master/java). Gradle downloads them, so there are no files to copy.  
### Create new project  
1. Open Android Studio and create a new project with "Empty Views Activity" and language Java. SDK version must be 21 or higher.  
2. Add the Nordic ID Maven repository to `settings.gradle`. No login is needed.  
````
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven {
            url 'https://raw.githubusercontent.com/NordicID/nur_sdk/master/java/maven'
            content { includeGroup 'com.nordicid' }
        }
    }
}
````
3. Add the libraries to `app/build.gradle`  
````
dependencies {
    implementation 'com.nordicid:nurapi-android:3.0.0'

    // Optional
    implementation 'com.nordicid:nursmartpair:1.1.0'
    implementation 'com.nordicid:tdt:2.0.0'
    implementation 'com.nordicid:nurupdate:2.0.0'
    implementation 'no.nordicsemi.android:dfu:2.5.0' // always needed with nurupdate
}
````
4. If you added **nurupdate**, add these permissions to `app/src/main/AndroidManifest.xml`. The firmware update of older accessories runs in a foreground service. The libraries do not add these permissions for you.  
````
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE" />
    ...
</manifest>
````
5. Sync the project with Gradle files  
### Modify activity  
1. Open text view of activity_main.xml  
2. Add row: "android:id="@+id/id_hello_nur" after <TextView row  
3. Modify MainActivity.java  as below and RUN  
4. Build and run project. You should see NurApi version number middle of the screen.  
````  
import android.widget.TextView;  
import com.nordicid.nurapi.*;   
public class MainActivity extends AppCompatActivity {   
 private TextView helloNurText;        
           @Override  
 protected void onCreate(Bundle savedInstanceState) {              super.onCreate(savedInstanceState);  
 setContentView(R.layout.activity_main);     
           NurApi mApi = new NurApi();    
    
           helloNurText = (TextView)findViewById(R.id.id\_hello\_nur);    
           helloNurText.setText("Hello NurApi\\nVersion:" \+ mApi.getFileVersion());    
} } ````  
  
# Using the API in your application   
The API has actually two parts - The NurApi that is same for all Java applications and on top of that is the NurApiAndroid that connects to the reader on Android. The accessory extension of NurApi has features such as battery information and barcode scanning.  
  
In your app declare the API instance and the accessory extension. The latter takes the API as its parameter:  
````  
private NurApi mApi = new NurApi();  
private AccessoryExtension mExtension = new AccessoryExtension(mApi);  
````  
Next: [Event listener](2_EventListener.md) Add event listener for receiving events from NurApi.