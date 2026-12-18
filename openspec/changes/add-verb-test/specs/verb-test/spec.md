## Purpose

Testing how well the user conjugates one verb: choosing tenses, typing the forms, checking them and seeing the score.
Sources: Notion TS-1…TS-4, T-1, T-2, T-4…T-9, T-11, NV-3, N-4, N-6, N-15; Figma TS, TE, PL-03, TP-03, TL-03.

## ADDED Requirements

### Requirement: Opening and leaving test setup
The test button on the verb list, the verb details and "Test être" SHALL open test setup for that verb, without the
bottom bar or rail (NV-3). The title is "Test: <infinitive>", with "Last score: <n>%" or "Not tested yet" below. Back
SHALL return to the screen it was opened from, unchanged.

#### Scenario: Never tested
- **WHEN** the user taps the test button of a never-tested terminer
- **THEN** "Test: terminer" and "Not tested yet" are shown, with no bottom bar or rail

#### Scenario: Back
- **WHEN** the user opens setup from a scrolled list and goes back
- **THEN** the list is shown at the same position with the same search and filters

### Requirement: Choosing moods and tenses
Setup SHALL show one row per mood of the verb, in the order of D-3, with a checkbox, the French mood name and an arrow
that shows or hides its tense chips. Chips follow the data order. Infinitif présent SHALL never be offered. Turning a
mood on selects all its tenses; turning it off greys its chips, which can't be tapped; deselecting its last tense turns
it off. The Infinitif and Indicatif rows start expanded, the others collapsed (TS-01).

#### Scenario: Turn a mood on and off
- **WHEN** the user turns on Impératif and then turns it off
- **THEN** its tenses are first all selected, then greyed and unresponsive

#### Scenario: Infinitif
- **WHEN** setup opens for terminer
- **THEN** the Infinitif row offers only Passé

#### Scenario: Last tense deselected
- **WHEN** the user deselects the only selected tense of Conditionnel
- **THEN** Conditionnel is off

### Requirement: Default selection
The first test of a verb SHALL start with Indicatif Présent, Passé composé, Imparfait and Futur simple, Conditionnel
Présent and Subjonctif Présent, those the verb has. A later test SHALL start from the selection of that verb's last
finished test, keeping only tenses the verb still has.

#### Scenario: First test
- **WHEN** setup opens for a never-tested terminer
- **THEN** exactly those six tenses are selected

#### Scenario: Later test
- **WHEN** the user finishes a test with only Indicatif Présent and opens setup again
- **THEN** only Indicatif Présent is selected

### Requirement: Starting the test
"OK" SHALL be enabled only when at least one tense is selected. It starts the test with the selected tenses, mood by
mood in D-3 order.

#### Scenario: Nothing selected
- **WHEN** no tense is selected
- **THEN** OK is disabled (TS-03)

### Requirement: One tense at a time
The test SHALL show the infinitive, the mood and tense names, the progress "n / total" with a bar, and one line per
person in data order. A tense with no person has one line with no person label. Two spellings of one person make one
line.

#### Scenario: Two spellings
- **WHEN** payer's Indicatif Présent is tested
- **THEN** there is one "je" line, and both "paye" and "paie" are correct

### Requirement: Fixed start of a line
Each line SHALL show the preposition, conjunction and pronoun of the form as fixed text; the user types the rest, from
the semi-auxiliary to the conjugation, joined as the app writes forms. Impératif and Participe show nothing fixed;
Gérondif shows "en".

#### Scenario: Reflexive and Impératif
- **WHEN** s'appeler is tested in Indicatif Présent and Impératif Présent
- **THEN** the user types "m'appelle" after "je", and "appelle-toi" with nothing fixed

### Requirement: Checking answers
"Next" SHALL be enabled only when every box has a non-space character. It compares each answer ignoring case, extra
spaces and apostrophe style. Any agreement variant is accepted. An exact match is correct. A match differing only in
accents, `œ`/`oe`, `ç`/`c` or a hyphen typed as a space is correct and shows the matched spelling in parentheses.
Anything else is failed and shows the first (preferred) spelling in parentheses. Each result SHALL be shown by an icon
as well as a colour, and be readable by a screen reader.

