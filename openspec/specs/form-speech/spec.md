# form-speech Specification

## Purpose
Listening to a conjugated form: what is spoken, how playback starts and stops, and what happens when the device has no
French voice. It is the speech part of Notion D-13, with the hints of A-8.

## Requirements

### Requirement: What is spoken
Tapping a form's speaker icon SHALL speak that form in French (`fr-FR`) with the device's built-in voice, with no network
call. The spoken text SHALL be the form's pronunciation hint when it has one; otherwise it SHALL be the displayed form
with only its first pronoun and its first (default) spelling. The text on screen SHALL NOT change.

#### Scenario: Plain form
- **WHEN** the user taps the icon of "il/elle termine" in terminer, Présent
- **THEN** the voice says "il termine"

#### Scenario: Pronunciation hint
- **WHEN** the form "ils/elles président" has the hint "ils préside" and its icon is tapped
- **THEN** the voice says "ils préside" and the row still shows "ils/elles président"

#### Scenario: Agreement variants
- **WHEN** a row shows several spellings of one form and its icon is tapped
- **THEN** the voice says only the first spelling

#### Scenario: Flight mode
- **WHEN** the device is offline and an icon is tapped
- **THEN** the form is still spoken

### Requirement: One form at a time
Only one form SHALL be spoken at a time. Tapping another icon SHALL stop the current form and speak the new one. Tapping
the icon of the form being spoken SHALL speak that form again from its start. Speech SHALL stop when the user leaves the
screen or opens another verb, and when the app goes to the background.

#### Scenario: Another icon
- **WHEN** a form is being spoken and the user taps another icon
- **THEN** the first stops and the second is spoken

#### Scenario: Same icon
- **WHEN** a form is being spoken and the user taps its icon again
- **THEN** it is spoken again from the start

#### Scenario: Leaving
- **WHEN** a form is being spoken and the user goes back, opens a synonym or switches tab
- **THEN** speech stops

### Requirement: No French voice
When the device has no French voice, the speaker icons SHALL be disabled (dimmed) but still take taps. Tapping one SHALL
speak nothing and show a snackbar: on Android "No French voice installed" with an **Install** action that opens the
system's voice installation (the text-to-speech settings when the device has no installation screen); on iOS, where no
voice can be installed from the app, "No French voice is installed on this device" with no action. The snackbar stays
long enough to be read and tapped. The app SHALL NOT crash, and every other part of the screen SHALL keep working. The
device SHALL be looked at again whenever the screen comes back to the front, so a voice installed meanwhile enables the
icons without reopening the screen.

#### Scenario: Android without a voice
- **WHEN** no French voice is installed and the user taps an icon
- **THEN** the snackbar "No French voice installed" appears with "Install", and nothing is spoken

#### Scenario: Install
- **WHEN** the user taps "Install" on Android
- **THEN** the system voice installation opens

#### Scenario: No installation screen
- **WHEN** the user taps "Install" on a device with no voice installation screen
- **THEN** the text-to-speech settings open, or nothing happens when there are none, and the app does not crash

#### Scenario: iOS without a voice
- **WHEN** no French voice is installed on iOS and the user taps an icon
- **THEN** the snackbar "No French voice is installed on this device" appears without an action, and nothing is spoken

#### Scenario: Several taps without a voice
- **WHEN** no French voice is installed and the user taps icons several times while the snackbar is shown
- **THEN** one snackbar is shown, and once it is gone the next tap shows it again

#### Scenario: Voice available while the snackbar is shown
- **WHEN** the snackbar is shown and a French voice becomes available
- **THEN** the snackbar goes away

#### Scenario: Tap while the engine is starting
- **WHEN** the user taps an icon before the speech engine has started and the device turns out to have no French voice
- **THEN** nothing is spoken and the same snackbar appears

#### Scenario: Voice installed later
- **WHEN** the user installs a French voice and returns to the app
- **THEN** the icons are enabled

### Requirement: Speech engine unavailable
When the device's speech engine cannot start, the speaker icons SHALL be disabled (dimmed) but still take taps. Tapping
one SHALL speak nothing, look at the engine again, and show the snackbar "Speech isn’t working. Restart the app and try
again." On Android the snackbar has a **Restart** action that restarts the app and reopens the verb that was open. Where
the platform cannot restart the app (iOS), the snackbar has no action.

#### Scenario: Engine does not start
- **WHEN** the speech engine cannot start and the user taps an icon
- **THEN** the snackbar "Speech isn’t working. Restart the app and try again." appears with "Restart" on Android, and nothing is spoken

#### Scenario: Restart
- **WHEN** the user taps "Restart"
- **THEN** the app restarts and opens the same verb's details

#### Scenario: Engine recovers
- **WHEN** the engine starts on a later look
- **THEN** the icons are enabled

### Requirement: Platforms
Listening SHALL work on every supported Android version and on iOS 17 or later.

#### Scenario: Old Android
- **WHEN** the app runs on the lowest supported Android version with a French voice
- **THEN** forms are spoken
