## MODIFIED Requirements

### Requirement: Opening a verb
Tapping a cell SHALL open that verb's details: as a new screen outside the list–detail layout, and in the right pane in
it. Coming back to the list SHALL keep the scroll position, search, filters and tab.

#### Scenario: Tap a cell
- **WHEN** the user taps the terminer cell
- **THEN** terminer's details are shown

#### Scenario: Back to the list
- **WHEN** the user leaves the list and comes back
- **THEN** the list is at the same scroll position, with the same search, filters and tab

### Requirement: Navigation bar and rail
The verb list SHALL be shown with the bottom bar when the window is narrower than 600 dp, and with the navigation rail
on the left at 600 dp or wider. In both, Verbs is selected. The size class is read from the current window, so
rotating or resizing switches between bar and rail and keeps the screen's state. The Tests and Settings destinations
are not built yet. Tapping the selected Verbs destination while verb details are open returns to the list (NV-2).

#### Scenario: Phone portrait
- **WHEN** the window is 393 dp wide
- **THEN** the bottom bar is shown with Verbs selected

#### Scenario: Rotate to landscape
- **WHEN** the phone is rotated to landscape (852 × 393 dp)
- **THEN** the rail replaces the bottom bar, Verbs is still selected, and the search, filters and scroll position are
  kept

#### Scenario: Re-tap Verbs
- **WHEN** verb details are open and the user taps Verbs
- **THEN** the list is shown

### Requirement: Tablet list–detail layout
When the window is at least 600 dp wide and at least 480 dp high, the screen SHALL show a list–detail layout next to
the rail: the verb list in a 360 dp pane on the left (top bar, tabs, active choices row and list), a divider, and a
right pane. Tapping a cell selects it: the cell background becomes `secondary-container` and the right pane shows that
verb's details. With nothing selected, the right pane shows the Neutral empty state with the title "Choose a verb to see
its conjugation", and no button, except that while the first steps card is shown it shows the top 10 panel (Top 10
panel on tablets). The first steps card is the first item of the left pane. On Medium width, back first clears the
selection. Rotating or resizing keeps the selection and scroll position.

#### Scenario: Tablet portrait
- **WHEN** the screen is shown at 834 × 1194 dp
- **THEN** the rail, the 360 dp list pane and the right pane are shown, with the list pane matching Figma TP-01

#### Scenario: Tablet landscape
- **WHEN** the screen is shown at 1194 × 834 dp
- **THEN** the list pane matches Figma TL-01

#### Scenario: Selecting a verb on a tablet
- **WHEN** the user taps the terminer cell on a tablet
- **THEN** the terminer cell shows the selected background and the right pane shows terminer's details

#### Scenario: Nothing selected
- **WHEN** no verb is selected on a tablet and the first steps card is not shown
- **THEN** the right pane shows "Choose a verb to see its conjugation"

#### Scenario: Nothing selected with the card shown
- **WHEN** no verb is selected on a tablet and the first steps card is shown
- **THEN** the right pane shows the top 10 panel and the left pane starts with the card (Figma TP-07, TL-07)

### Requirement: Top 10 panel on tablets
On a tablet (list–detail layout), while the first steps card is shown and no verb is selected, the right pane SHALL show
the top 10 panel instead of the empty state: the title "Does any of these catch your eye?" and a plain list of the 10
most frequent non-reflexive verbs (the verb data's most-frequent sort with the Non-reflexive filter, 10 items), from the
most to the least frequent: être, avoir, aller, faire, dire, pouvoir, vouloir, savoir, voir, devoir. Each row shows the
infinitive only, with no score, rank, button or chevron. The panel title is translated in French (formal) and Romanian
(informal): "L'un de ces verbes vous attire-t-il ?" and "Îți atrage atenția vreunul dintre aceste verbe?". Tapping a verb
in the panel behaves like tapping its cell in the list. When the card is closed or hidden, or a verb is selected, the
panel is not shown and the right pane behaves as in the tablet list–detail layout. If the selection is cleared while the
card is still shown, the panel comes back.

#### Scenario: Card shown, nothing selected
- **WHEN** the card is shown on a tablet and no verb is selected
- **THEN** the right pane shows the title and the 10 verbs from être to devoir, with no reflexive verb such as "se
  pouvoir" (Figma TP-07 and TL-07)

#### Scenario: Tap a verb in the panel
- **WHEN** the user taps "aller" in the panel
- **THEN** the aller cell in the list shows the selected background, and the panel is replaced by aller's details in the
  right pane

#### Scenario: Tap a verb in the list
- **WHEN** the card is shown and the user taps the terminer cell
- **THEN** the panel is replaced by terminer's details

#### Scenario: Selection cleared
- **WHEN** the card is still shown and the selection is cleared (back on Medium width)
- **THEN** the panel is shown again

#### Scenario: Card closed
- **WHEN** the user closes the card on a tablet
- **THEN** the right pane shows "Choose a verb to see its conjugation"

#### Scenario: Card hidden by a search
- **WHEN** the card is hidden because the search box has text
- **THEN** the right pane shows "Choose a verb to see its conjugation"

#### Scenario: Dark mode
- **WHEN** the panel is shown with the device in dark mode
- **THEN** it matches the dark frames TP-07 and TL-07
