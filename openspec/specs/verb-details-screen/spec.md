# verb-details-screen Specification

## Purpose

Screen 2, verb details: the meaning, synonyms and full conjugation of one verb, read from the local database, on every
supported layout.

## Requirements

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

### Requirement: Header
The header SHALL show the infinitive in its original spelling; under it the short translation; the group, auxiliary,
reflexive and frequency labels (same labels as the list), joined by " · "; the definition; and the synonyms under the
title "Synonyms" (D-1). A missing translation or a missing definition SHALL hide its line, and a verb with no synonyms
SHALL show no synonyms section (D-2). The slug is never shown.

#### Scenario: Full header
- **WHEN** terminer is opened
- **THEN** it shows "terminer", "to end", "1st group · avoir · non-reflexive · common", "to end; to finish; to
  terminate" and its synonym chips

#### Scenario: No synonyms
- **WHEN** falloir, with no synonyms, is opened
- **THEN** neither the "Synonyms" title nor any chip is shown (D-05)

#### Scenario: No translation and no definition
- **WHEN** a verb with neither is opened
- **THEN** both lines are absent, with no empty space for them

### Requirement: Favourite, test button and score
On the infinitive's row, at the end of the screen or pane, SHALL be the favourite star; before it the test button; and
before that the last test score when the verb has one (D-14, D-15). The star behaves as on the list: outlined or filled
in `ending`, labelled "Add to favourites" / "Remove from favourites", and shown at once on every screen. When saving
fails, the star stays as it was and the snackbar "Couldn’t update favourites. Try again." with the alert icon and no
action is shown. The test button is labelled "Start a test" and reports the verb's slug to the test-setup callback.

#### Scenario: Toggle the favourite
- **WHEN** the user taps the outlined star on terminer and goes back
- **THEN** the star was filled and the terminer cell shows a filled star

#### Scenario: Saving the favourite fails
- **WHEN** the user taps the star and the write fails
- **THEN** the star is unchanged and the snackbar is shown

#### Scenario: Tested verb
- **WHEN** terminer's last test score is 80
- **THEN** "80%" is shown before the test button

#### Scenario: Never tested
- **WHEN** falloir was never tested
- **THEN** no score is shown (D-05)

#### Scenario: Test button
- **WHEN** the user taps the test button on terminer
- **THEN** the test-setup callback receives "terminer"

### Requirement: Conjugation sections
Below the header, each mood SHALL be shown with its title and its tenses as cards, moods and tenses in the API order
(Infinitif, Indicatif, Conditionnel, Subjonctif, Impératif, Participe, Gérondif, Constructions verbales), in every
layout. Only moods and tenses the verb has are shown. Titles use the French `name`; codes are never visible (D-3, D-4).
Cards fill rows from start to end, then top to bottom. TL-01 draws Passé composé before Imparfait; the API order wins.

#### Scenario: Impersonal verb
- **WHEN** falloir is opened
- **THEN** there is no Impératif section and the personal forms are "il" forms only (D-05)

#### Scenario: Names, not codes
- **WHEN** the passé composé is shown
- **THEN** its card is titled "Passé composé" and no "PASSE_COMPOSE" text appears

#### Scenario: Order in three columns
- **WHEN** terminer is shown in a three-column details pane
- **THEN** the first Indicatif row is Présent, Imparfait, Passé composé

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

### Requirement: Form text
Each form SHALL be written by joining its non-null parts in the order preposition, conjunction, pronoun,
semi-auxiliary, infinitive preposition, reflexive pronoun, auxiliary, verb word, separated by spaces, with no space
after a part ending in an apostrophe (D-5). Pronouns are always shown; two pronouns are joined with "/" (D-7).
Accents, `œ` and apostrophes keep their original spelling (N-3).

In the Impératif the reflexive pronoun SHALL be attached with a hyphen after the conjugated verb word: after the verb
in the present, and after the auxiliary in the past (D-6).

Alternative spellings (two forms with the same person) SHALL be separate rows in the API order (D-10).

#### Scenario: Elision
- **WHEN** terminer's passé composé, first person singular, is shown
- **THEN** the row reads "j'ai terminé"

#### Scenario: Several parts
- **WHEN** s'appeler's passé récent, first person singular, is shown
- **THEN** the row reads "je viens de m'appeler" (D-03)

#### Scenario: Subjonctif and Gérondif
- **WHEN** forms with a conjunction or a preposition are shown
- **THEN** they read like "que je termine" and "en ayant eu"

#### Scenario: Two pronouns
- **WHEN** terminer's présent, third person singular, is shown
- **THEN** the row reads "il/elle termine"

#### Scenario: Impératif présent
- **WHEN** s'appeler's Impératif présent, second person singular, is shown
- **THEN** the row reads "appelle-toi"