#### Scenario: Correct, accent only, failed
- **WHEN** the answers are "as terminé", "ai termine" and "avons terminer"
- **THEN** they are marked ✓, ✓ with "(ai terminé)", and ✗ with "(avons terminé)"

#### Scenario: Apostrophe and hyphen
- **WHEN** the user types "m’appelle" and "appelle toi"
- **THEN** the first is correct and the second is correct with "(appelle-toi)"

#### Scenario: Several accepted spellings, wrong answer
- **WHEN** the user types "pai" for payer's "je"
- **THEN** it is failed with "(paye)"

#### Scenario: Empty box
- **WHEN** one box holds only spaces
- **THEN** Next is disabled

### Requirement: After checking
Boxes SHALL become read-only and the typing buttons SHALL be replaced by "Continue", or "Finish" on the last tense.
Continue opens the next selected tense; Finish opens the score.

#### Scenario: Last tense
- **WHEN** the last tense is checked
- **THEN** the button reads "Finish"

### Requirement: Skip and Finish test
"Skip" and "Finish test" SHALL always be enabled before checking. Skip opens the next tense, or the score on the last
one. Finish test opens the score. Neither the skipped tense nor the tenses left count or save any line.

#### Scenario: Skip
- **WHEN** the user skips tense 2 of 6
- **THEN** tense 3 opens and tense 2 is not in the score

#### Scenario: Finish test on the first tense
- **WHEN** the user taps Finish test before checking anything
- **THEN** "No tense checked" is shown

### Requirement: Leaving a test
Back during a test SHALL ask "Leave the test?" / "Your answers won't be saved." with "Stay" and "Leave". Leave returns
to the screen the test was opened from and saves nothing. Typed answers survive rotation and resizing. A test SHALL NOT
be restored after the app is killed, and nothing of it is saved.

#### Scenario: Leave
- **WHEN** the user goes back on tense 3 and taps Leave
- **THEN** no attempt is saved and the last score is unchanged

#### Scenario: Rotate while typing
- **WHEN** the user rotates the phone after typing two answers
- **THEN** both answers are still there

### Requirement: Score screen
After the last tense or Finish test, the app SHALL show the percentage of correct lines among checked lines in a ring,
"<c> of <t> lines correct", "<infinitive> · <n> tenses checked (<t> lines)" and "Closes in <s> s" counting down from 5.
With nothing checked it shows "No tense checked" and "Nothing is saved; your last score is unchanged.". It closes after
5 s, on X or on back, to the screen the test was opened from, which shows the new score. With TalkBack or VoiceOver on
it SHALL NOT close by itself and shows no countdown.

#### Scenario: Score shown on the list
- **WHEN** a test started from the list ends with 8 of 10 lines correct
- **THEN** "80%" is shown, and after 5 s terminer's cell shows "80%"

#### Scenario: Screen reader
- **WHEN** a screen reader is on
- **THEN** the score screen stays until the user closes it

### Requirement: Saving the attempt
When the score screen opens, the app SHALL save the attempt (date, selected tenses and, per checked line, mood,
tense, person, typed text and result) and the selection as the verb's starting selection. With no tense checked only the
selection is saved. The attempt and the selection are saved together or not at all. When saving fails, the score is
still shown, with the snackbar "Couldn't save your test.".

#### Scenario: Saving fails
- **WHEN** the score screen opens and the write fails
- **THEN** the score and the snackbar are shown, and the verb's last score is unchanged

#### Scenario: Nothing checked
- **WHEN** a never-tested verb's test ends with no tense checked
- **THEN** the verb has no attempt and no score, and the next test starts from that selection

### Requirement: Accent tip
When a test starts, a banner under the header SHALL show one of tips 1–6 of the table below, at random and never the
previous one, with a close button. It disappears at the first Next, Skip or close and stays away for that test.

#### Scenario: A different tip
- **WHEN** the user starts a second test
- **THEN** the tip differs from the first one

#### Scenario: Closed
- **WHEN** the user closes the tip and continues to the next tense
- **THEN** no tip is shown

