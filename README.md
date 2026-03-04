# PowerStateSMS

Android app that sends an SMS to a configured number whenever phone power state changes:
- Charging → Not charging
- Not charging → Charging

## Features
- Configurable destination number.
- Enable/disable toggle.
- Debounce protection (30 seconds) to prevent rapid duplicate texts.
- Includes timestamp and battery level in each SMS.
- GitHub Actions workflow to build a debug APK.

## Local development
1. Open project in Android Studio (latest stable).
2. Let Gradle sync.
3. Run on a physical Android device (Pixel 7 Pro supported).
4. Grant `SEND_SMS` permission when prompted.

## Build on GitHub Actions
Workflow file: `.github/workflows/android-apk.yml`

Each push/PR builds a debug APK and uploads it as an artifact named:
`power-state-sms-debug-apk`.

## Notes
This project is intended for personal use.
