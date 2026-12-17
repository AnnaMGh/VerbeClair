## Why

Verb details shows every conjugated form but cannot say it. Learners need to hear how a form sounds, and the
requirement and the Figma frames already include it: Notion D-13 gives every form row a speaker icon that speaks the form
in French. The verb details change left the icons out on purpose, because speech needs native code on both platforms and
listening checks on real devices. The dataset that carries the pronunciation hints (`spokenText`, A-8) is now pinned
(v5), so this is the next change.

Requirements: [Notion](https://app.notion.com/p/VerbeClair-requirements-3f1d02620bc1804180a7f241233fdacb) D-13 (listen
to a form), A-8 (pronunciation hints), N-4 (accessible label). The speech needs no API call.

## What Changes

- Every form row on Verb details gets a speaker icon on its right, in every mood and tense. Tapping it speaks the form
  in French with the device's built-in voice, offline.
- The spoken text is the form's `spokenText` when present, otherwise the displayed form with only the first pronoun and
  the default spelling (index 0). The screen text never changes.
- One form at a time: tapping another icon, or leaving the screen, stops the current one. Tapping the icon that is
  already playing starts that form again.
- No French voice on the device: the icons are disabled (dimmed, 30% as in Figma) and a tap shows a snackbar: on Android
  "No French voice installed" with an **Install** action that opens the system voice-data install (Figma X-08); on iOS
  "No French voice is installed on this device" without an action.
- A speech engine that cannot start: the icons are dimmed and a tap shows "Speech isn’t working. Restart the app and
  try again." with a **Restart** action on Android, which restarts the app and reopens the same verb.
- The icon has the accessible label "Listen: \<form>", an 18 dp glyph and a 48 dp touch area. New strings in en, fr and ro.
- Delivered on Android first. Until the iOS slice ships, the iOS app
  shows the icons enabled and says nothing; the disabled state comes with the "No French voice" slice.
- Removes the "speaker icons excepted" exception from the *Built from the design system and Figma* requirement.

Not in this change:
- Any speech other than forms (headwords, synonyms, test cards).
- Voice input (T-3) and its unavailable state (X-07).
- Choosing a voice or a speed. The voice is the device's `fr-FR` default.

## Capabilities

### New Capabilities
- `form-speech`: what is spoken for a form, one form at a time, stopping, and the "no French voice" state.

### Modified Capabilities
- `verb-details-screen`: the speaker icon on every form row, its states and label, and the end of the "speaker icons
  excepted" exception.
- `design-system-components`: the conjugation row gains a listen button (Figma 7:63, instance 52:283), and the snackbar gains its action (Figma 7:144).

## Impact

- `:core:domain`: speakable-text rule, `FormSpeaker` port (speak, stop, availability).
- `:core:data`: Android `TextToSpeech` and iOS `AVSpeechSynthesizer` implementations in platform source sets, Koin wiring.
- `:core:designsystem`: `ConjugationRow` listen button, disabled state, previews. The `Volume` icon already exists.
- `:feature:verbdetails`: `OnListen` action, availability state, install snackbar event, strings.
- `:androidApp`: `<queries>` entry for the TTS service (Android 11+). iOS: audio session set-up.
- No schema change, no API change, no new dependency (the platform APIs are used directly, see design).

## Open questions (for the developer)

- **Disabled look.** Answered: the Listen instance in X-08 is `on-surface-variant` at 30% opacity; used as drawn.
- **iOS with no French voice.** Answered by the developer: the icon is disabled and a tap shows the snackbar "No French
  voice is installed on this device" without an action (copy written for this change, not in Figma).
- **Speech engine that cannot start.** Answered by the developer: dimmed icons and a snackbar telling the user to restart
  the app, with a Restart action that reopens the same verb (copy written for this change, not in Figma).
- **Tapping the playing icon.** Notion is silent. Decided with the developer: it starts that form again (no "playing"
  state and no toggle).

- **Scrolling target.** Answered: Notion N-2 sets no scroll target. Slice 5 measured the release build and made no
  code change, because the frames are on time (the listen buttons add 5–10 ms to the slowest 1% only).

## Figma

Preview comments use these URLs. Frame ids are in file `1TyF6efL7m5d6DSTktnnLy`; each URL is
`https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=<id>`.

| Frame | Light | Dark |
|---|---|---|
| D-01 terminer, speaker on every form | [12-486](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486) | [13-1092](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092) |
| X-08 no French voice (disabled icons, Install snackbar) | [62-8078](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=62-8078) | [62-8250](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=62-8250) |
| PL-02 phone landscape | [87-9815](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=87-9815) | [90-12124](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12124) |
| TP-01 tablet portrait | [88-744](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=88-744) | [90-12250](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12250) |
| TL-01 tablet landscape | [89-1153](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=89-1153) | [90-12336](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12336) |

Figma components: Conjugation row [7-63](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63)
with its Listen instance 52:283 (18×18), Snackbar [7-144](https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-144).

## PR slices (about 500 changed lines each, every slice touches presentation, domain, data and tests)

1. **Hear a form (Android).** Speakable-text rule, `FormSpeaker` port, Android `TextToSpeech`, `OnListen`, the listen
   button on the row, label, strings, previews, spec delta.
2. **Pronunciation hints and one at a time.** `spokenText` wins; another icon, leaving the screen or the app going to the
   background stops the current form; tapping the playing icon restarts it.
3. **Hear a form (iOS).** `AVSpeechSynthesizer`, audio session and silent-switch behaviour, tests.
4. **No French voice.** Availability in the port, disabled icons, Android Install snackbar, previews for X-08.
5. **Smooth scrolling.** Scrolling Verb details lagged on a Galaxy Note 20 Ultra 5G (Android 13): measured on a
   release build; no code change (the lag was the debug build, plus a small cost of the listen buttons).
6. **Docs.** Sync the specs and archive (before `/finalize`, per AGENTS.md item 9).

Each slice gets one `/verify` round, with the stop line of rule R11 for which findings to fix.
