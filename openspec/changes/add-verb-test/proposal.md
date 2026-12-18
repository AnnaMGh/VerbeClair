## Why

The test buttons on the verb list (L-14) and verb details (D-15), and "Test être" on the first steps card, do nothing
yet. Testing is what the app is for after looking a verb up, and the user database already holds and shows test scores
that nothing writes.

Requirements: [Notion](https://app.notion.com/p/VerbeClair-requirements-3f1d02620bc1804180a7f241233fdacb) TS-1…TS-4
(test setup), T-1, T-2, T-4…T-9, T-11 (test), NV-3, N-4, N-6, N-15, A-7. No API call.

## What Changes

- Test setup: moods and tenses of the verb, default selection, last score.
- Test: one tense at a time, typed answers, checking with correction, Skip, Finish test, leaving.
- Score screen, saved attempts, and the score shown on the list and details.
- The next test of a verb starts from the last selection.
- A tip about accents when a test starts.

Not in this change: voice input (T-3, mic buttons left out), spaced repetition and Review (FSRS; attempts are saved
with no schedule), the Tests tab, ads (AD-2), store review prompt (T-10), reminder offer (RM-2), streak.

## Capabilities

### New Capabilities
- `verb-test`: setup, test and score.

### Modified Capabilities
- `user-data`: attempts are now written, and each verb's starting selection is stored.
- `design-system-components`: checkbox, mood row, answer row, dialog, accent tip, determinate progress.

The list and details specs don't change: their test button already reports the verb to a setup callback.

## Impact

- New module `:feature:verbtest`; `:shared` opens it over the app shell.
- `:core:domain`: test lines and checking. `:core:data` / `:core:database`: attempt writing, user database version 2.
- `:core:designsystem`: the components above. `:core:data` settings: last tip shown.
- No API change and no new library.

## Figma

File `1TyF6efL7m5d6DSTktnnLy`. URL:
`https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=<id>`

| Frame | Light | Dark |
|---|---|---|
| TS-01 setup, first test | 56-4231 | 56-4407 |
| TS-02 setup, mood off | 56-4424 | 56-4587 |
| TS-03 setup, nothing selected | 56-4604 | 56-4694 |
| TE-01 typing | 57-4826 | 57-4968 |
| TE-02 checked | 57-4991 | 57-5087 |
| TE-03 leave the test | 57-5106 | 57-5245 |
| TE-04 score | 57-5268 | 57-5293 |
| TE-05 no tense checked | 57-5307 | 57-5331 |
| PL-03 typing, phone landscape | 87-10021 | 90-12175 |
| TP-03 typing, tablet portrait | 90-1922 | 90-12506 |
| TL-03 typing, tablet landscape | 90-2022 | 90-12531 |

Components: Mood row 52-3100, Checkbox 49-152, Answer row 52-154, Dialog 49-155, Accent tip 49-179.

## PR slices

One `tasks.md` section is one slice and one PR. Each is a small, working feature with its UI, domain, data, tests and
layouts, about 500 changed lines; one that grows well past that is split again by behaviour.

1. **Choose tenses.** 2. **Answer and check.** 3. **Forgiving checking.** 4. **Score.**
5. **Remember my tenses.** 6. **Accent tip.**

**Accepted size, slice 1.** Slice 1 (Choose tenses) is 1,628 changed lines outside `openspec/` (987 production,
641 test), well past the ~500 budget. The developer accepted it on 2026-12-18 and it ships as one PR; a review should
not report its size as a finding. The acceptance covers slice 1 only.

## Review stop line (R11)

One `/verify` round per slice is enough. Fix a finding only if a user would hit it, it breaks a scenario in the spec,
or it risks losing data or exposing something. Leave a rare case and move on. Each PR description says this.

## Decided with the developer (not in Notion or Figma)

- A failed save still shows the score, plus the snackbar "Couldn't save your test.".
- With a screen reader on, the score screen's "Closes in … s" line is hidden.
- The French and Romanian texts were drafted for this change.
- A wrong answer with several accepted spellings shows the first one; accent tip 7 waits for the Review change.
