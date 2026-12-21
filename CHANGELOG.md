# Changelog

## 1.0.2
- Adjusted layout dimensions so the title, tape controls, and keypad fit more comfortably.
- Targeted Android 14 (API 34) to avoid Android 15 forced edge-to-edge overlap for this release.
- Grand Total (G) is now recorded as a dedicated tape row. Repeated G presses update that row instead of duplicating it.
- G rows are excluded from the source-results sum to prevent double counting; deleting G does not affect normal entries.

## 1.0.1
- Persist calculation tape locally across app restarts.
- Editing a tape row replaces that row when confirmed.
- Deleting a row updates saved data and Grand Total.

## 1.0.0
- Initial tape calculator implementation.


## 1.0.3
- After pressing equals, entering a new number starts a fresh calculation and does not reuse the previous result.
- Grand Total (G) is recorded/updated only in the tape and no longer changes the main display or calculator input state.
- Removed the always-visible duplicate grand-total banner.
- Added persistent light/dark theme toggle in the title bar.
