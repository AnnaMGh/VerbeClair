## ADDED Requirements

### Requirement: App bar
The app bar (Figma 7:56) SHALL show a back button labelled "Back" and an optional one-line title, in light and dark. The
verb details collapsed title uses the Title/Verb style (D-02).

#### Scenario: Without a title
- **WHEN** no title is given
- **THEN** only the back button is shown

#### Scenario: With a title
- **WHEN** a title is given
- **THEN** it follows the back button

### Requirement: Mood header
The mood header (Figma 7:60) SHALL show the primary accent bar and the mood name, and SHALL be announced as a heading.

#### Scenario: Mood title
- **WHEN** it shows "Indicatif"
- **THEN** it matches Figma 7:60 in light and dark

### Requirement: Conjugation row
The conjugation row (Figma 7:63) SHALL show one form made of parts styled as context (`on-surface-variant`), stem
(`on-surface`) or ending (`ending`, bold), wrapping when it does not fit, and read by a screen reader as one text. It
has no speaker button until listening to forms is added.

#### Scenario: With and without an ending
- **WHEN** a row has an ending part, and another has none
- **THEN** only the first shows a highlighted part

### Requirement: Tense card
The tense card (Figma 7:72) SHALL show the tense name and its conjugation rows on an outlined card with the surface
container low colour, in light and dark.

#### Scenario: One and six rows
- **WHEN** cards with one and six rows are shown
- **THEN** both match Figma 7:72

### Requirement: Synonym chip
The synonym chip (Figma 5:100) SHALL show a verb on the primary container colour and be tappable as a button, with a
touch target of at least 48 dp.

#### Scenario: Tap
- **WHEN** the user taps the chip
- **THEN** its click action runs once

### Requirement: Language fallback tag
The language fallback tag (Figma 152:15346) SHALL show "EN" and be read as "in English" (French: "en anglais",
Romanian: "în engleză").

#### Scenario: Screen reader
- **WHEN** a screen reader reaches the tag
- **THEN** it reads the translated "in English", not "EN"
