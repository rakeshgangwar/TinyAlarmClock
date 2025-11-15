package com.rakeshgangwar.tinyalarmclock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.View;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TimePicker;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * MainActivity - Primary user interface for the TinyAlarmClock application
 *
 * This activity serves as the main screen of the app, displaying:
 * - A real-time digital clock and date (via content_main.xml layout)
 * - A list of scheduled alarms
 * - A FloatingActionButton for adding new alarms
 *
 * Responsibilities:
 * - Managing alarm creation through TimePickerDialog
 * - Displaying all scheduled alarms in a ListView
 * - Handling alarm deletion via list item clicks
 * - Scheduling alarms with Android's AlarmManager
 * - Persisting alarms to SQLite database via AlarmDatabase
 *
 * @author Rakesh Gangwar
 * @version 1.0
 */
public class MainActivity extends AppCompatActivity {

    /** Calendar instance for time calculations and alarm scheduling */
    Calendar calendar;

    /** ListView displaying all scheduled alarms */
    ListView listView;

    /** In-memory list of alarm times retrieved from database */
    private List<String> alarms=new ArrayList<>();

    /**
     * Initializes the activity, sets up UI components, and configures event listeners
     *
     * This method:
     * 1. Sets up the toolbar and action bar
     * 2. Initializes the ListView for displaying alarms
     * 3. Configures FloatingActionButton to show time picker
     * 4. Initializes the database
     * 5. Loads and displays existing alarms
     * 6. Sets up click listener for alarm deletion
     *
     * @param savedInstanceState Bundle containing saved state (if any)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set up toolbar as action bar
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        listView=(ListView)findViewById(R.id.listView);
        setSupportActionBar(toolbar);

        // Initialize calendar for time operations
        calendar=Calendar.getInstance();

        // Configure FloatingActionButton for adding new alarms
        final FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab);
        if (fab != null) {
            fab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    // Get current time as default for time picker
                    calendar=Calendar.getInstance();

                    // Show time picker dialog (24-hour format)
                    new TimePickerDialog(MainActivity.this,
                            t,  // OnTimeSetListener defined below
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            false).show();  // false = 24-hour format
                }
            });
        }

        // Initialize database and populate alarm list
        AlarmDatabase.init(this);
        fillListView();

        // Set up alarm deletion on item click
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // Get the clicked alarm time (format: "HH:MM" or "HH:0M")
                String value=(String)parent.getItemAtPosition(position);
                String[] splitNumber=value.split(":");
                String modValue;

                // Convert display format back to database format ("HH MM")
                if(splitNumber[1].startsWith("0"))
                    modValue=value.replace(":0"," ");
                else
                    modValue=value.replace(":"," ");

                // Remove from database
                AlarmDatabase.deleteAlarm(modValue);
                fillListView();

                // Cancel the scheduled alarm in AlarmManager
                Intent intent=new Intent(getApplicationContext(), AlarmReceiver.class);
                // Generate same ID that was used when creating the alarm
                PendingIntent pendingIntent=PendingIntent.getBroadcast(getApplicationContext(), Integer.parseInt(modValue.replaceAll("\\s+","")), intent, 0);
                AlarmManager alarmManager=(AlarmManager)getSystemService(ALARM_SERVICE);
                alarmManager.cancel(pendingIntent);

                Toast.makeText(getApplicationContext(), "Alarm Deleted", Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Callback listener for TimePickerDialog - handles alarm creation when user selects a time
     *
     * This listener:
     * 1. Saves the selected time to the database
     * 2. Schedules the alarm with AlarmManager
     * 3. Handles next-day scheduling if time has already passed today
     * 4. Uses appropriate AlarmManager API based on Android version
     * 5. Updates the UI to show the new alarm
     */
    TimePickerDialog.OnTimeSetListener t=new TimePickerDialog.OnTimeSetListener() {
        @Override
        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
            // Notify user of alarm creation
            Toast.makeText(getApplicationContext(), "Alarm set for "+hourOfDay+":"+minute, Toast.LENGTH_LONG).show();

            // Save alarm to database (format: "HH MM")
            AlarmDatabase.init(getApplicationContext());
            AlarmDatabase.create(""+hourOfDay+" "+minute);
            fillListView();

            // Schedule alarm with Android's AlarmManager
            AlarmManager alarmManager=(AlarmManager)getSystemService(ALARM_SERVICE);
            Calendar now=Calendar.getInstance();
            Calendar calendar=Calendar.getInstance();

            // Set the alarm time
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendar.set(Calendar.MINUTE, minute);

            // If selected time has already passed today, schedule for tomorrow
            if(calendar.before(now))
                calendar.add(Calendar.DAY_OF_MONTH, 1);

            // Create intent to trigger AlarmReceiver when alarm fires
            Intent intent=new Intent(getApplicationContext(), AlarmReceiver.class);

            // Generate unique ID for this alarm (concatenate hour and minute)
            // WARNING: This can cause collisions (e.g., 1:43 and 14:3 both = 143)
            int _id=Integer.parseInt(""+hourOfDay+minute);
            PendingIntent pendingIntent=PendingIntent.getBroadcast(getApplicationContext(), _id, intent, 0);

            // Use appropriate AlarmManager API based on Android version
            // Newer APIs provide more precise timing and bypass power-saving modes
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                // API 23+: Bypass Doze mode for precise delivery
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            else if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
                // API 21-22: Precise timing without Doze mode bypass
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            else
                // API < 21: Standard alarm (may be inexact)
                alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    };

    /**
     * Inflates the options menu for the activity
     *
     * @param menu The options menu in which items are placed
     * @return true to display the menu
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /**
     * Handles action bar item selections
     *
     * Note: Currently the settings menu item has no implementation
     *
     * @param item The menu item that was selected
     * @return true if item selection was handled
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            // TODO: Implement settings functionality
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Retrieves all alarms from the database and updates the ListView display
     *
     * This method:
     * 1. Queries the database for all saved alarms
     * 2. Converts the database format ("HH MM") to display format ("HH:MM" or "HH:0M")
     * 3. Creates an ArrayAdapter with the formatted alarm times
     * 4. Updates the ListView to show current alarms
     *
     * Note: The format conversion is necessary because the database stores times
     * as "HH MM" but the UI displays them as "HH:MM" with leading zero for minutes
     */
    public void fillListView(){
        // Retrieve all alarms from database
        alarms=AlarmDatabase.getAll();
        List<String> mappedList = new ArrayList<>();

        // Convert database format to display format
        for(String alarm:alarms){
            String[] splitNumber=alarm.split("\\s+");  // Split "HH MM" into ["HH", "MM"]

            // Add leading zero for single-digit minutes (e.g., "14 5" -> "14:05")
            if(splitNumber[1].length()==1)
                mappedList.add(alarm.replace(" ",":0"));
            else
                mappedList.add(alarm.replace(" ",":"));
        }

        // Update ListView with formatted alarm list
        final ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, mappedList);
        listView.setAdapter(adapter);
    }
}
