## Context

The user database already has `test_attempts` and `attempt_lines` with `AttemptDao.insert`, and the list and details
observe scores. Nothing writes. `AppShell` draws the bar or rail around the Verbs stack; there is no screen outside it.
See proposal.md for scope.

## Goals / Non-Goals

**Goals:** the whole test flow in one new feature module, with checking rules as pure, unit-tested code that Review can
reuse. **Non-Goals:** FSRS columns, voice, a general app navigation graph.

## Decisions

**1. `:feature:verbtest`, one flow.** (Not `test`: path segments named `test` are read as test sources.) Setup, test and score are steps of one ViewModel (MVI), not three destinations: they
share the selection and the answers. Alternative: separate destinations with a shared repository for state — more code
for nothing.

**2. Shown over the shell from `:shared`.** `:shared` keeps the tested slug in saveable state; while set, the test flow
replaces `AppShell` (NV-3). The shell's state is held in a `SaveableStateHolder` and the Verbs navigator is hoisted
above the switch, so back returns to the same place. Considered the existing adaptive list–detail navigator (it can't
cover the rail) and adding a navigation library (not in the catalog; not worth it for one full-screen flow, R16).

**3. Process death.** Answers and the running step live in the ViewModel only: they survive rotation and are gone after
process death, as T-7 wants. Only the slug is saveable, so a restored app may show setup again. The ViewModel is reset
when the flow closes.

**4. Domain.** In `core/domain/verbtest`: building lines from `VerbDetails` (fixed text and accepted spellings, grouped by
person) and checking an answer. The join rules come from `verb/FormText.kt`, extracted so both use one implementation.
Accent folding reuses `normalizeKey`; hyphen-as-space is added in the checker, not there (search keys must not change).
The score is `lastTestScore`.

**5. Writing.** A repository in `core/data` next to `RoomTestScoreRepository` maps to the existing entities and returns
a typed result (`android-error-handling`). The attempt and the selection are written in one transaction.

**6. User database version 2.** New table `test_selections(slug PK, selected_tenses)`, reusing the tenses converter,
with a Room auto-migration and a migration test against the exported `1.json`.

**7. Last tip** is an app setting in DataStore beside the first steps flag (not user data, not exported). Random source
injected for tests.

**8. Screen reader** state is a platform value (Android `AccessibilityManager`, iOS `UIAccessibility`) injected into the
feature, so the auto-close is testable.

**9. Design system.** New components (none exist in code; all are in Figma Components): those in the spec delta. The
ring is drawn with Material 3 `CircularProgressIndicator` (determinate). Reused: app bar, filter chip, buttons, flag
background, icons (add any missing one from Figma 23:2). The existing linear progress is indeterminate only, so it gets
a determinate variant. Colours, type, spacing and shapes are theme tokens (`success`, `error`, `primary`,
`surface-container-highest`); a missing token is added from Foundation 3:63. Each slice reads its frames with
`get_design_context` and `get_variable_defs` before coding.

**10. Layouts.** `WindowLayout` decides: `Compact` full width; `PhoneLandscape` two panes for the test (PL-03);
otherwise a centred column of at most 600 dp with a full-width bottom bar. Setup and score have only phone frames, so
they follow N-15's centred column.

## Risks / Trade-offs

- [Slices 1 and 2 carry new components and may pass 500 lines] → split by behaviour before the PR.
- [Extracting the join rules touches verb details] → its existing `formText` tests must pass unchanged.
- [Keyboard hides lines] → scrolling lines with IME insets; checked on device in slice 2.
- [Real data has form shapes not in the examples] → line building is tested on the bundled verbs named in the spec
  (terminer, payer, s'appeler, aller).