### Requirement: Layouts and appearance
Setup, test and score SHALL follow the Figma frames in light and dark mode. Phone portrait: full width. Phone
landscape: the test controls (header, tip, buttons) stay in a fixed left column and the lines scroll on the right
(PL-03). Tablet: one centred column at most 600 dp wide, with the bottom bar spanning the window (TP-03, TL-03). Setup
and score use that centred column on every wide window. Lines SHALL stay reachable with the keyboard open and with
large text.

#### Scenario: Phone portrait
- **WHEN** a test runs on a phone in portrait, light or dark
- **THEN** header, lines and bottom buttons fill the width as TE-01

#### Scenario: Phone landscape
- **WHEN** a test runs on a phone in landscape, light or dark
- **THEN** the controls are on the left and the lines on the right

#### Scenario: Tablet
- **WHEN** a test runs on a tablet, light or dark
- **THEN** the content is a centred column with no rail

### Requirement: Test text is localised
All fixed text SHALL be in the app language (English, French, Romanian), with the plural forms of each. Mood and tense
names stay French.

| English | French | Romanian |
|---|---|---|
| Test: %s | Test : %s | Test: %s |
| Last score: %d% | Dernier score : %d % | Ultimul scor: %d% |
| Not tested yet | Pas encore testé | Încă netestat |
| OK | OK | OK |
| Next / Continue / Finish | Suivant / Continuer / Terminer | Următorul / Continuă / Termină |
| Skip / Finish test | Passer / Arrêter le test | Sari / Încheie testul |
| Leave the test? | Quitter le test ? | Părăsești testul? |
| Your answers won't be saved. | Vos réponses ne seront pas enregistrées. | Răspunsurile tale nu vor fi salvate. |
| Stay / Leave | Rester / Quitter | Rămâi / Ieși |
| %d of 1 line correct | %d ligne correcte sur 1 | %d din 1 rând corect |
| %d of %d lines correct (few / many) | %d lignes correctes sur %d | %d din %d rânduri corecte / %d din %d de rânduri corecte |
| 1 tense checked | 1 temps vérifié | 1 timp verificat |
| %d tenses checked (few / many) | %d temps vérifiés | %d timpuri verificate / %d de timpuri verificate |
| (1 line) | (1 ligne) | (1 rând) |
| (%d lines) (few / many) | (%d lignes) | (%d rânduri) / (%d de rânduri) |
| %s · <tenses checked> <(lines)> | %s · <temps> <(lignes)> | %s · <timpuri> <(rânduri)> |
| Couldn't save your test. | Impossible d'enregistrer votre test. | Testul nu a putut fi salvat. |
| Closes in %d s | Fermeture dans %d s | Se închide în %d s |
| No tense checked | Aucun temps vérifié | Niciun timp verificat |
| Nothing is saved; your last score is unchanged. | Rien n'est enregistré ; votre dernier score reste le même. | Nu se salvează nimic; ultimul scor rămâne același. |
| 1. Don't forget the accents: été, not ete. | N'oubliez pas les accents : été, pas ete. | Nu uita accentele: été, nu ete. |
| 2. Accents are important: a missing accent can change the word. | Les accents comptent : sans eux, le mot peut changer. | Accentele contează: fără ele, cuvântul se poate schimba. |
| 3. Watch the accents: a and à, ou and où are different words. | Attention aux accents : a et à, ou et où sont des mots différents. | Atenție la accente: a și à, ou și où sunt cuvinte diferite. |
| 4. Tip: hold the letter e on your keyboard to type é, è or ê. | Astuce : maintenez la touche e pour écrire é, è ou ê. | Sfat: ține apăsată litera e pentru é, è sau ê. |
| 5. Tip: hold the letter a on your keyboard to type à or â. | Astuce : maintenez la touche a pour écrire à ou â. | Sfat: ține apăsată litera a pentru à sau â. |
| 6. Tip: hold the letter c on your keyboard to type ç. | Astuce : maintenez la touche c pour écrire ç. | Sfat: ține apăsată litera c pentru ç. |

The tip numbers are not shown.

#### Scenario: Romanian
- **WHEN** the app language is Romanian
- **THEN** the test screens show Romanian text and French mood and tense names
