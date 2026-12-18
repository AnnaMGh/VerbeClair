## MODIFIED Requirements

### Requirement: Test attempts and last test score
The user database SHALL be able to store test attempts: the date, the selected tenses and, for every checked line, the
mood code, tense code, person, typed text and result (correct, correct without accents, failed). A verb's last test
score SHALL be the correct lines ÷ checked lines of its latest attempt, as a whole percentage rounded half up. A verb
with no attempt has no score. Lines correct without accents count as correct. A review session SHALL store, for each verb,
one review attempt holding the cards of that verb checked in the session; the latest attempt of either kind, test or
review, sets the last test score (RV-4). A finished test SHALL be stored with its lines at once or not at all. The review
screens that write review attempts come in a later change.

#### Scenario: Never tested
- **WHEN** a verb has no stored attempt
- **THEN** it has no last test score

#### Scenario: Latest attempt counts
- **WHEN** terminer has an attempt at 60% followed by a later attempt with 8 of 10 lines correct
- **THEN** its last test score is 80%

#### Scenario: Rounding
- **WHEN** the latest attempt has 2 of 3 lines correct
- **THEN** the last test score is 67%

#### Scenario: A later review session counts
- **WHEN** terminer has a test attempt at 80% followed by a later review session at 50%
- **THEN** its last test score is 50%

#### Scenario: Review session of several tenses
- **WHEN** one review session checks two tenses of avoir with 9 of 12 lines correct in total
- **THEN** avoir's last test score is 75%

#### Scenario: Accent-only answers
- **WHEN** the latest attempt has 9 correct lines, 1 line correct without accents, and no failed line
- **THEN** the last test score is 100%

## ADDED Requirements

### Requirement: Starting selection of a verb
The user database SHALL keep, per verb slug, the tenses selected in its last finished test, by mood and tense codes.
Updating the app SHALL keep every favourite and attempt already stored.

#### Scenario: Selection replaced
- **WHEN** terminer is tested again with other tenses
- **THEN** only the new selection is kept

#### Scenario: Update from the previous version
- **WHEN** an app holding favourites and attempts is updated
- **THEN** they are all still there
