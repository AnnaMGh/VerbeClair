Rules for every UI task: read the frame with `get_design_context` / `get_variable_defs` first (stop if Figma MCP
fails); one `@Preview` per state, light and dark, each preceded by `// Figma: <url of that state>` (URLs in proposal.md).

## 1. Domain and data

- [x] 1.1 Add the form text builder (design D1); verify with unit tests for every example in the *Form text*,
      *Agreement variants* and *Highlighting* requirements, including elision and Impératif passé
- [x] 1.2 Run the builder over the whole pinned dataset in a JVM test; verify no row is blank, has a double space or a
      space after an apostrophe
- [x] 1.3 Add the verb details model and the observed read (D2); verify tests for each *Verb details* scenario in the
      verb-data delta, and that Konsist passes

## 2. Design system

- [x] 2.1 Add the app bar (7:56) with previews with and without a title; verify with a UI test
- [x] 2.2 Add the mood header (7:60) with previews; verify a UI test finds it as a heading
- [x] 2.3 Add the conjugation row (7:63) and tense card (7:72) with previews (with and without ending, one and six
      rows, wrapping); verify UI tests for one-text semantics
- [x] 2.4 Add the synonym chip (5:100) and language fallback tag (152:15346) with previews and en/fr/ro strings;
      verify UI tests for click, 48 dp target and "in English"
- [x] 2.5 Compare the tokens used (D9) with `get_variable_defs`; verify theme tests pass for anything added

## 3. Shared labels

- [x] 3.1 Move the labels and strings in D10 to `:core:presentation`; verify `:feature:verblist` and
      `:core:presentation` tests pass

## 4. Verb details feature

- [x] 4.1 Create `:feature:verbdetails` (Gradle conventions, resources, Koin module, JaCoCo floor of 80 %, measured from the device tests, include in
      settings and `appModules`); verify the module builds and the Koin graph test passes
- [x] 4.2 Add State, Action, Event and ViewModel (D3, D11); verify unit tests for loading, content, unavailable,
      deletion while open, read failure, favourite success and failure, score and test button
- [x] 4.3 Add the header with previews for D-01, D-05 (no synonyms, no score), no definition and D-07; verify UI tests
      for hidden lines and the fallback tag in ro, fr and en
- [x] 4.4 Add the conjugation list with card flow and the pair `Layout` (D7). Write the pairing UI tests first: both
      cards fit (side by side, equal widths), one is too long (stacked, full width), a card with no neighbour (full
      width), and a large font that breaks a pair. Verify those, plus column counts at 393, 471 and 753 dp and API order
- [x] 4.5 Add the phone portrait screen with previews D-01…D-07 light and dark, the collapsed title and the loading
      state; verify UI tests for the title on scroll and the D-06 button
- [x] 4.6 Add the phone landscape layout with previews for PL-02 light and dark; verify a UI test that a tall header
      scrolls
- [x] 4.7 Add the tablet pane layout with previews for TP-01, TL-01, TP-05 and TL-05 light and dark; verify no app
      bar or back arrow
- [x] 4.8 Add the Root with the failure snackbar and en/fr/ro strings; verify a Root test over a real in-memory
      catalogue

## 5. Navigation and wiring

- [x] 5.1 Add navigation-compose to the version catalog and the NavHost in `:shared` (D4); verify list → details →
      synonym → back, back to the list's saved state, "Back to the list" and re-tapping Verbs
- [x] 5.2 Add the right pane slot to `:feature:verblist` (D5); verify tests for selection, synonym in pane,
      unavailable button clearing the selection, empty state, top 10 panel and Medium-width back
- [x] 5.3 Move the open verb across layout changes and keep scroll per slug (D6); verify the move with UI tests that set
      the window size, in both directions into and out of list–detail, checking the same verb is shown once and one
      back from details reaches the list. Verify separately, with a device rotation test on `emulator-5574` (which
      never enters list–detail), that the verb and scroll position survive recreation

## 6. Verification

- [x] 6.1 Add previews at font scale 2 and in fr and ro; verify nothing is cut
- [x] 6.2 Run on `emulator-5574` and the tablet emulator in light and dark; open terminer, aller, s'appeler, payer and
      falloir in portrait, landscape and tablet and compare with Figma (speaker icons excepted); record the results
      (checked by the developer on both emulators: phone and tablet match Figma, no differences found)
- [x] 6.3 Check with TalkBack that a row is read as one text, and open details in under 300 ms on the emulator
      (emulator-5574, TalkBack on: each conjugation row is one text node, read from the accessibility tree. Opening
      terminer took 316 ms cold, then 201, 200, 217 and 182 ms; the cold open is over the budget and was accepted)
- [x] 6.4 Done gate: `DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer ./gradlew build` from the root and
      `ANDROID_SERIAL=emulator-5574 ./gradlew connectedAndroidDeviceTest` both pass
