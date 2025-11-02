# XpertEye Launcher

An Android launcher application that configures device rotation settings and launches the XpertEye VK application.

## Overview

This application automatically:
1. Sets the device rotation to landscape mode (270 degrees)
2. Disables automatic screen rotation
3. Launches the XpertEye VK application (bzh.ama.xperteye.vk)

## Features

- **Rotation Configuration**: Sets `user_rotation` to 3 (270° landscape) and disables `accelerometer_rotation`
- **Automatic Launch**: Opens the XpertEye app with the SplashScreenActivity
- **Permission Handling**: Requests necessary permissions (WRITE_SETTINGS) on first run
- **Self-closing**: Launcher closes itself after completing its tasks

## Technical Details

### System Commands Executed

```bash
settings put system user_rotation 3
settings put system accelerometer_rotation 0
```

### Target Application

- Package: `bzh.ama.xperteye.vk`
- Activity: `bzh.ama.xperteye.SplashScreenActivity`

### Permissions Required

- `WRITE_SETTINGS`: Required to modify system rotation settings
- `WRITE_SECURE_SETTINGS`: May be required depending on Android version

## Installation

### Building the APK

1. Open the project in Android Studio
2. Build > Build Bundle(s) / APK(s) > Build APK(s)
3. The APK will be generated in `app/build/outputs/apk/`

### Command Line Build

```bash
./gradlew assembleDebug
```

### Installation and Setup

1. Install the APK on your Android device
2. On first launch, grant WRITE_SETTINGS permission when prompted
3. For system-level permissions, you may need to grant via ADB:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell pm grant bzh.ama.xperteyelauncher android.permission.WRITE_SECURE_SETTINGS
```

## Usage

Simply tap the "XpertEye Launcher" icon. The app will:
1. Configure rotation settings
2. Launch XpertEye
3. Close itself automatically

## Requirements

- Android 6.0 (API 23) or higher
- XpertEye VK app must be installed on the device
- WRITE_SETTINGS permission (granted on first run)
- May require WRITE_SECURE_SETTINGS for some Android versions (grant via ADB)

## Project Structure

```
BodyWornXe/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/bzh/ama/xperteyelauncher/
│   │       │   └── MainActivity.kt
│   │       ├── res/
│   │       │   ├── values/
│   │       │   │   ├── strings.xml
│   │       │   │   ├── colors.xml
│   │       │   │   └── themes.xml
│   │       │   └── mipmap-*/
│   │       └── AndroidManifest.xml
│   ├── build.gradle
│   └── proguard-rules.pro
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## Troubleshooting

### Permission Denied Errors

If you see permission errors:
1. Ensure WRITE_SETTINGS permission is granted
2. Grant WRITE_SECURE_SETTINGS via ADB:
   ```bash
   adb shell pm grant bzh.ama.xperteyelauncher android.permission.WRITE_SECURE_SETTINGS
   ```

### XpertEye App Not Launching

- Verify XpertEye VK is installed
- Check the package name is correct: `bzh.ama.xperteye.vk`
- The app will attempt a fallback launch if the specific activity fails

## License

This is a utility launcher application for XpertEye VK.
