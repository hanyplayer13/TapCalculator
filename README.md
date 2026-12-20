# Tape Calculator

Android application source project. Display name: **Tape Calculator**.

## Implemented in v1.0.1
- Four arithmetic operations with chained calculation (each completed pair is recorded on the tape).
- Grand Total (G) sums the result of every recorded tape row.
- Delete an individual tape row; Grand Total recalculates automatically.
- Clear the tape, decimal input, sign toggle, backspace, and result display.
- Tap a tape row to edit it; confirming replaces the original row.
- Tape entries are saved locally and restored after restarting the app.
- Persian UI labels with Western digits; large-screen friendly responsive vertical layout.

## Build an APK
The project includes a GitHub Actions workflow. Upload this folder to a GitHub repository, then open **Actions → Build Tape Calculator APK → Run workflow**. Download the `Tape-Calculator-debug-apk` artifact; it contains `app-debug.apk` which can be installed on Android (enable installation from that source when prompted).

Local build requirements: JDK 17, Gradle 8.9, Android SDK platform 35 and build-tools 35.0.0. Run `gradle assembleDebug` from this folder.

## Notes
This source package is prepared, but an APK has not yet been compiled or device-tested in this environment. Version: 1.0.0.

See [CHANGELOG.md](CHANGELOG.md) for changes.
