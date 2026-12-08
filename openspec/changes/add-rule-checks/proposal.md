## Why

Several Notion rules and good practices are checked only by review: named arguments (R25), closed sets as enums
(R26), streams that do not wrap emissions in a `Result` (R5), dependencies through the version catalog and type-safe
project accessors (R12), no work in a ViewModel `init`, required click callbacks, and stable keys in lazy lists. Review
misses them; a check in the build does not. R26 is also broken today: the verb details screen turns the mood enum back
into a string, tense codes are strings in the domain, and the mapper crashes on a mood code it does not know.

## What Changes

- New detekt rules: positional `true`/`false`/`null`/`""` in a call with several arguments (R25); a `Flow` of `Result`
  (R5); an `init` block in a ViewModel; an `= {}` default on `onAction`/`on…Click` composable parameters; `items(…)`
  without `key` in lazy lists. Existing call sites that break R25 are named.
- New Konsist checks: build scripts use type-safe project accessors and the version catalog (R12); outside the data
  layer, no `code`/`…Code` value is a `String` (R26).
- R26 refactor: tense codes become an enum in the domain; the verb details UI model, conjugation list and scroll anchor
  carry the mood and tense enums; the mapper skips a mood or tense whose code is unknown instead of crashing.
- `openspec/RULES.md`, the Notion Rules page (R25, R26 "Check:" lines and the "Rule changes" log) and the Good practices
  page (tags, "no automatic check yet" list, log) say which tool now checks each item.
- Not in this change: unknown verb group, auxiliary or person values (their mapper still uses `valueOf`); checks that
  cannot be automated without noise (raw `dp` outside the design system, test text from string resources, `remember`
  misuse).

## Capabilities

### New Capabilities
- None.

### Modified Capabilities
- `continuous-integration`: the checks and unit tests check also enforces the new project conventions.
- `verb-details-screen`: a mood or tense whose code the app does not know is left out instead of crashing the screen.

## Impact

- **Requirements:** Notion Rules page (R5, R12, R25, R26): https://app.notion.com/p/Rules-42cd02620bc180179bf6eefbc6ff64e9,
  and its child "Good practices (not rules)": https://app.notion.com/p/42dd02620bc181969625c77ffa2343bc. Mood and tense
  codes: Notion API page, "Moods and tenses": https://app.notion.com/p/VerbeClair-API-3f1d02620bc18082b1d7d0bad9581b31.
  The handling of an unknown code (skip it) was decided with the user on 2026-12-08; neither page specifies it.
- **Figma:** no screen or component changes; previews keep their Figma links.
- **Code:** `tooling/detekt-rules`, `tooling/konsist`, `detekt.yml`, `core/domain` (verb details model),
  `core/database` (details mapper), `feature/verbdetails` (UI model, conjugation list), `shared` (scroll state saver),
  plus the call sites named for R25.
- **PR slices** (stacked, about 500 changed lines each, each with its tests):
  1. R25 and R5 rules with the named call sites.
  2. ViewModel `init`, required callbacks and lazy list keys rules.
  3. Build-script check (R12, type-safe accessors).
  4. R26 refactor (domain, data mapper, verb details UI, scroll state) with its Konsist check.
