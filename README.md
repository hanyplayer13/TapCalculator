# Tape Calculator

Android application source project. Display name: **Tape Calculator**.

## Version 1.0.2 changes
- Improved vertical spacing and reduced fixed control heights.
- Status and navigation bars are kept outside app content on supported Android versions (target SDK 34).
- G adds a dedicated `G / Grand Total` row to the tape. Repeated presses update the existing G row.
- G rows are excluded from the sum of normal operation results; deleting the G row leaves normal operations unchanged.

## Features
- Four arithmetic operations with chained calculation.
- Grand Total (G) sums the result of every normal recorded operation.
- Delete individual tape rows, clear the tape, decimal input, sign toggle, backspace.
- Tap a normal tape row to edit it; confirming replaces the original row.
- Tape entries are saved locally and restored after restarting the app.

## Build an APK
Open GitHub Actions and run **Build Tape Calculator APK**. Download the `Tape-Calculator-APK` artifact. It contains `app-debug.apk`.

Local build requirements: JDK 17, Gradle 8.9, Android SDK platform 35 and build-tools 35.0.0. Run `gradle assembleDebug` from this folder.


### Version 1.0.3 changes
- A new number entered after `=` starts an independent calculation; press an operator first to continue from the displayed result.
- `G` adds or updates a single Grand Total row in the tape without changing the current calculator display. The Grand Total row is excluded from subsequent Grand Total sums.
- Use the moon/sun button in the title bar to switch between light and dark themes. The choice is saved.
