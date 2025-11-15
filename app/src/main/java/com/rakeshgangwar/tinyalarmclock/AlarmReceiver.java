package com.rakeshgangwar.tinyalarmclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

/**
 * AlarmReceiver - BroadcastReceiver that handles alarm trigger events
 *
 * This receiver is registered in AndroidManifest.xml and receives broadcasts from
 * the Android AlarmManager when a scheduled alarm fires.
 *
 * Workflow:
 * 1. AlarmManager triggers at scheduled time
 * 2. This receiver's onReceive() is called
 * 3. Receiver starts AlarmToneService
 * 4. Service launches ActiveAlarm activity to alert the user
 *
 * The receiver acts as a bridge between the system AlarmManager and the app's
 * alarm handling logic.
 *
 * @author Rakesh Gangwar
 * @version 1.0
 * @see AlarmToneService
 * @see MainActivity
 */
public class AlarmReceiver extends BroadcastReceiver {

    /**
     * Called when an alarm broadcast is received from AlarmManager
     *
     * This method starts AlarmToneService, which in turn launches the
     * ActiveAlarm activity to display the alarm alert and play the ringtone.
     *
     * @param context Application context
     * @param intent The Intent containing the broadcast (includes alarm details)
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        // Start the service that will launch the alarm alert activity
        Intent service=new Intent(context, AlarmToneService.class);
        context.startService(service);
    }
}
