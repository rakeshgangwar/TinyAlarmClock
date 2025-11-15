package com.rakeshgangwar.tinyalarmclock;

import android.app.AlarmManager;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * AlarmDatabase - SQLite database helper for persistent alarm storage
 *
 * Implements the Singleton pattern to ensure only one database instance exists.
 * Provides static methods for CRUD operations on alarm data.
 *
 * Database Schema:
 * - Table: alarm
 * - Column: alarm_time (TEXT, PRIMARY KEY) - Format: "HH MM"
 *
 * WARNING: This implementation is NOT thread-safe. All database operations
 * run on the calling thread (typically the main thread).
 *
 * @author Rakesh Gangwar
 * @version 1.0
 */
public class AlarmDatabase extends SQLiteOpenHelper {

    /** Singleton instance of AlarmDatabase */
    static AlarmDatabase instance = null;

    /** Writable database instance */
    static SQLiteDatabase database = null;

    /** Database file name */
    static final String databaseName = "AlarmDB";

    /** Database schema version (increment when schema changes) */
    static final int databaseVersion = 1;

    /** Table name for storing alarms */
    public static final String tableAlarm = "alarm";

    /** Column name for alarm time (format: "HH MM") */
    public static final String columnAlarmTime = "alarm_time";

    /**
     * Initializes the database singleton instance
     *
     * Must be called before any database operations. Safe to call multiple times;
     * only creates the instance on the first call.
     *
     * @param context Application context for database creation
     */
    public static void init(Context context){
        if(null == instance){
            instance=new AlarmDatabase(context);
        }
    }

    /**
     * Gets the writable database instance
     *
     * Lazily initializes the database connection on first access.
     *
     * @return Writable SQLiteDatabase instance
     */
    public static SQLiteDatabase getDatabase() {
        if(database == null) {
            database=instance.getWritableDatabase();
        }
        return database;
    }

    /**
     * Creates a new alarm in the database
     *
     * @param time Alarm time in format "HH MM" (e.g., "14 30" for 2:30 PM)
     * @return Row ID of the newly inserted alarm, or -1 if an error occurred
     */
    public static long create(String time){
        ContentValues contentValues=new ContentValues();
        contentValues.put(columnAlarmTime, time);

        return getDatabase().insert(tableAlarm, null, contentValues);
    }

    /**
     * Deletes an alarm from the database by time
     *
     * @param time Alarm time in format "HH MM" (must match exactly)
     * @return Number of rows deleted (0 if alarm not found, 1 if deleted)
     */
    public static int deleteAlarm(String time){
        return getDatabase().delete(tableAlarm, columnAlarmTime+"=\""+time+"\"",null);
    }

    /**
     * Gets a cursor for all alarms in the database
     *
     * Note: Caller is responsible for closing the cursor after use
     *
     * @return Cursor pointing to all alarm records
     */
    public static Cursor getCursor() {
        String[] columns=new String[]{columnAlarmTime};
        return getDatabase().query(tableAlarm,columns,null, null, null, null,
                null);
    }

    /**
     * Private constructor for Singleton pattern
     *
     * @param context Application context
     */
    AlarmDatabase(Context context) { super(context,databaseName,null,databaseVersion); }

    /**
     * Called when the database is created for the first time
     *
     * Creates the alarm table with a single TEXT column for alarm time
     *
     * @param db The database being created
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + tableAlarm + " ( "
                + columnAlarmTime + " TEXT primary key NOT NULL)");
    }

    /**
     * Called when the database needs to be upgraded (version number increased)
     *
     * WARNING: Current implementation drops all existing data!
     * For production use, implement proper migration strategy.
     *
     * @param db The database being upgraded
     * @param oldVersion The old database version
     * @param newVersion The new database version
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // WARNING: This deletes all existing alarms!
        db.execSQL("DROP TABLE IF EXISTS " + tableAlarm);
        onCreate(db);
    }

    /**
     * Retrieves all alarms from the database as a list
     *
     * Iterates through all alarm records and builds an ArrayList of alarm times
     *
     * @return List of alarm time strings in format "HH MM"
     */
    public static List<String> getAll() {
        List<String> alarms=new ArrayList<>();
        Cursor cursor=AlarmDatabase.getCursor();

        // Iterate through all alarm records
        if(cursor.moveToFirst()) {
            do{
                String alarm=cursor.getString(0);  // Get alarm_time from first column
                alarms.add(alarm);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return alarms;
    }
}
