# TinyAlarmClock

A lightweight, minimalist Android alarm clock application built with simplicity and reliability in mind.

![Android](https://img.shields.io/badge/Platform-Android-green.svg)
![API](https://img.shields.io/badge/API-21%2B-brightgreen.svg)
![License](https://img.shields.io/badge/License-Not%20Specified-lightgrey.svg)

## Overview

TinyAlarmClock is a simple yet functional alarm application for Android that allows users to set multiple one-time alarms with a clean, Material Design interface. The app features a digital clock display and an easy-to-use alarm management system.

## Features

- **Digital Clock Display**: Real-time digital clock and date display on the main screen
- **Multiple Alarms**: Set multiple independent one-time alarms
- **Material Design UI**: Clean interface with FloatingActionButton for adding alarms
- **Alarm Management**: Easy alarm creation via time picker dialog
- **Simple Deletion**: Tap any alarm in the list to delete it
- **Audio Alert**: Custom ringtone plays when alarm triggers
- **Persistent Storage**: Alarms stored in SQLite database
- **Wake Lock Support**: Ensures alarms trigger even when device is asleep

## System Requirements

- **Minimum SDK Version**: 21 (Android 5.0 Lollipop)
- **Target SDK Version**: 23 (Android 6.0 Marshmallow)
- **Tested on**: Android 5.1.1

## Installation

### Prerequisites

- Android Studio 2.1.3 or higher
- Android SDK with API level 23
- Gradle 2.1.3

### Building from Source

1. Clone the repository:
   ```bash
   git clone https://github.com/rakeshgangwar/TinyAlarmClock.git
   cd TinyAlarmClock
   ```

2. Open the project in Android Studio:
   - Launch Android Studio
   - Select "Open an existing Android Studio project"
   - Navigate to the cloned directory and select it

3. Sync Gradle dependencies:
   - Android Studio should automatically prompt to sync
   - Or manually: `Tools > Android > Sync Project with Gradle Files`

4. Build the project:
   - Select `Build > Make Project` or press `Ctrl+F9` (Windows/Linux) / `Cmd+F9` (Mac)

5. Run on device/emulator:
   - Connect an Android device or start an emulator
   - Click the "Run" button or press `Shift+F10`

### Installing APK

You can also build an APK for distribution:

```bash
./gradlew assembleRelease
```

The APK will be generated at `app/build/outputs/apk/app-release-unsigned.apk`

## Usage

### Setting an Alarm

1. Tap the floating action button (+) at the bottom right
2. Select the desired time using the time picker dialog
3. Tap "OK" to set the alarm
4. The alarm will appear in the list below the clock

### Deleting an Alarm

1. Tap on any alarm in the list
2. The alarm will be immediately removed and cancelled

### When Alarm Triggers

1. The alarm screen appears with a "WAKE UP!" message
2. The ringtone plays continuously
3. Tap "TURN OFF" to dismiss the alarm
4. The alarm is automatically removed from the database

## Project Structure

```
TinyAlarmClock/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/rakeshgangwar/tinyalarmclock/
│   │   │   │   ├── MainActivity.java          # Main screen with clock and alarm list
│   │   │   │   ├── AlarmReceiver.java         # BroadcastReceiver for alarm events
│   │   │   │   ├── AlarmToneService.java      # Service to handle alarm triggering
│   │   │   │   ├── ActiveAlarm.java           # Alarm notification screen
│   │   │   │   └── AlarmDatabase.java         # SQLite database helper
│   │   │   ├── res/
│   │   │   │   ├── layout/                    # XML layouts
│   │   │   │   ├── values/                    # Strings, colors, dimensions
│   │   │   │   ├── drawable/                  # Vector drawables
│   │   │   │   ├── mipmap/                    # App icons
│   │   │   │   └── raw/                       # Ringtone audio file
│   │   │   └── AndroidManifest.xml
│   │   ├── androidTest/                       # Instrumentation tests
│   │   └── test/                              # Unit tests
│   └── build.gradle                           # App-level build configuration
├── gradle/                                    # Gradle wrapper files
├── build.gradle                               # Project-level build configuration
├── settings.gradle                            # Project settings
└── README.md                                  # This file
```

## Dependencies

- **Android Support Library**: AppCompat v7, Design, Support v4 (v23.4.0)
- **JUnit**: 4.12 (for testing)

## Permissions

- `WAKE_LOCK`: Allows the app to prevent the device from sleeping when alarm triggers

## Known Issues

### Alarm Timing Precision

**Issue**: Alarms may be delayed by several seconds and not trigger at the exact time.

**Reason**: In newer Android APIs (21+), alarm delivery is inexact by default. The operating system may shift alarms to minimize device wakeups and conserve battery. While the app uses `setExact()` and `setExactAndAllowWhileIdle()` APIs for strict delivery, some delay may still occur.

**Impact**: Alarms trigger within the same minute but may be a few seconds late.

### 24-Hour Time Format

**Issue**: The alarm list displays times in 24-hour format only.

**Reason**: The current implementation uses a single database column (`alarm_time`) storing the time as "HH MM". The string is used for both display and database operations, making 12-hour format conversion complex without database schema changes.

**Workaround**: Users familiar with 24-hour format will find this acceptable. Future versions may implement a separate display format.

## Technical Debt

- Code requires refactoring for better maintainability
- Database access should be moved to background threads
- String manipulation for time formatting should be improved
- MediaPlayer lifecycle management could be enhanced
- Lack of repeating alarm functionality
- No snooze feature
- Limited test coverage

## Future Enhancements

- Support for repeating alarms (daily, weekly, weekdays, weekends)
- Snooze functionality
- Custom ringtone selection
- Vibration support
- Alarm labels/descriptions
- 12-hour time format display option
- Alarm volume control
- Gradual volume increase
- Multiple alarm tones

## Contributing

Contributions are welcome! If you'd like to contribute to this project:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/YourFeature`)
3. Commit your changes (`git commit -m 'Add some feature'`)
4. Push to the branch (`git push origin feature/YourFeature`)
5. Open a Pull Request

Please ensure your code follows Android development best practices and includes appropriate comments.

## Development

For detailed development information, see [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md).

For architecture and design details, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## License

License information not currently specified. Please contact the repository owner for licensing details.

## Author

**Rakesh Gangwar**

## Acknowledgments

- Built using Android Studio and Material Design components
- Ringtone audio file included in the project resources

## Support

For issues, questions, or suggestions, please open an issue on the GitHub repository.

---

**Note**: This is an educational project demonstrating basic Android alarm functionality. For production use, consider implementing additional error handling, testing, and feature enhancements.
