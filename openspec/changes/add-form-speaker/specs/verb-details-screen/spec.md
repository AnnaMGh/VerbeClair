## MODIFIED Requirements

### Requirement: Built from the design system and Figma
The screen SHALL match its Figma frames (D-01…D-07, X-08, PL-02, the details panes of TP-01, TL-01, TP-05 and TL-05,
light and dark) and SHALL use design-system components and theme tokens only. On a phone it shows the white flag stripe
behind its content (N-14). The system light or dark setting applies (N-5).

#### Scenario: Light mode
- **WHEN** a state of the screen is shown in light mode
- **THEN** it matches its Light frame

#### Scenario: Dark mode
- **WHEN** a state of the screen is shown in dark mode
- **THEN** it matches its Dark frame

## ADDED Requirements

### Requirement: Speaker icon on every form
Every form row, in every mood and tense, SHALL have a speaker icon on its right (Figma 7:63, instance 52:283: 18 dp
glyph), with a touch area of at least 48 dp. Its accessible label SHALL be "Listen: \<form>", in the app language, where
\<form> is the full displayed form (for example "Listen: je termine"). What it speaks is defined by the `form-speech`
capability. A paired one-row card SHALL count the icon when it decides whether its row fits without wrapping.

#### Scenario: Every row
- **WHEN** terminer is shown
- **THEN** each form row has a speaker icon, as in D-01

#### Scenario: Screen reader
- **WHEN** a screen reader focuses the icon of "je termine"
- **THEN** it reads "Listen: je termine" as a button, and the row's text is still read as one item

#### Scenario: Touch area
- **WHEN** the icon is tapped anywhere in its 48 dp area
- **THEN** it speaks the form

#### Scenario: Paired cards
- **WHEN** two one-row cards fit side by side only without the icons
- **THEN** each card is full width

#### Scenario: Phone landscape and tablet
- **WHEN** the screen is shown in phone landscape, or in the tablet details pane
- **THEN** the icons appear on every row, as in PL-02, TP-01 and TL-01

#### Scenario: Light and dark
- **WHEN** the icons are shown in light or in dark mode
- **THEN** they use the colours of that mode, as in Figma

### Requirement: No French voice state
When the device has no French voice, the screen SHALL show the speaker icons disabled and, after a tap on an icon, a
snackbar: on Android "No French voice installed" with "Install", as in X-08; on iOS "No French voice is installed on this
device" without an action. When the speech engine cannot start, the icons are disabled the same way and a tap shows
"Speech isn’t working. Restart the app and try again." with "Restart" on Android. The `form-speech` capability defines
what the actions do. The texts come in en, fr and ro.

#### Scenario: X-08
- **WHEN** no French voice is installed
- **THEN** the screen matches X-08, light and dark

#### Scenario: Engine does not start
- **WHEN** the speech engine cannot start and an icon is tapped
- **THEN** the icons are dimmed and the "Speech isn’t working" snackbar is shown, with "Restart" on Android

#### Scenario: Languages
- **WHEN** the app language is fr or ro
- **THEN** the label "Listen: \<form>", the snackbar messages and their actions are in that language
