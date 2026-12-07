## ADDED Requirements

### Requirement: Verb details
The local verb database SHALL provide one verb by slug with everything *Get verb details* returns: properties,
translation, definition and their language, synonyms in order, and moods, tenses and forms in display order. It SHALL
be observable: a new value follows every change of that verb, and a missing or deleted verb is reported as absent. A
read failure SHALL end the stream with its exception, for the collector to handle once; it is not wrapped in a
typed result, because an observed stream ends at the failure either way (N-17 covers one-shot functions).

#### Scenario: Existing verb
- **WHEN** terminer is observed
- **THEN** its details are returned with moods, tenses and forms in the API order

#### Scenario: Unknown slug
- **WHEN** a slug that is not stored is observed
- **THEN** it is reported as absent

#### Scenario: Replaced while observed
- **WHEN** the observed verb is replaced with new data
- **THEN** the new details are reported, never a mix of old and new

#### Scenario: Deleted while observed
- **WHEN** the observed verb is deleted
- **THEN** it is reported as absent

#### Scenario: Read failure
- **WHEN** the database cannot be read
- **THEN** the stream reports a local data error
