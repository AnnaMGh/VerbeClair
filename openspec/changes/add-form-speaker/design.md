## Context

Verb details already carries what speech needs: `VerbForm.spokenText` reaches the domain, `formText(form, mood)` builds the
displayed parts, `VerbeClairIcons.Volume` exists, and `ConjugationRow` is one text with no button (its KDoc says the
speaker "comes with listening to forms"). `:core:data` already splits platform code with `commonMain` plus
`androidMain`/`iosMain` and a platform Koin module (`PlatformModule`). The snackbar has no action yet. See proposal.md
for why and for the slices.

## Goals / Non-Goals

**Goals:**
- One speech port the ViewModel can fake in unit tests, with Android and iOS implementations behind it.
- The speakable-text rule is pure domain code, tested over the whole pinned dataset like the form text builder.
- Android first, without making the iOS slice a rewrite.

**Non-Goals:**
- Streaming audio, caching audio, or a voice or speed picker.
- Speech anywhere but the form rows.

## Decisions

**D1. Platform speech APIs, no library (rule R16).** Notion D-13 names Android `TextToSpeech` and iOS
`AVSpeechSynthesizer`. No speech library is in `gradle/libs.versions.toml`, and neither Compose Multiplatform nor AndroidX
has a speech API. Checked on 2026-12-10 (web search of the official docs and Kotlin Multiplatform libraries):
[TextToSpeechKt](https://github.com/Marc-JB/TextToSpeechKt) 2.5.0 is stable for Android and browser only, with iOS in
alpha builds; [CopiloTTS](https://klibs.io/project/sigmadeltasoftware/CopiloTTS) needs a Swift bridge for iOS and adds
queuing and model support this change has no use for. Neither documents the Android voice-data install that slice 4
needs. Decision: call the platform APIs directly.

**D2. Port in `:core:domain`, implementations in `:core:data` platform source sets.**
`FormSpeaker` has `speak(text)`, `stop()` and `availability: StateFlow<SpeechAvailability>` (`Available`,
`NoFrenchVoice`, `Unavailable`). Implementations live in `core/data/src/androidMain` and `iosMain`, are provided by the
platform Koin module, and the ViewModel only sees the interface. Alternative: a separate `:core:speech` module. Rejected:
the module rules (R2) put platform data sources in `:core:data`, and one small class per platform does not justify a
module. Per R5 the port exposes no `Flow<Result>`; a failing engine becomes `Unavailable`.

**D3. The speakable text is a domain function**, `speakableText(form, mood): String`: `spokenText` if not blank, else the
first pronoun plus the form text with spelling index 0, reusing `formText` so elision and the Impératif order stay
identical to the screen. A JVM test runs it over the whole pinned dataset and checks no result is blank and no result has
a double space.

**D4. State and actions.** `VerbDetailsAction.OnListen(form)` calls `speak`. The state holds `speechAvailable`
(collected from the port). `VerbDetailsEvent.NoFrenchVoice` shows the snackbar and `OnInstallVoice` asks the platform to
open the voice installation (an event, because opening a screen is a one-shot effect, rule R3). The ViewModel calls `stop()` in
`onCleared`, when a different verb is opened, and on `OnStop`. The Root sends `OnStop` when it stops or leaves the
composition (`LifecycleStartEffect`): the app goes to the background, or the user leaves the screen, which does not
clear the ViewModel. A rotation stops speech too. One `speak` call per
tap: the port's `speak` stops what is playing first, which gives "another icon stops the current one" and "same icon
restarts" with one rule and no "playing" state.

**D5. Row API.** `ConjugationRow(parts, onListen: (() -> Unit)? = null, listenEnabled = true)`. With no
`onListen` the row is unchanged (so existing previews and callers keep working). The icon is an `IconButton`-style 48 dp
target around the 18 dp `Volume` glyph, `Role.Button`, content description from a design-system string resource filled with the row's own text (as the app bar owns "Back"). The row
text stays one text, so TalkBack still reads "je termine" whole. The disabled look uses a theme token; no hard-coded alpha
(proposal open question).

**D6. Snackbar action.** `VerbeClairSnackbar` gains an optional `action` (label + callback) as Figma 7:144 draws it.
Material 3 `SnackbarHost` already supports `actionLabel`; the design-system snackbar passes it through.

**D7. Android.** `TextToSpeech` created lazily and kept for the process; language `Locale.FRANCE`. Availability comes
from `isLanguageAvailable`; a missing voice maps to `NoFrenchVoice`. Install opens `TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA`
and falls back to the system TTS settings if no activity handles it. Android 11+ needs a `<queries>` entry for the TTS
service in the app manifest. Google's default `fr-FR` voice is synthesized on its server while online, so every request carries the
(deprecated) embedded-synthesis flags: the default voice stays and nothing goes to the network (D-13; checked in the
engine's log). Re-check availability on `ON_RESUME`, so a voice installed meanwhile enables the icons.

**D8. iOS (slice 3).** `AVSpeechSynthesizer` with `AVSpeechSynthesisVoice(language = "fr-FR")`; no voice →
`NoFrenchVoice`. The audio session category is `playback` with `duckOthers`, so speech is heard with the silent switch
on and music is lowered rather than stopped; deactivate it when speech ends. Until slice 3, the iOS port says
nothing (`SilentFormSpeaker`) and the icons look enabled; the disabled state comes in slice 4.

## Risks / Trade-offs

- [Voice quality differs between devices] → forms the voice misreads are covered by `spokenText` (A-8), which was
  listening-tested on both platforms.
- [`TextToSpeech` initialises asynchronously, so an early tap could be lost] → the port keeps the latest request in a
  conflated channel until `onInit` reports success, and a test covers it with a fake engine.
- [The icon makes one-row cards less likely to pair] → the layout already measures the row; the spec says the icon
  counts. Check D-05 and TL-05 frames at 393 dp.
- [Disabled look unspecified in Figma] → proposal open question; the token is one line to change.
- [Speech cannot be unit-tested end to end] → the port is faked everywhere; one manual listening check per platform goes
  in the PR description (rule R17).

## Open Questions

- The disabled-icon token and the iOS "no voice" tap (proposal). Neither changes the architecture.
