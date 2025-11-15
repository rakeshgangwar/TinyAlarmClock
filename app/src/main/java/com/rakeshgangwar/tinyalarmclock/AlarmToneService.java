package com.rakeshgangwar.tinyalarmclock;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.support.annotation.Nullable;

import java.util.Calendar;

/**
 * AlarmToneService - Background service for handling alarm activation
 *
 * This service acts as an intermediary between the AlarmReceiver and the
 * ActiveAlarm activity. Its primary purpose is to launch the alarm alert
 * activity when an alarm triggers.
 *
 * Design Rationale:
 * Services can start activities with FLAG_ACTIVITY_NEW_TASK even when the
 * app is in the background or the device is locked, making them ideal for
 * alarm notifications.
 *
 * Lifecycle:
 * 1. Started by AlarmReceiver when alarm fires
 * 2. Launches ActiveAlarm activity
 * 3. Returns START_NOT_STICKY (won't restart if killed)
 * 4. Terminates automatically
 *
 * @author Rakesh Gangwar
 * @version 1.0
 * @see AlarmReceiver
 * @see ActiveAlarm
 */
public class AlarmToneService extends Service {

    /**
     * Binding is not supported for this service
     *
     * This service is started (not bound), so binding is not used.
     *
     * @param intent The Intent that was used to bind to this service
     * @return null - binding is not supported
     */
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /**
     * Called when the service is started by AlarmReceiver
     *
     * Launches the ActiveAlarm activity to display the alarm alert screen.
     * The FLAG_ACTIVITY_NEW_TASK flag is required to start an activity from
     * a service context.
     *
     * @param intent The Intent supplied to startService()
     * @param flags Additional data about this start request
     * @param startId A unique integer representing this specific request to start
     * @return START_NOT_STICKY - service won't be restarted if killed by the system
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId){
        // Create intent to launch the alarm alert activity
        Intent intent1=new Intent(this, ActiveAlarm.class);

        // FLAG_ACTIVITY_NEW_TASK is required to start activity from service
        intent1.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        // Launch the alarm alert screen
        startActivity(intent1);

        // START_NOT_STICKY: Don't recreate service if killed
        // This is appropriate since the alarm alert is already displayed
        return START_NOT_STICKY;
    }

}