#### Scenario: Impératif passé
- **WHEN** s'appeler's Impératif passé, second person singular, is shown
- **THEN** the row reads "sois-toi appelé / appelée"

#### Scenario: Reflexive Gérondif passé
- **WHEN** s'appeler's Gérondif passé is shown
- **THEN** the row starts "en s'étant appelé"

#### Scenario: Alternative spellings
- **WHEN** payer's présent is shown
- **THEN** "je paye" and then "je paie" are two rows (D-04)

### Requirement: Agreement variants
A form with several spellings SHALL show them on one row (D-9):
- with two pronouns, the whole form written once per pronoun with its spelling, every other part repeated (conjunction,
  reflexive pronoun and auxiliary included), separated by " / ";
- with one pronoun or none, the leading words once and the two spellings separated by " / ";
- with four spellings (Participe passé, and Infinitif passé and Gérondif passé of être verbs), the leading words once
  and the four spellings separated by ", ".

#### Scenario: Two pronouns
- **WHEN** aller's passé composé, third person singular, is shown
- **THEN** the row reads "il est allé / elle est allée"

#### Scenario: Two pronouns with a conjunction
- **WHEN** aller's Subjonctif passé, third person singular, is shown
- **THEN** the row reads "qu'il soit allé / qu'elle soit allée"

#### Scenario: Two pronouns with a reflexive pronoun
- **WHEN** s'appeler's passé composé, third person singular, is shown
- **THEN** the row reads "il s'est appelé / elle s'est appelée"

#### Scenario: One pronoun
- **WHEN** aller's passé composé, first person singular and plural, is shown
- **THEN** the rows read "je suis allé / allée" and "nous sommes allés / allées" (D-02)

#### Scenario: Participe passé
- **WHEN** aller's Participe passé is shown
- **THEN** the row reads "allé, allée, allés, allées"

#### Scenario: Four spellings with leading words
- **WHEN** aller's Infinitif passé and Gérondif passé are shown
- **THEN** the rows read "être allé, allée, allés, allées" and "en étant allé, allée, allés, allées"

### Requirement: Highlighting and reading a form
When a form has a root and endings, each ending SHALL be bold in the `ending` colour; the verb stem is in
`on-surface` and every other word, with "/", "," and the hyphenated pronoun's hyphen, in `on-surface-variant`, as the
Figma frames show. A form with no root has no highlight (D-8). A screen reader SHALL read each row as one text, without
splitting it at the highlight, and text SHALL follow the system font size (N-4).

#### Scenario: Regular form
- **WHEN** "je termine" is shown
- **THEN** only the final "e" is highlighted

#### Scenario: Irregular form
- **WHEN** "je vais" is shown
- **THEN** nothing is highlighted

#### Scenario: Screen reader
- **WHEN** a screen reader focuses the "je termine" row
- **THEN** it reads "je termine" as one item

#### Scenario: Large text
- **WHEN** the system font size is at its largest
- **THEN** rows and header lines wrap instead of being cut, and every part of the screen can be reached

### Requirement: English fallback tag
When the app language is Romanian and the translation or definition shown is not Romanian, an "EN" tag, labelled "in
English" for screen readers, SHALL follow that line; translation and definition are tagged separately (D-16). In any
other app language there is no tag. Changing the app language updates an open screen.

#### Scenario: Romanian app
- **WHEN** the app is in Romanian and terminer has English text only
- **THEN** the translation and the definition each have an "EN" tag (D-07)

#### Scenario: French app
- **WHEN** the app is in French
- **THEN** the English text is shown with no tag

#### Scenario: Missing line
- **WHEN** the app is in Romanian and a verb has no definition
- **THEN** no definition line and no tag for it are shown

### Requirement: Unavailable verb
When the verb is not in the local database, whether on opening or because it is deleted while open, or when reading it
fails, the screen SHALL show the error empty state "This verb is no longer available", the body "It was removed in the
latest verb data update." and the button "Back to the list" (D-11, D-06). On a phone the button returns to the list and
the app bar's back goes to the previous screen. In the tablet pane the button clears the selection.

#### Scenario: Deleted while open
- **WHEN** the open verb is deleted from the local database
- **THEN** the unavailable state replaces the details and the app does not crash

#### Scenario: Read failure
- **WHEN** reading the verb fails
- **THEN** the unavailable state is shown

#### Scenario: Back to the list
- **WHEN** the user opened a synonym that is unavailable and taps "Back to the list"
- **THEN** the list is shown

### Requirement: Offline, live and quick
The screen SHALL read only from the local database (D-12), SHALL update without being reopened when the verb's data,
favourite or score changes (SY-11), and SHALL open in under 300 ms (N-2). While the data is loading it shows the
background, and the app bar on a phone, and nothing else.

