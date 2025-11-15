# Architecture Documentation

## Overview

TinyAlarmClock follows a traditional Android architecture pattern with Activities, Services, BroadcastReceivers, and a SQLite database. The application is designed to be lightweight and focused on core alarm functionality.

## System Architecture

### High-Level Design

```
┌─────────────────────────────────────────────────────────────┐
│                        User Interface                        │
├─────────────────────────────────────────────────────────────┤
│  MainActivity                    ActiveAlarm                 │
│  - Clock Display                 - Alarm Alert Screen        │
│  - Alarm List                    - Dismiss Button            │
│  - Add Alarm (FAB)               - MediaPlayer Control       │
└───────────────┬─────────────────────────────┬───────────────┘
                │                             │
                ▼                             ▼
┌───────────────────────────┐   ┌─────────────────────────────┐
│   AlarmManager (System)   │   │      MediaPlayer (Audio)    │
│   - Schedule Alarms       │   │      - Play Ringtone        │
│   - Trigger at Set Time   │   │      - Stop on Dismiss      │
└───────────┬───────────────┘   └─────────────────────────────┘
            │
            ▼
┌───────────────────────────┐
│     AlarmReceiver         │
│   (BroadcastReceiver)     │
│   - Receives Alarm Event  │
└───────────┬───────────────┘
            │
            ▼
┌───────────────────────────┐
│   AlarmToneService        │
│   - Launch ActiveAlarm    │
└───────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    Data Persistence Layer                    │
├─────────────────────────────────────────────────────────────┤
│               AlarmDatabase (SQLiteOpenHelper)               │
│   - CREATE: Insert new alarm                                │
│   - READ: Retrieve all alarms                               │
│   - DELETE: Remove alarm                                     │
│   - Schema: Single table with alarm_time column             │
└─────────────────────────────────────────────────────────────┘
```

## Component Architecture

### 1. MainActivity (UI Layer)

**Purpose**: Main entry point and primary user interface

**Responsibilities**:
- Display real-time digital clock and date
- Show list of scheduled alarms
- Handle user interactions (add/delete alarms)
- Manage alarm creation and cancellation

**Key Components**:
- `Toolbar`: App title bar
- `FloatingActionButton (FAB)`: Triggers time picker for new alarm
- `ListView`: Displays all scheduled alarms
- `TimePickerDialog`: UI for selecting alarm time

**Data Flow**:
1. User taps FAB → TimePickerDialog appears
2. User selects time → `onTimeSet()` callback triggered
3. Alarm saved to database via `AlarmDatabase.create()`
4. Android `AlarmManager` scheduled with `PendingIntent`
5. ListView refreshed to show new alarm

**Important Methods**:
- `onCreate()`: Initialize UI components and database
- `fillListView()`: Populate alarm list from database
- `TimePickerDialog.OnTimeSetListener`: Handle alarm creation
- `onItemClick()`: Handle alarm deletion

### 2. AlarmReceiver (Event Layer)

**Purpose**: Receive alarm trigger broadcasts from Android system

**Type**: `BroadcastReceiver`

**Responsibilities**:
- Listen for alarm broadcasts from `AlarmManager`
- Start `AlarmToneService` when alarm triggers

**Data Flow**:
```
AlarmManager (System)
    │
    │ (Broadcast Intent)
    ▼
AlarmReceiver.onReceive()
    │
    │ (Start Service)
    ▼
AlarmToneService
```

**Location**: `AlarmReceiver.java:13-16`

### 3. AlarmToneService (Service Layer)

**Purpose**: Background service to handle alarm activation

**Type**: `Service`

**Responsibilities**:
- Start the `ActiveAlarm` activity when alarm triggers
- Act as intermediary between receiver and UI

**Design Rationale**:
- Services can start activities even when app is in background
- Separates alarm triggering logic from UI presentation

**Data Flow**:
```
onReceive() → startService()
    │
    ▼
AlarmToneService.onStartCommand()
    │
    │ (Create Intent with FLAG_ACTIVITY_NEW_TASK)
    ▼
startActivity(ActiveAlarm)
```

**Return Value**: `START_NOT_STICKY` - Service won't restart if killed

**Location**: `AlarmToneService.java:26-31`

### 4. ActiveAlarm (Alert UI Layer)

**Purpose**: Full-screen alarm alert interface

**Responsibilities**:
- Display "WAKE UP!" message
- Play alarm ringtone
- Provide dismiss button
- Auto-delete alarm from database when dismissed

**UI Components**:
- `TextView`: "WAKE UP!" message
- `Button`: "TURN OFF" dismiss button
- `MediaPlayer`: Plays ringtone from `res/raw/ringtone.mp3`

**Lifecycle**:
1. `onCreate()`: Initialize MediaPlayer and start ringtone
2. User clicks "TURN OFF" → `onClick()` triggered
3. Stop and release MediaPlayer
4. Cancel alarm in AlarmManager
5. Delete alarm from database
6. Close activity with `finish()`

**Critical Issue**: MediaPlayer starts before `setContentView()`, which could cause issues if ringtone loading fails

