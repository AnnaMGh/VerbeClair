## Purpose

Listening to a conjugated form: what is spoken, how playback starts and stops, and what happens when the device has no
French voice. It is the speech part of Notion D-13, with the hints of A-8.

## ADDED Requirements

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
When the device has no French voice, the speaker icons SHALL be disabled (dimmed). On Android, tapping one SHALL show the
snackbar "No French voice installed" with an **Install** action that opens the system's voice installation. On iOS, tapping
one does nothing. The app SHALL NOT crash, and every other part of the screen SHALL keep working. When a voice becomes
available, the icons SHALL become enabled without reopening the screen.

#### Scenario: Android without a voice
- **WHEN** no French voice is installed and the user taps an icon
- **THEN** the snackbar "No French voice installed" appears with "Install", and nothing is spoken

#### Scenario: Install
- **WHEN** the user taps "Install" on Android
- **THEN** the system voice installation opens

#### Scenario: iOS without a voice
- **WHEN** no French voice is installed on iOS and the user taps an icon
- **THEN** nothing happens

#### Scenario: Voice installed later
- **WHEN** the user installs a French voice and returns to the app
- **THEN** the icons are enabled

### Requirement: Platforms
Listening SHALL work on every supported Android version and on iOS 17 or later. Until the iOS slice ships, the iOS app
SHALL treat the voice as unavailable.

#### Scenario: Old Android
- **WHEN** the app runs on the lowest supported Android version with a French voice
- **THEN** forms are spoken