#### Scenario: No network
- **WHEN** the device is in flight mode
- **THEN** every verb's details open

#### Scenario: Data changes while open
- **WHEN** the open verb's data changes
- **THEN** the screen shows the new data

### Requirement: Phone portrait layout
Below 600 dp wide, the screen SHALL show the app bar with back, then the header and conjugation in one scrolling area,
above the bottom bar (NV-3). Once the header's infinitive has scrolled away, the app bar shows the infinitive as its
title, with no star or test button (D-02).

Cards with several rows are full width. Two neighbouring cards of one mood that have one row each SHALL share a line
only when both rows fit without wrapping; otherwise each is full width. A card with no such neighbour is full width.

#### Scenario: Scrolled
- **WHEN** the user scrolls aller past the header
- **THEN** the app bar shows "aller" (D-02)

#### Scenario: Short one-row tenses
- **WHEN** falloir is shown at 393 dp wide
- **THEN** its one-row tenses are two per line (D-05)

#### Scenario: Long one-row tense
- **WHEN** aller's Participe passé is shown at 393 dp wide
- **THEN** its card is full width (D-02)

#### Scenario: Large text
- **WHEN** a larger font makes a paired row wrap
- **THEN** both cards become full width

### Requirement: Phone landscape layout
At 600 dp wide or more and under 480 dp high, the screen SHALL show, next to the rail, a fixed 300 dp column with the
app bar and header, a divider, and the conjugation scrolling on the right with cards in 2 columns (N-15, PL-02). The
header column SHALL scroll on its own when it does not fit.

#### Scenario: Landscape
- **WHEN** terminer is shown at 852 × 393 dp
- **THEN** it matches PL-02

#### Scenario: Header taller than the window
- **WHEN** the header does not fit the window's height
- **THEN** all of it can be reached by scrolling the left column

### Requirement: Tablet details pane
In the list–detail layout the details SHALL be shown in the right pane, with no app bar and no back arrow, header and
conjugation scrolling together. Cards with several rows flow in 1, 2 or 3 columns according to the pane width, each at
least about 220 dp wide (N-15), with the column counts of TP-01 (1) and TL-01 (3). One-row cards of a mood share a line
two at a time when both fit.

#### Scenario: Tablet portrait
- **WHEN** terminer is selected at 834 × 1194 dp
- **THEN** the pane has one column and matches TP-01

#### Scenario: Tablet landscape
- **WHEN** terminer is selected at 1194 × 834 dp
- **THEN** the pane has three columns and matches TL-01, apart from the API tense order

#### Scenario: Impersonal verb on a tablet
- **WHEN** falloir is selected on a tablet
- **THEN** the pane matches TP-05 or TL-05

### Requirement: Synonyms and navigation
Tapping a synonym chip SHALL open that verb's details (D-2). On a phone, back returns to the previous verb and then to
the list. In the tablet pane the synonym replaces the pane and becomes the selection, with no history (N-15); on Medium
width, back clears the selection.

#### Scenario: Synonym and back on a phone
- **WHEN** the user taps "finir" on terminer and then goes back
- **THEN** finir's details are shown, then terminer's

#### Scenario: Synonym on a tablet
- **WHEN** the user taps "finir" in terminer's pane
- **THEN** the pane shows finir, and the finir cell is selected when it is in the list

### Requirement: Layout changes keep the verb
When rotating or resizing changes the layout, the open verb and its scroll position SHALL be kept (N-15): open details
become the list's selection in list–detail, and a selection becomes open details, with back to the list, on narrower
layouts.

#### Scenario: Phone details to list–detail
- **WHEN** details of terminer are open and the window becomes list–detail
- **THEN** the list is shown with terminer selected in the pane

#### Scenario: Selection to a narrow window
- **WHEN** terminer is selected and the window becomes narrower than 600 dp
- **THEN** terminer's details are shown, and back shows the list

#### Scenario: Rotate a phone
- **WHEN** scrolled details are rotated between portrait and landscape
- **THEN** the same verb is shown at the same place in its conjugation

### Requirement: Languages
The screen's own text SHALL be in English, French and Romanian (N-6). Verb data stays French; translations and
definitions follow the English fallback rule. The new strings are:

| English | French | Romanian |
|---|---|---|
| Synonyms | Synonymes | Sinonime |
| This verb is no longer available | Ce verbe n’est plus disponible | Acest verb nu mai este disponibil |
| It was removed in the latest verb data update. | Il a été supprimé lors de la dernière mise à jour des verbes. | A fost eliminat la ultima actualizare a verbelor. |
| Back to the list | Retour à la liste | Înapoi la listă |
| Back | Retour | Înapoi |
| in English | en anglais | în engleză |

#### Scenario: French
- **WHEN** the app is in French
- **THEN** the screen's text is French and the moods, tenses and forms are unchanged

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