**Location**: `ActiveAlarm.java:23-44`

### 5. AlarmDatabase (Data Layer)

**Purpose**: Persistent storage for alarm data

**Type**: `SQLiteOpenHelper` (Singleton pattern)

**Database Schema**:
```sql
CREATE TABLE alarm (
    alarm_time TEXT PRIMARY KEY NOT NULL
);
```

**Design Pattern**: Singleton
- Single `instance` for entire application
- Single `database` connection shared across all operations

**Public API**:

| Method | Purpose | Return Type |
|--------|---------|-------------|
| `init(Context)` | Initialize singleton instance | `void` |
| `getDatabase()` | Get writable database | `SQLiteDatabase` |
| `create(String)` | Insert new alarm | `long` |
| `deleteAlarm(String)` | Remove alarm by time | `int` |
| `getCursor()` | Get all alarms (raw cursor) | `Cursor` |
| `getAll()` | Get all alarms as list | `List<String>` |

**Data Format**:
- Stored as: `"HH MM"` (e.g., "14 30")
- Displayed as: `"HH:MM"` or `"HH:0M"` (e.g., "14:30" or "14:05")

**Thread Safety**: ⚠️ NOT thread-safe - all operations on main thread

**Location**: `AlarmDatabase.java:24-79`

## Data Flow Diagrams

### Creating an Alarm

```
User Action (Tap FAB)
    │
    ▼
TimePickerDialog.show()
    │
    │ User selects time
    ▼
onTimeSet(hourOfDay, minute)
    │
    ├─→ AlarmDatabase.create("HH MM")
    │       └─→ SQLite INSERT
    │
    ├─→ AlarmManager.setExact() / setExactAndAllowWhileIdle()
    │       └─→ PendingIntent with ID = HHmm
    │
    └─→ fillListView()
            └─→ Update UI with new alarm
```

### Deleting an Alarm

```
User Action (Tap alarm in list)
    │
    ▼
onItemClick(position)
    │
    ├─→ AlarmDatabase.deleteAlarm("HH MM")
    │       └─→ SQLite DELETE
    │
    ├─→ AlarmManager.cancel(pendingIntent)
    │       └─→ Remove scheduled alarm
    │
    └─→ fillListView()
            └─→ Update UI without deleted alarm
```

### Alarm Triggering

```
AlarmManager (System Timer)
    │ At scheduled time
    ▼
AlarmReceiver.onReceive()
    │
    ▼
AlarmToneService.onStartCommand()
    │
    ▼
ActiveAlarm.onCreate()
    │
    ├─→ MediaPlayer.create(ringtone)
    ├─→ MediaPlayer.start()
    └─→ setContentView(alarm UI)

User Dismisses Alarm
    │
    ▼
ActiveAlarm.onClick()
    │
    ├─→ AlarmManager.cancel()
    ├─→ AlarmDatabase.deleteAlarm()
    ├─→ MediaPlayer.stop()
    └─→ finish()
```

## Design Patterns

### 1. Singleton Pattern
**Used in**: `AlarmDatabase`

**Implementation**:
```java
static AlarmDatabase instance = null;
public static void init(Context context) {
    if(null == instance) {
        instance = new AlarmDatabase(context);
    }
}
```

**Rationale**: Ensure only one database connection across the application

### 2. Observer Pattern (Implicit)
**Used in**: ListView with ArrayAdapter

The ListView automatically updates when the adapter's data changes, following the observer pattern.

### 3. Intent-Based Communication
**Used throughout**: Activities, Services, and Receivers communicate via Intents

This follows Android's component-based architecture where components are loosely coupled.

## Technology Stack

### Core Technologies

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 7+ | Primary programming language |
| Android SDK | API 23 | Target platform |
| Gradle | 2.1.3 | Build system |
| SQLite | 3.x | Embedded database |

### Android Components

| Component | Usage |
|-----------|-------|
| Activity | MainActivity, ActiveAlarm |
| Service | AlarmToneService |
| BroadcastReceiver | AlarmReceiver |
| AlarmManager | System alarm scheduling |
| SQLiteOpenHelper | Database management |
| MediaPlayer | Audio playback |

### UI Framework

| Component | Library | Version |
|-----------|---------|---------|
| AppCompat | support-v7 | 23.4.0 |
| Design | support-design | 23.4.0 |
| Support v4 | support-v4 | 23.4.0 |

**Material Design Components**:
- FloatingActionButton
- Toolbar
- CoordinatorLayout
- TimePickerDialog

## Alarm Scheduling Strategy

### API Level Considerations

The app uses different `AlarmManager` methods based on Android version:

```java
if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)  // API 23+
    alarmManager.setExactAndAllowWhileIdle(...)
else if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)  // API 21-22
    alarmManager.setExact(...)
else  // API < 21
    alarmManager.set(...)
```

**Rationale**:
- `setExactAndAllowWhileIdle()`: Required for API 23+ to bypass Doze mode
- `setExact()`: Required for API 21-22 for precise timing
- `set()`: Fallback for older APIs (inexact)

### PendingIntent ID Strategy

