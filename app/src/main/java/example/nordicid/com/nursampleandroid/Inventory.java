package example.nordicid.com.nursampleandroid;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.core.content.ContextCompat;

import com.nordicid.nurapi.*;

public class Inventory extends AppCompatActivity {

    public static final String TAG = "NUR_SAMPLE";

    //Handles of these will be fetch from MainActivity
    private NurApi mNurApi;
    private static AccessoryExtension mAccExt;

    //UI
    private TextView mResultTextView;
    private TextView mStatusTextView;
    private TextView mEPCTextView;
    private ToggleButton mInvStreamButton;

    //These values will be shown in the UI
    private String mUiStatusMsg;
    private String mUiResultMsg;
    private String mUiEpcMsg;
    private Badge mUiStatusBadge;
    private int mUiResultColor; //Color resource id

    //True while inventory stream is wanted to be on. Started from the UI button, trigger button or ToF sensor
    private boolean mStreaming;

    //This demo (Inventory stream) just counts different tags found
    private int mTagsAddedCounter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        //Get NurApi and Accessory handles from MainActivity
        mNurApi = MainActivity.GetNurApi();
        mAccExt = MainActivity.GetAccessoryExtensionApi();

        //Set event listener for this activity
        mNurApi.setListener(mNurApiEventListener);

        mResultTextView = (TextView)findViewById(R.id.text_result);
        mStatusTextView = (TextView)findViewById(R.id.text_status);
        mEPCTextView = (TextView)findViewById(R.id.text_epc);

        mInvStreamButton = (ToggleButton)findViewById(R.id.toggleButtonInvStream);

        mStreaming = false;
        mTagsAddedCounter = 0;

        //If accessories are available, inventory can be started also from trigger button of the reader
        TextView mStreamHelp = (TextView)findViewById(R.id.text_stream_help);
        mStreamHelp.setText(MainActivity.IsAccessorySupported() ? R.string.inventory_stream_help_trigger : R.string.inventory_stream_help_button);

        mInvStreamButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (mStreaming)
                    StopInventoryStream();
                else
                    StartInventoryStream();
                showOnUI();
            }
        });
    }

    /**
     * Show UI items
     */
    private void showOnUI() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mResultTextView.setText(mUiResultMsg);
                mResultTextView.setTextColor(ContextCompat.getColor(Inventory.this, mUiResultColor));
                mUiStatusBadge.show(mStatusTextView, mUiStatusMsg);
                mEPCTextView.setText(mUiEpcMsg);
                mInvStreamButton.setChecked(mStreaming); //Trigger button may have changed the state
            }
        });
    }

    /**
     * Set status to be shown. Call showOnUI() after this.
     */
    private void setStatus(Badge badge, String msg) {
        mUiStatusBadge = badge;
        mUiStatusMsg = msg;
    }

    private void setResult(int colorResId, String msg) {
        mUiResultColor = colorResId;
        mUiResultMsg = msg;
    }


    @Override
    protected void onStart() {
        super.onStart();
        Log.i(TAG, "Inventory onStart ");
        mUiEpcMsg = getString(R.string.empty_value);
        setResult(R.color.fg_primary, getString(R.string.inventory_tags, 0));
        setStatus(Badge.NEUTRAL, getString(R.string.inventory_wait_buttonpress));
        showOnUI();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.i(TAG, "Inventory onStop ");
        //Do not leave the reader streaming when going out from this activity
        if (mStreaming)
            StopInventoryStream();
    }

    /**
     * Start inventory streaming. After this you can receive InventoryStream events.
     * Inventory stream is active around 20 sec then stopped automatically. Event received about the state of streaming so you can start it immediately again.
     */
    private void StartInventoryStream()
    {
        if(mStreaming)
            return; //Already running

        try {
            mNurApi.clearIdBuffer(); //This command clears all tag data currently stored into the module’s memory as well as the API's internal storage.
            mTagsAddedCounter = 0;
            mNurApi.startInventoryStream(); //Kick inventory stream on. Now inventoryStreamEvent handler offers inventory results.
            mStreaming = true;
            setResult(R.color.fg_primary, getString(R.string.inventory_tags, mTagsAddedCounter));
            setStatus(Badge.INFO, getString(R.string.inventory_streaming));
        }
        catch (Exception ex)
        {
            setStatus(Badge.DANGER, ex.getMessage());
        }
    }

    /**
     * Stop streaming.
     */
    private void StopInventoryStream()
    {
        mStreaming = false;

        try {
            if (mNurApi.isInventoryStreamRunning())
                mNurApi.stopInventoryStream();
            setStatus(Badge.NEUTRAL, getString(R.string.inventory_wait_buttonpress));
        }
        catch (Exception ex)
        {
            setStatus(Badge.DANGER, ex.getMessage());
        }
    }

    /**
     *  Handle I/O events from reader.
     *  When user press button on reader, event fired and handled in this function.
     *  NurEventIOChange offers 'source' and 'direction' to determine which button changes state.
     *  source 100 = Trigger button
     *  source 101 = Power button
     *  source 102 = Unpair button
     *  direction 0 = Button released
     *  direction 1 = Button pressed down
     */
    private void HandleIOEvent(NurEventIOChange event)
    {
        try {
            Log.i(TAG, "IO src=" + Integer.toString(event.source) + " dir=" + Integer.toString(event.direction));

            if (event.source == 100) {
                //Trigger down.
                if(event.direction == 1)
                    StartInventoryStream(); //Start Inventory streaming.
                else if (event.direction == 0)
                    StopInventoryStream(); //Trigger released. Stop streaming if running.
            }
            else if(event.source == 101)
            {
                //Power button pressed or released.
            }
            else if(event.source == 102)
            {
                //Unpair button pressed or released.
            }
            else if(event.source == ACC_SENSOR_SOURCE.ToFSensor.getNumVal()) {
                //ToF sensor of EXA21 has triggered GPIO event
                // Direction goes 0->1 when sensors reads less than Range Lo filter (unit: mm)
                // Direction goes 1->0 when sensors reads more than Range Hi filter (unit: mm)
                if(event.direction == 1) {
                    //There are something front of EXA21 ToF sensor, let's start inventory
                    StartInventoryStream();
                }
                else {
                    //Nothing seen at front of ToF sensor. It's time to stop inventory.
                    StopInventoryStream();
                }
            }
        }
        catch (Exception ex)
        {
            setStatus(Badge.DANGER, ex.getMessage());
        }

        showOnUI();
    }

    /**
     * NurApi event handlers.
     * NOTE: All NurApi events are called from NurApi thread, thus direct UI updates are not allowed.
     * If you need to access UI controls, you can use runOnUiThread(Runnable) or Handler.
     */
    private NurApiListener mNurApiEventListener = new NurApiListener()
    {
        @Override
        public void triggeredReadEvent(NurEventTriggeredRead event) { }
        @Override
        public void traceTagEvent(NurEventTraceTag event) { }
        @Override
        public void programmingProgressEvent(NurEventProgrammingProgress event) { }
        @Override
        public void nxpEasAlarmEvent(NurEventNxpAlarm event) { }
        @Override
        public void logEvent(int level, String txt) { }
        @Override
        public void inventoryStreamEvent(NurEventInventory event) {

            try {
                if (event.stopped) {
                    //InventoryStreaming is not active for ever. It automatically stopped after ~20 sec but it can be started again immediately if needed.
                    //check if need to restart streaming
                    if (mStreaming)
                        mNurApi.startInventoryStream(); //Not stopped by user so start it again.

                } else {

                    if(event.tagsAdded>0) {
                        //At least one new tag found
                        if(MainActivity.IsAccessorySupported())
                            mAccExt.beepAsync(20); //Beep on device
                        else
                            Beeper.beep(Beeper.BEEP_40MS); //Cannot beep on device so we beep on phone

                        NurTagStorage tagStorage = mNurApi.getStorage(); //Storage contains all tags found

                        //Iterate just received tags based on event.tagsAdded
                        for(int x=mTagsAddedCounter;x<mTagsAddedCounter+event.tagsAdded;x++) {
                            //Real application should handle all tags iterated here.
                            //But this just show how to get tag from storage.
                            String epcString;
                            NurTag tag = tagStorage.get(x);
                            epcString = NurApi.byteArrayToHexString(tag.getEpc());
                            //showing just EPC of last tag
                            mUiEpcMsg = epcString;
                        }

                        //Finally show count of tags found
                        mTagsAddedCounter += event.tagsAdded;
                        setResult(R.color.success_soft_fg, getString(R.string.inventory_tags, mTagsAddedCounter));
                        showOnUI(); //Show results on UI
                    }
                }
            }
            catch (Exception ex)
            {
                Log.e(TAG, "Inventory stream: " + ex.getMessage());
            }
        }
        @Override
        public void inventoryExtendedStreamEvent(NurEventInventory event) {}
        @Override
        public void frequencyHopEvent(NurEventFrequencyHop event) { }
        @Override
        public void epcEnumEvent(NurEventEpcEnum event) { }
        @Override
        public void disconnectedEvent() {
            finish(); //Device disconnected. Exit from this activity
        }
        @Override
        public void deviceSearchEvent(NurEventDeviceInfo event) { }
        @Override
        public void debugMessageEvent(String event) { }
        @Override
        public void connectedEvent() { }
        @Override
        public void clientDisconnectedEvent(NurEventClientInfo event) { }
        @Override
        public void clientConnectedEvent(NurEventClientInfo event) { }
        @Override
        public void bootEvent(String event) {}
        @Override
        public void IOChangeEvent(NurEventIOChange event) {
             HandleIOEvent(event);
        }
        @Override
        public void autotuneEvent(NurEventAutotune event) { }
        @Override
        public void tagTrackingScanEvent(NurEventTagTrackingData event) { }
        //@Override
        public void tagTrackingChangeEvent(NurEventTagTrackingChange event) { }
    };
}
