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

**D2. Observed read.** `VerbCatalog.observeVerb(slug)` is a `Flow<VerbDetails?>`: the details, or null when the verb
is not stored. It is one Room `@Transaction` query returning the verb with its forms, translation and synonyms as
`@Relation` fields, so Room watches every table it reads and a replace is never seen half done. The relation rows come
back in no set order, so the mapper restores the display order. A read failure ends the flow with its exception and the
ViewModel handles it once with `catch` (Unavailable state); wrapping each emission in a `Result` would give two failure
channels and break `catch` and `retry`.

**D3. New `:feature:verbdetails`,** with the same structure as `:feature:verblist` (State, Action, Event, ViewModel,
Root, Screen, Koin module). One ViewModel serves the pane whatever verb is open: the Root sends it `OnOpenVerb(slug)` when
the slug changes, and the state follows with `flatMapLatest`, combining `observeVerb`, favourite slugs and `observeScores`
of that slug. The state carries its slug, so the Root shows Loading until the state is the one for its slug.

**D4. The Verbs stack is a `ListDetailPaneScaffold`** in `:shared`, inside `AppShell`. One
`rememberListDetailPaneScaffoldNavigator<String>()` (the content key is the verb slug) holds the list/details history:
a list tap, or a synonym in the details, calls `navigateTo(Detail, slug)`; back calls `navigateBack()`. Add
`adaptive-layout` and `adaptive-navigation` to the version catalog next to the `adaptive` artifact already used by
`:core:presentation` (same `material3-adaptive` version; check that the multiplatform artifacts exist for Android and iOS
at that version before wiring). No NavHost and no route types are needed for this stack.
Library considered: Navigation Compose with type-safe routes plus a hand-written move of the open verb when the layout
changes (the first version of this design). Rejected because the scaffold already decides, per window size, whether to
show the list, the details or both, so there is nothing to move. Other alternatives: Navigation 3, a hand-made stack.

**D5. The panes are the scaffold's.** `listPane` shows `VerbListRoot` and `detailPane` shows `VerbDetailsRoot(slug)`, or,
while no verb is open, `VerbListEmptyDetailRoot` (the top 10 panel or the empty state, which `:feature:verblist` keeps).
The open verb is not list state: `VerbListRoot` takes `selectedSlug` to mark the cell, reports every tap through
`onVerbClick`, and the navigator decides what that means in the layout. In list–detail a new verb replaces the open one,
so there is no history to carry to a phone. The list's grid state is hoisted above the scaffold, because the list
leaves the composition while a verb fills a phone. The pane count comes from `WindowLayout`, not from the window size
class: a phone in landscape is as wide as a tablet and shows one pane. The list pane is 360 dp wide, set on the pane.
On Medium width, back first clears the open verb.

**D6. One navigator holds the open verb.** The navigator is saved (it survives rotation, resizing and process death), so
the open verb is the same object in every layout: phone, landscape phone and list–detail only differ in what the
scaffold shows. There is no move across layouts. Scroll state is saved per slug above the scaffold, so a verb keeps its
place when the layout changes and when it is reopened.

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

- [The scaffold's directive may not match our split] → set the pane directive to the 360 dp list pane and the 600 dp
  split, and cover it with UI tests that set the window size (below, at and above 600 dp, including Medium width where
  back clears the selection). A device rotation test covers keeping the verb and scroll position across recreation.
- [Details may open slower than 300 ms (N-2)] → measure on the emulator (task 6.3) and optimise only if it misses.
- [Screens differ from Figma by the missing speaker icons] → expected until the speech change; note it in the PR.
- [The new strings are not in Notion] → the user approved the table in the verb-details spec (*Languages*).
