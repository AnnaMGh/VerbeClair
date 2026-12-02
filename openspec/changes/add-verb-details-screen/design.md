## Context

- `AppShell` shows `VerbListRoot` with empty click callbacks. There is no navigation library, only
  `navigationevent` for the list–detail back handler.
- `VerbDao` reads a verb's rows with one-shot calls. `replace()` is transactional.
- The pinned dataset (v3) holds English only, and `translations` has one row per verb with its `language`.
- Features must not depend on each other. `VerbListScreen` owns the tablet right pane (`DetailPane`).
- Dataset shapes (v3): 1 spelling with 0, 1 or 2 pronouns; 2 spellings with 0, 1 or 2; 4 spellings without a person.
  The only two-pronoun lists are il/elle and ils/elles. `root + suffix[i]` always equals `conjugation[i]`.
  7 verbs have no translation and no definition. Every synonym slug exists.

## Goals / Non-Goals

**Goals:** form writing as pure, reusable logic (tests and speech will use it); no schema change; one owner of "which
verb is open" per layout.

**Non-Goals:** speech, Romanian data, per-tab back stacks, test setup.

## Decisions

**D1. Form text builder in `:core:domain`.** A pure function turns a form (plus its mood code; the Impératif present and past differ by the auxiliary) into parts of
`(text, role)` with role context, stem or ending; the plain string is their concatenation. The UI only maps roles to
styles and uses the plain string for accessibility. Alternative: build `AnnotatedString` in the feature. Rejected: the
rules would need Compose to test and could not be reused. Spec: *Form text*, *Agreement variants*.

**D2. Observed read.** `VerbCatalog.observeVerb(slug)` is a `Flow` of a typed result holding the details or nothing.
It is driven by an observed query on the verb row, and each emission loads all rows in one transaction, so a replace is
never seen half done. No `distinctUntilChanged` on the verb row alone, which would drop child-only changes. A failure
is caught and emitted as `DataError.Local`; confirm the shape against the Konsist repository rule.

**D3. New `:feature:verbdetails`,** with the same structure as `:feature:verblist` (State, Action, Event, ViewModel,
Root, Screen, Koin module). The ViewModel takes the slug and is keyed by it. It combines `observeVerb`, favourite slugs
and `observeScores`.

**D4. Navigation Compose with type-safe routes** (list, details(slug)) in `:shared`, inside `AppShell`, Verbs stack
only. Pick the JetBrains multiplatform version that works with Compose Multiplatform 1.12.1 and add it to the version
catalog. Alternatives: Navigation 3 (newer on iOS); a hand-made stack (would redo saved state per entry).

**D5. Tablet pane is a slot.** `VerbListRoot` takes a composable for the selected slug, supplied by `:shared`;
`:feature:verblist` keeps the empty state and top 10 panel. The selected slug is not list state: `VerbListRoot` takes
`selectedSlug`, `onSelectVerb` and `onClearSelection` as parameters, and a synonym in the pane calls `onSelectVerb`. The list
reports a tap for navigation only outside list–detail.

**D6. One owner per layout.** `:shared` owns the open verb (saved, above the NavHost): in list–detail its selected slug, otherwise the top navigation
route. On a layout change `:shared` moves it across: route → pop to list and select; selection → navigate to
details. Scroll state is saved per slug above the layout switch.

**D7. Adaptive card flow.** The screen takes `WindowLayout` and measures its conjugation width.
- Multi-row cards: 1 column on phone portrait, 2 on phone landscape, and in the tablet pane
  `floor((width - 32 + 12) / (210 + 12))` limited to 1…3. 210 dp gives TP-01 1 column (393 dp) and TL-01 3 (753 dp),
  and also PL-02's 2 (471 dp, 213.5 dp cards).
