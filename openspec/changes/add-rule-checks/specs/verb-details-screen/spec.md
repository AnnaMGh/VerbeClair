## ADDED Requirements

### Requirement: Unknown mood or tense
A mood or tense whose code is not one of the codes listed on the Notion API page ("Moods and tenses") SHALL be left out
of the conjugation sections. The rest of the verb is shown as usual, and the screen does not fail.

#### Scenario: Unknown mood
- **WHEN** a verb's stored data has a mood with a code the app does not know
- **THEN** that mood is not shown and every other mood is shown in the API order

#### Scenario: Unknown tense
- **WHEN** a known mood has a tense with a code the app does not know
- **THEN** that tense is not shown and the mood's other tenses are shown

#### Scenario: Scroll position across a rotation
- **WHEN** the list is scrolled to a tense and the device is rotated
- **THEN** the same mood and tense are at the top after the rotation, as before this change
