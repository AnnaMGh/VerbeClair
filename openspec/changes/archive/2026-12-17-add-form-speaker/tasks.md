Rules for every UI task: read the frame with `get_design_context` / `get_variable_defs` first (stop if Figma MCP
fails); one `@Preview` per state, light and dark, each preceded by `// Figma: <url of that state>` (URLs in proposal.md).

## 1. Slice 1 — Hear a form (Android)

- [x] 1.1 Record the R16 library check in design.md D1 (official docs and Kotlin Multiplatform text-to-speech
      libraries: which, why not); verify design.md names the library considered
- [x] 1.2 Add `speakableText` (D3) and the `FormSpeaker` port in `:core:domain`; verify unit tests for the first
      pronoun, the first spelling, elision, Impératif, and a JVM test over the pinned dataset (no blank, no double space)
- [x] 1.3 Add the Android `TextToSpeech` implementation, its Koin wiring in `:core:data` (D2, D7), a silent iOS
      speaker until slice 3 and the `<queries>` entry (without it Android 11+ finds no engine); verify a unit
      test with a fake engine for speak, stop, speak-again and a tap before `onInit`
- [x] 1.4 Add the listen button to `ConjugationRow` (D5) with previews with the icon, light and dark (Figma 7:63);
      verify UI tests for one call per tap, the 48 dp area, "Listen: je termine" and one-text reading of the row
- [x] 1.5 Add `OnListen`, the Root wiring, the strings in en/fr/ro and the spec delta; verify ViewModel tests with a
      fake speaker and Konsist passes
- [x] 1.6 Add previews of the screen with icons (D-01 light and dark, PL-02, TP-01, TL-01) and check the paired cards
      (D-05, TL-05); verify a UI test that a one-row card whose icon does not fit goes full width
- [x] 1.7 Slice done gate: all tests pass and `./gradlew build` passes for every affected module; device tests on
      `emulator-5574`; the Android listening check is in the PR description

## 2. Slice 2 — Pronunciation hints and one at a time

- [x] 2.1 Make `spokenText` win in `speakableText`; verify tests for a hinted form and for a blank hint
- [x] 2.2 Stop on another icon, on leaving the screen, on opening another verb and on the app going to the background
      (D4); verify ViewModel tests for each and a Root test for the lifecycle; the first form stopping when
      another starts (`QUEUE_FLUSH` in `AndroidSpeechEngine`) is checked by hand on a Galaxy Note 20, no automated test
- [x] 2.3 Slice done gate: tests, `./gradlew build`, device tests

## 3. Slice 3 — Hear a form (iOS)

- [x] 3.1 Add the `AVSpeechSynthesizer` implementation, the audio session and its Koin wiring (D8); verify iOS
      simulator tests with a fake synthesizer for speak, stop and no voice
- [x] 3.2 Verify on a device: silent switch on, music playing, flight mode; result in the PR description
- [x] 3.3 Slice done gate: tests with `DEVELOPER_DIR`, `./gradlew build`, device tests

## 4. Slice 4 — No French voice

- [x] 4.1 Add `availability` to the port and the state (D2, D4), re-checked on resume; verify tests for each
      availability value and for a voice installed meanwhile
- [x] 4.2 Add the disabled icon state in the row and the snackbar action (D5, D6) with previews for X-08 light and dark
      (nodes 62:8078, 62:8250, snackbar 62:8239); verify UI tests for disabled
      (`theListenIconIsDimmedOnlyWhenListeningIsDisabled`, `theSpeakerIconsFollowTheSpeechAvailabilityIn` portrait,
      phone landscape and tablet pane), the action callback and the strings
- [x] 4.3a Add `NoFrenchVoice` and `OnInstallVoice`, the Android install intent with its fallback; verify ViewModel and
      Root tests and a device test that the intent is sent
- [x] 4.3b Show one message at a time; verify `severalTapsWithoutAFrenchVoiceSendOneMessage`,
      `onceTheMessageIsGoneTheNextTapSendsItAgain`, `theNoVoiceSnackbarGoesAwayOnceAVoiceIsAvailable`,
      `tapsMadeBeforeLeavingLeaveNoSnackbarsBehindOnceAVoiceIsInstalled`, `aSnackbarCutShortByLeavingIsShownAgainOnTheNextTap`
- [x] 4.3c A tap made while the engine starts shows the same message (`speak(text, onNoFrenchVoice)` in the port);
      verify `aTapMadeWhileTheEngineStartsReportsThatThereIsNoFrenchVoice`,
      `aTapThatTurnsOutToHaveNoFrenchVoiceSendsTheMessage`, `aTapThatTurnsOutToHaveNoFrenchVoiceShowsTheSnackbar`
- [x] 4.4 Confirm the two open questions in the proposal (disabled token, iOS tap) and update the specs if the answer differs
- [x] 4.5 Slice done gate: tests, `./gradlew build`, device tests

## 4b. Slice 4b — Restart when speech does not work

- [x] 4b.1 Add the `SpeechUnavailable` event and the snackbar "Speech isn’t working. Restart the app and try again." (en, fr, ro)
      with a **Restart** action on Android and none on iOS; verify ViewModel and Root tests
- [x] 4b.2 Restart the app on the same verb (D9): `MainActivity`, `App(startVerbSlug)`, `VerbsPanes`; verify a navigation test
      that the verb opens once, and restore the form-speech and verb-details-screen spec text for it
- [x] 4b.3 Slice done gate: tests, `./gradlew build`, device tests

## 5. Slice 5 — Smooth scrolling in Verb details

- [x] 5.1 Measure the scroll delay on a non-debuggable build (Galaxy Note 20 Ultra 5G, Android 13), with and without
      the listen buttons (`dev`); the cause is the listen buttons' extra composition work, small in release
- [x] 5.2 Decision: no code change. Release frames are on time (97% or more); the listen buttons add 5–10 ms to the
      slowest 1% of frames; the lag seen earlier was the debug build. Timings go in the PR description
- [x] 5.3 Slice done gate: no code changed in this slice, so the gate of 4b.3 stands

## 6. Slice 6 — Docs

- [x] 6.1 Compare every changed screen with its Figma frame (phone portrait, landscape, tablet, light and dark) and put
      the result in the PR description
- [x] 6.2 Done gate: all tests pass and `./gradlew build` passes for every affected module (or the whole project from
      the root); then sync the specs and archive (before `/finalize`)