- One-row cards: neighbours in a mood share a line, half each, when both fit without wrapping. This holds in every
  layout (TL-01 draws Infinitif as two halves). A small custom `Layout` handles one pair only: if both cards'
  `maxIntrinsicWidth` fits in half the line, they sit side by side with equal widths, otherwise stacked at full width.
  It asks the real cards, so text styles, padding and font scale are included. The screen decides which neighbours are
  paired, and each pair is one lazy list item. Alternatives: a text measurer (repeats the card's styles and padding, and
  breaks pairing when they drift apart); `FlowRow` (made for general wrapping, so "each fits in half" would need size
  workarounds, not verified).
  TL-05 first drew falloir's one-row tenses three per line, against N-15. N-15 wins, and both TL-05 frames (light
  and dark) were changed to two per line (user decision, 2026-12-01).
- Items are laid out lazily: a verb has up to about 130 rows and must open in under 300 ms.

**D8. Reuse and new components.** Reused: `EmptyState(tone = Error)` with `VerbeClairButton`, `VerbeClairSnackbar`,
`VerbeClairIconButton`, `flagScreenBackground`, `WindowLayout`, icons `ArrowBack`, `Exam`, `Star`, `StarFilled`,
`FileX` (already exported from Figma). New because neither the code nor an existing variant covers them: app bar,
mood header, conjugation row, tense card, language fallback tag, and the synonym chip (`VerbeClairFilterChip` is a
selectable control; re-check before adding).
The header's test and star buttons are drawn as on `VerbCell` (44 dp, the star tinted `ending`), because
`VerbeClairIconButton` is 48 dp and takes no tint.

**D9. Tokens.** Colours: `on-surface`, `on-surface-variant`, `primary`, `primary-container`, `on-primary-container`,
`surface-container-low`, `surface-container-high`, `outline-variant`, `error-container`, theme `ending`. Type styles:
Display/Verb Large, Title/Verb, Headline/Small, Title/Large, Title/Medium, Title/Small, Body/Large, Body/Medium,
Label/Large, Label/Medium, Conjugation/Form. Radii xs, sm, lg, full; spacing from the theme. Check each against
`get_variable_defs` before use and add only what the theme lacks.
Figma text keeps its whole line height, also on a single line. The theme's Figma text styles (`TypeTokens`) set
`LineHeightStyle(Center, Trim.None)`, so components need no per-component fix. This also changes text heights on
existing screens; for example, verb list cells now match Figma (user decision, 2026-12-01).

**D10. Shared labels.** The group, auxiliary, reflexive and frequency labels, the score format and the favourite failure
message move to `:core:presentation` resources. The favourite labels ("Add to favourites" / "Remove from favourites")
stay in `:core:designsystem`, where `VerbCell` uses them, so the design system does not depend on `:core:presentation`;
the details star gets them from the design system (task 4.3) (user decision, 2026-12-01). Design-system resources that other
modules use are public (`publicResClass = true`; Compose Resources sets this for the whole `Res` class) (user decision,
2026-12-01).

**D11. English fallback.** Show the tag when the current Compose locale language is `ro` and the stored translation
language is not `ro`. Correct today with English data, and unchanged when Romanian rows arrive.

**D12. Layouts.** Phone portrait: one lazy list under the app bar; the title appears when the header infinitive leaves
the viewport. Landscape: 300 dp scrollable header column, divider, lazy conjugation. Tablet pane: one lazy list, no
app bar, 16 dp above the header. Light and dark come from the theme only.

## Risks / Trade-offs

- [Layout switching can lose or duplicate the open verb] → one function does the move (D6). The move happens only when
  the window crosses into or out of list–detail (folding, split-screen resizing, rotating some in-between sizes). UI
  tests that set the window size cover it in both directions. Rotating a `pixel_6` only switches between the two phone
  layouts, so the device rotation test covers keeping the verb and scroll position across recreation, not the move.
- [Details may open slower than 300 ms (N-2)] → measure on the emulator (task 6.3) and optimise only if it misses.
- [Screens differ from Figma by the missing speaker icons] → expected until the speech change; note it in the PR.
- [The new strings are not in Notion] → the user approved the table in the verb-details spec (*Languages*).
