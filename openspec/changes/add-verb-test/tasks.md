One section is one PR slice: a working feature with UI, domain, data, tests and layouts. Every component and screen has
a `@Preview` per state, each with its `// Figma:` URL (frames in proposal.md), covering phone portrait, phone
landscape, tablet, light and dark. A section is done when its tests pass, `./gradlew build` passes and its screens were
compared with Figma. PR descriptions carry the R11 stop line.

## 1. Choose tenses

How to try it: tap the test button on the list or details, change moods and tenses, go back.

- [x] 1.1 Create `:feature:verbtest` (Koin, coverage floor); verify `./gradlew build`
- [x] 1.2 Domain: offered moods and tenses, default selection, mood/tense toggling; unit tests
- [x] 1.3 Checkbox and mood row components with previews and UI tests
- [x] 1.4 Setup screen: title, last score, mood rows, centred column on wide windows; ViewModel and UI tests; previews
      TS-01, TS-02
- [x] 1.5 Open it from the list, details and "Test être"; test that back keeps the list position and bar or rail return

## 2. Answer and check

How to try it: tap OK, type, Next, Continue, Skip, Finish test; try Back. Every mood gives the right lines.

- [ ] 2.1 Domain: lines for every mood (fixed text, one line per person, reflexive, Impératif, Participe, Gérondif,
      Constructions verbales) and exact checking (case, spaces); unit tests on terminer, payer, s'appeler, aller
- [ ] 2.2 Answer row, dialog and determinate progress components with previews and UI tests
- [ ] 2.3 OK (disabled with nothing selected, TS-03), test screen, Next, Continue, Finish; ViewModel and UI tests;
      previews TE-01, TE-02
- [ ] 2.4 Skip and Finish test (Finish and Finish test return to the start screen); tests
- [ ] 2.5 Leave dialog; answers survive rotation; tests; preview TE-03
- [ ] 2.6 Phone landscape and tablet layouts; previews PL-03, TP-03, TL-03; check the keyboard on a device

## 3. Forgiving checking

How to try it: miss accents, type spaces for hyphens, use feminine forms.

- [ ] 3.1 Accent-only, œ/ç, apostrophe and hyphen rules with the accent-only row state; unit and UI tests
- [ ] 3.2 Agreement variants accepted; a wrong answer shows the first spelling; unit tests

## 4. Score

How to try it: finish a test, watch the score close, see it on the list and details; finish one with nothing checked.

- [ ] 4.1 Save the attempt and lines with a typed result, none when nothing was checked; repository integration tests
- [ ] 4.2 Score screen with ring, countdown, X and back; no auto-close or countdown with a screen reader; skipped and
      left tenses don't count; tests; previews TE-04, TE-05
- [ ] 4.3 Snackbar when saving fails; ViewModel and UI tests
- [ ] 4.4 Test the flow end to end: the list and details show the new score, and setup shows "Last score"

## 5. Remember my tenses

How to try it: finish a test with a changed selection and open setup again.

- [ ] 5.1 User database version 2 with `test_selections` and auto-migration; migration test keeps favourites and attempts
- [ ] 5.2 Save the selection with the attempt, also with nothing checked; setup starts from it, dropping missing tenses;
      unit and integration tests

## 6. Accent tip

How to try it: start two tests and compare the tips; close one.

- [ ] 6.1 Tip choice (random, not the previous one) stored in settings; unit and integration tests
- [ ] 6.2 Accent tip component and banner, gone after close, Next or Skip; UI tests; previews TE-01 with tip
- [ ] 6.3 Done gate: all tests pass (including `connectedAndroidDeviceTest` on `emulator-5574`) and `./gradlew build`
      passes from the root