Each alarm uses a unique `PendingIntent` identified by:
```java
int id = Integer.parseInt("" + hourOfDay + minute);
// Example: 14:30 → 1430
```

**Limitation**: Potential collision (e.g., 1:43 and 14:3 both = 143)

### Next-Day Alarm Logic

```java
if(calendar.before(now))
    calendar.add(Calendar.DAY_OF_MONTH, 1);
```

If selected time has already passed today, schedule for tomorrow.

## Database Design

### Schema

**Table**: `alarm`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| alarm_time | TEXT | PRIMARY KEY, NOT NULL | Format: "HH MM" |

### Design Decisions

**Why TEXT for time?**
- Simple implementation
- Easy string manipulation for UI display
- Direct use for deletion operations

**Limitations**:
- No timezone support
- String-based comparisons
- Limited query capabilities
- No metadata (label, tone, etc.)

**Better Design** (for future):
```sql
CREATE TABLE alarm (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    hour INTEGER NOT NULL,
    minute INTEGER NOT NULL,
    enabled INTEGER DEFAULT 1,
    label TEXT,
    ringtone TEXT,
    repeat_days TEXT,
    created_at INTEGER
);
```

## Threading Model

**⚠️ Critical Issue**: All database and UI operations run on the main thread

**Current Implementation**:
- Database reads/writes: Main thread
- AlarmManager calls: Main thread
- ListView updates: Main thread

**Problems**:
- Potential ANR (Application Not Responding) errors
- Poor responsiveness with many alarms
- UI freezes during database operations

**Recommended Fix**:
- Use `AsyncTask` or `Handler` for database operations
- Implement `ContentProvider` for proper data access
- Use `Loader` or `LiveData` for automatic UI updates

## Security Considerations

### Permissions
- `WAKE_LOCK`: Required to wake device from sleep
- No internet permissions (offline-only app)
- No location or camera permissions

### Data Privacy
- All data stored locally in SQLite
- No network transmission
- No user authentication required
- Database accessible only to this app (Android sandbox)

### Potential Vulnerabilities
1. **SQL Injection**: Mitigated by using `ContentValues` and parameterized queries
2. **Intent Hijacking**: PendingIntent uses app-specific receiver (safe)
3. **Ringtone Access**: Embedded resource (safe)

## Performance Considerations

### Memory Usage
- Single `MediaPlayer` instance
- Singleton database connection
- ListView with adapter (efficient view recycling)

### CPU Usage
- Minimal - most work done by system `AlarmManager`
- MediaPlayer for audio playback

### Battery Impact
- `setExactAndAllowWhileIdle()` can bypass Doze mode
- Could impact battery if many alarms set
- WAKE_LOCK usage limited to alarm trigger time

## Testing Strategy

### Current State
- Basic unit test structure exists (`ExampleUnitTest.java`)
- Instrumentation test structure exists (`ApplicationTest.java`)
- No actual test coverage

### Recommended Tests

**Unit Tests**:
- Database CRUD operations
- Time formatting logic
- PendingIntent ID generation

**Instrumentation Tests**:
- UI interactions (add/delete alarm)
- AlarmManager integration
- Database persistence
- MediaPlayer lifecycle

**Integration Tests**:
- End-to-end alarm creation and triggering
- Service and receiver communication

## Known Architectural Issues

1. **Database Access on Main Thread**
   - **Impact**: High
   - **Fix**: Move to background threads

2. **String-Based Time Storage**
   - **Impact**: Medium
   - **Fix**: Use separate hour/minute integer columns

3. **MediaPlayer Lifecycle**
   - **Impact**: Medium
   - **Fix**: Proper release in onDestroy(), handle errors

4. **PendingIntent ID Collision**
   - **Impact**: Low (rare)
   - **Fix**: Use database row ID or UUID

5. **No Error Handling**
   - **Impact**: High
   - **Fix**: Try-catch blocks, user feedback

6. **Tight Coupling**
   - **Impact**: Medium
   - **Fix**: Implement repository pattern, dependency injection

## Future Architecture Improvements

### Recommended Patterns

1. **MVVM (Model-View-ViewModel)**
   - Separate business logic from UI
   - Use LiveData for reactive updates
   - Implement ViewModel for configuration changes

2. **Repository Pattern**
   - Abstract data sources
   - Single source of truth
   - Easier testing

3. **Dependency Injection**
   - Use Dagger 2 or Hilt
   - Improve testability
   - Reduce coupling

### Modern Android Stack

- **Architecture Components**: ViewModel, LiveData, Room
- **Coroutines**: Replace AsyncTask
- **WorkManager**: For reliable background tasks
- **Notifications**: Modern notification channels
- **Jetpack Compose**: Modern UI framework (major rewrite)

## References

- [Android AlarmManager Documentation](https://developer.android.com/reference/android/app/AlarmManager)
- [Android Services Guide](https://developer.android.com/guide/components/services)
- [SQLite in Android](https://developer.android.com/training/data-storage/sqlite)
- [Material Design Guidelines](https://material.io/design)

---

**Document Version**: 1.0
**Last Updated**: 2025-11-15
**Author**: Generated for TinyAlarmClock project
