# Development Guide

This guide provides comprehensive instructions for setting up your development environment and contributing to the TinyAlarmClock project.

## Table of Contents

- [Prerequisites](#prerequisites)
- [Development Environment Setup](#development-environment-setup)
- [Project Structure](#project-structure)
- [Building the Project](#building-the-project)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [Debugging](#debugging)
- [Common Development Tasks](#common-development-tasks)
- [Code Style Guidelines](#code-style-guidelines)
- [Troubleshooting](#troubleshooting)
- [Resources](#resources)

## Prerequisites

### Required Software

1. **Java Development Kit (JDK)**
   - Version: JDK 7 or higher (JDK 8 recommended)
   - Download: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)
   - Verify installation: `java -version`

2. **Android Studio**
   - Version: 2.1.3 or higher (3.x or 4.x recommended for modern development)
   - Download: [Android Studio](https://developer.android.com/studio)
   - Includes Android SDK and Gradle

3. **Android SDK**
   - Minimum API Level: 21 (Android 5.0 Lollipop)
   - Target API Level: 23 (Android 6.0 Marshmallow)
   - Install via Android Studio SDK Manager

4. **Git**
   - For version control
   - Download: [Git](https://git-scm.com/)
   - Verify: `git --version`

### Recommended Software

- **Genymotion** or **Android Emulator**: For testing without physical device
- **ADB (Android Debug Bridge)**: Included with Android SDK
- **Gradle**: Included with Android Studio (can also use standalone)

### Hardware Requirements

- **RAM**: Minimum 8GB (16GB recommended for emulator)
- **Disk Space**: At least 4GB for Android Studio + SDK
- **Android Device** (optional): Android 5.0+ for physical testing

## Development Environment Setup

### Step 1: Clone the Repository

```bash
# Clone the repository
git clone https://github.com/rakeshgangwar/TinyAlarmClock.git

# Navigate to project directory
cd TinyAlarmClock
```

### Step 2: Configure Android Studio

1. **Open Android Studio**
   - Launch Android Studio
   - Select "Open an existing Android Studio project"
   - Navigate to the cloned `TinyAlarmClock` directory

2. **Install Required SDK Components**
   - Open `Tools > SDK Manager`
   - Under "SDK Platforms", ensure Android 6.0 (API 23) is installed
   - Under "SDK Tools", ensure these are installed:
     - Android SDK Build-Tools 23.0.3
     - Android SDK Platform-Tools
     - Android SDK Tools
     - Android Emulator (if using emulator)

3. **Sync Gradle**
   - Android Studio should automatically prompt to sync Gradle
   - If not, click `File > Sync Project with Gradle Files`
   - Wait for Gradle to download dependencies

### Step 3: Configure Emulator (Optional)

If you don't have a physical device:

1. Open `Tools > AVD Manager`
2. Click "Create Virtual Device"
3. Select a device (e.g., Pixel 2)
4. Select system image: API 23 (Marshmallow) or higher
5. Click "Finish" and start the emulator

### Step 4: Verify Setup

Run this command to verify your environment:

```bash
# Check Gradle
./gradlew --version

# List available tasks
./gradlew tasks
```

## Project Structure

### Directory Layout

```
TinyAlarmClock/
├── .gradle/                    # Gradle cache (generated)
├── .idea/                      # Android Studio project files
├── app/                        # Main application module
│   ├── build/                  # Build outputs (generated)
│   ├── libs/                   # Local library dependencies
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/rakeshgangwar/tinyalarmclock/
│   │   │   │   ├── MainActivity.java
│   │   │   │   ├── AlarmReceiver.java
│   │   │   │   ├── AlarmToneService.java
│   │   │   │   ├── ActiveAlarm.java
│   │   │   │   └── AlarmDatabase.java
│   │   │   ├── res/
│   │   │   │   ├── drawable/          # Vector drawables
│   │   │   │   ├── layout/            # XML layouts
│   │   │   │   ├── menu/              # Menu definitions
│   │   │   │   ├── mipmap-*/          # App icons (various densities)
│   │   │   │   ├── raw/               # Raw resources (ringtone)
│   │   │   │   └── values/            # Strings, colors, dimensions
│   │   │   └── AndroidManifest.xml    # App configuration
│   │   ├── androidTest/               # Instrumentation tests
│   │   └── test/                      # Unit tests
│   ├── build.gradle                   # App-level build configuration
│   └── proguard-rules.pro             # ProGuard configuration
├── gradle/wrapper/                    # Gradle wrapper files
├── build.gradle                       # Project-level build config
├── settings.gradle                    # Project settings
├── gradlew                            # Gradle wrapper script (Unix)
├── gradlew.bat                        # Gradle wrapper script (Windows)
├── docs/                              # Documentation
│   ├── ARCHITECTURE.md
│   └── DEVELOPMENT.md
└── README.md
```

### Key Files

| File | Purpose |
|------|---------|
| `app/build.gradle` | Dependencies, SDK versions, build configuration |
| `AndroidManifest.xml` | App permissions, components, entry point |
| `MainActivity.java` | Main UI and alarm management logic |
| `AlarmDatabase.java` | SQLite database operations |
| `res/raw/ringtone.mp3` | Default alarm sound |

## Building the Project

### Using Android Studio

1. **Clean Project**
   - `Build > Clean Project`

2. **Build Project**
   - `Build > Make Project` or `Ctrl+F9` (Windows/Linux) / `Cmd+F9` (Mac)

3. **Rebuild Project** (clean + build)
   - `Build > Rebuild Project`

### Using Command Line

```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Build release APK (unsigned)
./gradlew assembleRelease

# Build all variants
./gradlew assemble

# Install debug APK to connected device
./gradlew installDebug
```

### Build Output Locations

- **Debug APK**: `app/build/outputs/apk/debug/app-debug.apk`
- **Release APK**: `app/build/outputs/apk/release/app-release-unsigned.apk`

## Running the Application

### From Android Studio

1. Connect your Android device via USB or start an emulator
2. Enable "USB Debugging" on your device (Settings > Developer Options)
3. Click the "Run" button (green triangle) or press `Shift+F10`
4. Select target device from the deployment dialog

### From Command Line

```bash
# Install and run debug version
./gradlew installDebug
adb shell am start -n com.rakeshgangwar.tinyalarmclock/.MainActivity

# Or simply
./gradlew installDebug && adb shell am start -n com.rakeshgangwar.tinyalarmclock/.MainActivity
```

### Verify Installation

```bash
# Check if app is installed
adb shell pm list packages | grep tinyalarmclock

# Output should show:
# package:com.rakeshgangwar.tinyalarmclock
```

## Testing

### Running Unit Tests

**From Android Studio**:
1. Right-click on `app/src/test` directory
2. Select "Run 'Tests in test'"

**From Command Line**:
```bash
./gradlew test
./gradlew testDebugUnitTest
```

### Running Instrumentation Tests

**From Android Studio**:
1. Connect a device or start an emulator
2. Right-click on `app/src/androidTest` directory
3. Select "Run 'Tests in androidTest'"

**From Command Line**:
```bash
./gradlew connectedAndroidTest
```

### Test Reports

After running tests, find reports at:
- Unit tests: `app/build/reports/tests/testDebugUnitTest/index.html`
- Instrumentation tests: `app/build/reports/androidTests/connected/index.html`

### Writing New Tests

**Unit Test Example** (`app/src/test/`):
```java
public class AlarmDatabaseTest {
    @Test
    public void testTimeFormatting() {
        String time = "14 30";
        String formatted = time.replace(" ", ":");
        assertEquals("14:30", formatted);
    }
}
```

**Instrumentation Test Example** (`app/src/androidTest/`):
```java
@RunWith(AndroidJUnit4.class)
public class MainActivityTest {
    @Rule
    public ActivityTestRule<MainActivity> activityRule =
        new ActivityTestRule<>(MainActivity.class);

    @Test
    public void testFabClick() {
        onView(withId(R.id.fab)).perform(click());
        // Assert time picker dialog appears
    }
}
```

## Debugging

### Using Android Studio Debugger

1. **Set Breakpoints**
   - Click in the left margin next to line numbers

2. **Start Debug Session**
   - Click debug button (bug icon) or press `Shift+F9`
   - App launches in debug mode

3. **Debug Controls**
   - `F8`: Step over
   - `F7`: Step into
   - `Shift+F8`: Step out
   - `F9`: Resume program

### Logcat

View logs in Android Studio's Logcat window:

```java
// Add logging to your code
import android.util.Log;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "onCreate called");
        // ...
    }
}
```

**Filter Logcat**:
- Select app package: `com.rakeshgangwar.tinyalarmclock`
- Log levels: Verbose, Debug, Info, Warn, Error

### ADB Commands

```bash
# View real-time logs
adb logcat | grep TinyAlarmClock

# Clear logs
adb logcat -c

# View app's SQLite database
adb shell
run-as com.rakeshgangwar.tinyalarmclock
cd databases
sqlite3 AlarmDB
.tables
SELECT * FROM alarm;

# Force stop app
adb shell am force-stop com.rakeshgangwar.tinyalarmclock

# Clear app data
adb shell pm clear com.rakeshgangwar.tinyalarmclock
```

## Common Development Tasks

### Adding a New Dependency

Edit `app/build.gradle`:

```gradle
dependencies {
    compile fileTree(dir: 'libs', include: ['*.jar'])
    testCompile 'junit:junit:4.12'
    compile 'com.android.support:appcompat-v7:23.4.0'
    compile 'com.android.support:design:23.4.0'
    compile 'com.android.support:support-v4:23.4.0'

    // Add new dependency
    compile 'com.example:library:1.0.0'
}
```

Then sync: `Tools > Sync Project with Gradle Files`

### Modifying the UI

1. **Edit XML Layout**
   - Open `app/src/main/res/layout/activity_main.xml`
   - Use Design or Text view
   - Preview changes in real-time

2. **Update Strings**
   - Edit `app/src/main/res/values/strings.xml`
   - Never hardcode strings in Java or XML

3. **Change Colors/Themes**
   - Edit `app/src/main/res/values/colors.xml`
   - Edit `app/src/main/res/values/styles.xml`

### Database Schema Changes

If you modify `AlarmDatabase.java`:

1. **Increment database version**:
   ```java
   static final int databaseVersion = 2; // was 1
   ```

2. **Update `onUpgrade()` method**:
   ```java
   @Override
   public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
       if (oldVersion < 2) {
           // Migration logic
           db.execSQL("ALTER TABLE alarm ADD COLUMN enabled INTEGER DEFAULT 1");
       }
   }
   ```

3. **Test on clean install and upgrade scenarios**

### Adding a New Activity

1. **Create Java class**:
   ```java
   public class NewActivity extends AppCompatActivity {
       @Override
       protected void onCreate(Bundle savedInstanceState) {
           super.onCreate(savedInstanceState);
           setContentView(R.layout.activity_new);
       }
   }
   ```

2. **Create layout XML**:
   - `app/src/main/res/layout/activity_new.xml`

3. **Register in AndroidManifest.xml**:
   ```xml
   <activity android:name=".NewActivity" />
   ```

### Changing App Icon

Replace icons in these directories:
- `app/src/main/res/mipmap-mdpi/ic_launcher.png` (48×48)
- `app/src/main/res/mipmap-hdpi/ic_launcher.png` (72×72)
- `app/src/main/res/mipmap-xhdpi/ic_launcher.png` (96×96)
- `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` (144×144)
- `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` (192×192)

Or use Android Studio's Image Asset Studio:
- Right-click `res > New > Image Asset`

## Code Style Guidelines

### Java Code Conventions

Follow [Android Code Style Guidelines](https://source.android.com/setup/contribute/code-style):

1. **Naming Conventions**
   - Classes: `PascalCase` (e.g., `MainActivity`)
   - Methods: `camelCase` (e.g., `fillListView`)
   - Variables: `camelCase` (e.g., `alarmManager`)
   - Constants: `UPPER_SNAKE_CASE` (e.g., `DATABASE_VERSION`)

2. **Indentation**
   - Use 4 spaces (not tabs)
   - Android Studio handles this automatically

3. **Braces**
   - Opening brace on same line
   - Always use braces, even for single-line statements

4. **Commenting**
   ```java
   /**
    * Javadoc comment for classes and public methods
    * @param context Application context
    * @return Database instance
    */
   public static SQLiteDatabase getDatabase(Context context) {
       // Inline comment for implementation details
       if (database == null) {
           database = instance.getWritableDatabase();
       }
       return database;
   }
   ```

5. **Imports**
   - Organize imports (`Ctrl+Alt+O`)
   - No wildcard imports (except for static imports)

### XML Formatting

1. **Resource Naming**
   - IDs: `snake_case` (e.g., `alarm_list_view`)
   - Layouts: `activity_name.xml`, `fragment_name.xml`
   - Drawables: `ic_description.xml`

2. **Attributes Order**
   - `id`
   - `layout_width`, `layout_height`
   - Other layout attributes
   - Remaining attributes (alphabetically)

3. **Indentation**: 4 spaces

### Git Commit Messages

- Use present tense: "Add feature" not "Added feature"
- Use imperative mood: "Fix bug" not "Fixes bug"
- First line: brief summary (50 chars or less)
- Blank line, then detailed description if needed

Example:
```
Add snooze functionality to alarms

- Implement 5-minute snooze button
- Store snooze state in database
- Update UI to show snoozed alarms differently
```

## Troubleshooting

### Gradle Sync Failed

**Problem**: Gradle sync fails with dependency errors

**Solutions**:
1. Check internet connection
2. Invalidate caches: `File > Invalidate Caches / Restart`
3. Delete `.gradle` and `.idea` folders, reimport project
4. Update Gradle version in `gradle/wrapper/gradle-wrapper.properties`

### App Crashes on Launch

**Problem**: App immediately crashes when launched

**Solutions**:
1. Check Logcat for stack trace
2. Verify AndroidManifest.xml is correct
3. Clean and rebuild project
4. Uninstall old version from device: `adb uninstall com.rakeshgangwar.tinyalarmclock`

### Database Errors

**Problem**: SQLiteException or database locked errors

**Solutions**:
1. Clear app data: `Settings > Apps > TinyAlarmClock > Clear Data`
2. Or via ADB: `adb shell pm clear com.rakeshgangwar.tinyalarmclock`
3. Check database schema in `onCreate()` method
4. Ensure database version is incremented after schema changes

### Alarm Not Triggering

**Problem**: Alarms don't trigger at set time

**Solutions**:
1. Check battery optimization settings (disable for this app)
2. Ensure WAKE_LOCK permission in manifest
3. Verify AlarmReceiver is registered in manifest
4. Check Logcat for alarm scheduling confirmation
5. Test on different Android versions (Doze mode on 6.0+)

### MediaPlayer Errors

**Problem**: Ringtone doesn't play or crashes

**Solutions**:
1. Verify `ringtone.mp3` exists in `res/raw/`
2. Check file is not corrupted
3. Ensure MediaPlayer is properly released
4. Add error handling:
   ```java
   try {
       mediaPlayer = MediaPlayer.create(this, R.raw.ringtone);
       if (mediaPlayer != null) {
           mediaPlayer.start();
       }
   } catch (Exception e) {
       Log.e(TAG, "MediaPlayer error", e);
   }
   ```

### Build Performance Issues

**Problem**: Builds are very slow

**Solutions**:
1. Enable offline mode: `Preferences > Gradle > Offline work`
2. Increase Gradle memory in `gradle.properties`:
   ```properties
   org.gradle.jvmargs=-Xmx2048m -XX:MaxPermSize=512m
   org.gradle.parallel=true
   org.gradle.daemon=true
   ```
3. Enable instant run: `Settings > Build, Execution, Deployment > Instant Run`

## Resources

### Official Documentation

- [Android Developers](https://developer.android.com/)
- [Android Training](https://developer.android.com/training)
- [Material Design](https://material.io/design)
- [Gradle User Guide](https://docs.gradle.org/current/userguide/userguide.html)

### Key Android Guides

- [AlarmManager Guide](https://developer.android.com/reference/android/app/AlarmManager)
- [SQLite Database](https://developer.android.com/training/data-storage/sqlite)
- [Services](https://developer.android.com/guide/components/services)
- [BroadcastReceivers](https://developer.android.com/guide/components/broadcasts)
- [Testing](https://developer.android.com/training/testing)

### Tools

- [Android Debug Bridge (ADB)](https://developer.android.com/studio/command-line/adb)
- [Logcat](https://developer.android.com/studio/debug/am-logcat)
- [Layout Inspector](https://developer.android.com/studio/debug/layout-inspector)
- [Android Profiler](https://developer.android.com/studio/profile/android-profiler)

### Community

- [Stack Overflow - Android](https://stackoverflow.com/questions/tagged/android)
- [Reddit r/androiddev](https://www.reddit.com/r/androiddev/)
- [Android Developers Blog](https://android-developers.googleblog.com/)

---

## Getting Help

If you encounter issues not covered in this guide:

1. Check existing GitHub issues
2. Search Stack Overflow
3. Open a new GitHub issue with:
   - Detailed description of the problem
   - Steps to reproduce
   - Error messages/logs
   - Android version and device information
   - Expected vs. actual behavior

---

**Document Version**: 1.0
**Last Updated**: 2025-11-15
**Maintained By**: TinyAlarmClock Contributors
