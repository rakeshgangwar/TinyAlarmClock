package com.rakeshgangwar.tinyalarmclock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.media.MediaPlayer;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * ActiveAlarm - Full-screen alarm alert activity
 *
 * This activity is displayed when an alarm triggers. It provides:
 * - A "WAKE UP!" message to alert the user
 * - Continuous ringtone playback
 * - A "TURN OFF" button to dismiss the alarm
 *
 * Responsibilities:
 * - Playing the alarm ringtone from res/raw/ringtone.mp3
 * - Managing MediaPlayer lifecycle
 * - Handling alarm dismissal
 * - Removing the triggered alarm from database
 * - Cancelling the alarm in AlarmManager
 *
 * Lifecycle:
 * 1. Launched by AlarmToneService when alarm fires
 * 2. MediaPlayer created and started in onCreate()
 * 3. User taps "TURN OFF" button
 * 4. onClick() stops ringtone, deletes alarm, closes activity
 *
 * NOTE: MediaPlayer is started before setContentView(), which could cause
 * issues if ringtone loading fails. Consider adding error handling.
 *
 * @author Rakesh Gangwar
 * @version 1.0
 * @see AlarmToneService
 * @see MainActivity
 */
public class ActiveAlarm extends AppCompatActivity {

    /** MediaPlayer for playing the alarm ringtone */
    MediaPlayer mediaPlayer;

    /** In-memory list of remaining alarms (currently unused in this activity) */
    private List<String> alarms=new ArrayList<>();

    /** ListView for displaying alarms (currently not visible in layout) */
    ListView listView;

    /**
     * Initializes the alarm alert activity and starts playing the ringtone
     *
     * WARNING: MediaPlayer is started before setContentView() is called,
     * which means the ringtone begins playing before the UI is ready.
     * This could cause issues if MediaPlayer.create() fails.
     *
     * @param savedInstanceState Bundle containing saved state (if any)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Create MediaPlayer with ringtone from resources
        mediaPlayer=MediaPlayer.create(this, R.raw.ringtone);
        listView=(ListView)findViewById(R.id.listView);

        // Start playing the ringtone
        // WARNING: This happens before setContentView()
        mediaPlayer.start();

        // Set the UI layout (contains "WAKE UP!" text and "TURN OFF" button)
        setContentView(R.layout.activity_active_alarm);
    }

    /**
     * Called when the "TURN OFF" button is clicked (defined in XML layout)
     *
     * This method:
     * 1. Retrieves the current time to identify which alarm triggered
     * 2. Cancels the alarm in AlarmManager
     * 3. Deletes the alarm from the database
     * 4. Stops and releases the MediaPlayer
     * 5. Closes the activity
     *
     * Note: The alarm is identified by the current time, assuming the alarm
     * just triggered. This could fail if the user delays dismissing the alarm
     * past the minute boundary.
     *
     * @param view The button that was clicked
     */
    public void onClick(View view){
        // Get current time to identify the triggered alarm
        Calendar calendar=Calendar.getInstance();
        int hours=calendar.get(Calendar.HOUR_OF_DAY);
        int minute=calendar.get(Calendar.MINUTE);

        // Cancel the alarm in AlarmManager
        Intent intent=new Intent(getApplicationContext(), AlarmReceiver.class);
        // Generate the same ID that was used when creating the alarm
        PendingIntent pendingIntent=PendingIntent.getBroadcast(getApplicationContext(), Integer.parseInt(""+hours+minute), intent, 0);
        AlarmManager alarmManager = (AlarmManager)getSystemService(ALARM_SERVICE);
        alarmManager.cancel(pendingIntent);

        // Remove alarm from database
        AlarmDatabase.deleteAlarm(hours+" "+minute);

        // Stop and release the MediaPlayer
        mediaPlayer.stop();
        mediaPlayer.reset();

        // Update the alarm list (though this activity is about to close)
        fillListView();

        // Close this activity and return to previous screen
        finish();
    }

    /**
     * Retrieves all alarms from the database and updates the ListView
     *
     * Note: This method populates a ListView, but the ListView is not visible
     * in the current layout (activity_active_alarm.xml). This appears to be
     * leftover code from copying MainActivity's implementation.
     *
     * Converts database format ("HH MM") to display format ("HH:MM" or "HH:0M")
     */
    public void fillListView(){
        // Retrieve all alarms from database
        alarms=AlarmDatabase.getAll();
        List<String> mappedList = new ArrayList<>();

        // Convert database format to display format
        for(String alarm:alarms){
            String[] splitNumber=alarm.split("\\s+");  // Split "HH MM"

            // Add leading zero for single-digit minutes
            if(splitNumber[1].length()==1)
                mappedList.add(alarm.replace(" ",":0"));
            else
                mappedList.add(alarm.replace(" ",":"));
        }

        // Update ListView (though it's not visible in this activity's layout)
        final ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, mappedList);
        listView.setAdapter(adapter);
    }

}
