## ADDED Requirements

### Requirement: Test components
The design system SHALL provide, from Figma and the theme, in light and dark: a checkbox (49-152), a mood row with
expand arrow and tense chips in on/off and expanded/collapsed states (52-3100), an answer row in empty, typed, correct,
accent-only and failed states (52-154), a dialog with title, body and two text actions (49-155), an accent tip banner
with close (49-179), and a determinate linear progress. Touch targets are at least 48 dp. The answer row has no mic
until voice input exists.

#### Scenario: Failed answer row
- **WHEN** an answer row is failed
- **THEN** it shows the error border, the ✗ icon and the correction in the primary colour

#### Scenario: Mood off
- **WHEN** a mood row is off and expanded
- **THEN** its chips are dimmed and don't react to taps
