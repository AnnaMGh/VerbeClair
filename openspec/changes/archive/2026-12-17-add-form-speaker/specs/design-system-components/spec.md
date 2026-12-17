## MODIFIED Requirements

### Requirement: Conjugation row
The conjugation row (Figma 7:63) SHALL show one form made of parts styled as context (`on-surface-variant`), stem
(`on-surface`) or ending (`ending`, bold), wrapping when it does not fit, and read by a screen reader as one text. When
given a listen action, it SHALL show Figma's 18 dp Listen icon on its right, in a touch area of at least 48 dp, labelled
"Listen: \<form>". The icon is drawn disabled when listening is unavailable: `on-surface-variant` at 30% opacity (Figma X-08, instance 52:283), and it still takes taps. A row without a listen action has no icon.

#### Scenario: With and without an ending
- **WHEN** a row has an ending part, and another has none
- **THEN** only the first shows a highlighted part

#### Scenario: Listen button
- **WHEN** a row has a listen action and is tapped on its icon
- **THEN** the action is called once

#### Scenario: Disabled
- **WHEN** listening is unavailable
- **THEN** the icon is dimmed and a tap on it still calls the action

#### Scenario: Previews
- **WHEN** the component previews are opened
- **THEN** the row has a light and a dark preview for each state (with the icon, with the icon disabled), each preceded by the Figma URL of its frame

### Requirement: Snackbar
The design system SHALL provide a Snackbar built from Figma `Snackbar` (node 7:144): a 20 dp icon and a message in
Body/Medium on `inverse-surface`, at least 48 dp high, with `radius/sm` corners and the Elevation/Level 2 shadow, and an
optional action in `inverse-primary` (Label/Large) that calls a callback when tapped. The icon is chosen by the caller (the alert icon by default, the cloud-off icon for "No French voice installed"). A snackbar with an action stays long enough to be read and tapped. Colours, spacing and radius come
from the theme tokens.

#### Scenario: Light and dark mode
- **WHEN** the snackbar is shown in light or in dark mode
- **THEN** it uses the `inverse-surface`, `inverse-on-surface` colours of that mode, as in Figma

#### Scenario: Action
- **WHEN** the snackbar has an action and the user taps it
- **THEN** the action's callback is called

#### Scenario: Previews
- **WHEN** the component previews are opened
- **THEN** the snackbar has a light and a dark preview, each preceded by the Figma URL of the frame it shows: node 169:226 ("Snackbar · Favourite update failed"), and node 62:8239 light / 62:8299 dark ("No French voice installed", with the action and the cloud-off icon), instances of node 7:144
