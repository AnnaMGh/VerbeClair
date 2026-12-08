## Context

See proposal.md for why. The project already has 75 custom detekt rules (`tooling/detekt-rules`, configured only in
`detekt.yml`) and Konsist suites (`tooling/konsist`). detekt runs in two kinds of task: the plain `detekt` task reads
syntax only, and the type-resolving tasks (`detektDebug`, `detektMain`) run only on the Android app and the JVM tooling
modules, not on the Kotlin Multiplatform modules where almost all app code lives.

## Goals / Non-Goals

**Goals:**
- Each new check fails on the shape the rule forbids and stays silent on correct code today (R18).
- Every existing violation is fixed in the slice that adds its check, so the build stays green.

**Non-Goals:**
- Unknown verb group, auxiliary or person values (their mapper keeps `valueOf`; a follow-up).
- Practices that cannot be checked without noise: raw `dp` outside the design system (the 12 hits are named Figma
  layout sizes), test text from string resources (many literal verb names are intended), `remember` misuse,
  `snapshotFlow`, slot contents, events versus clicks, one behaviour per test, PR size.
- Layer and feature direction between modules: the Gradle module graph and `NoCrossFeatureRouteImport` already
  enforce it, so a Konsist copy would report the same thing twice.

## Decisions

- **Syntax-only detekt rules.** The R25 rule would ideally resolve the callee to skip Java methods, which cannot take
  named arguments. But a rule that needs the Analysis API runs only in the type-resolving tasks, which skip the KMP
  modules, so it would check almost nothing. Instead the rule reads syntax and takes an `ignoredCallees` list in
  `detekt.yml` (the vararg collection builders, `Pair`, `Triple`, and Java callees such as `FileOutputStream`).
  Kotlin/Native allows named arguments on Objective-C methods, so iOS calls are named rather than listed.
- **detekt `style>NamedArguments` not used (R16).** It reports every call with more than a number of arguments,
  whatever their values, so it would flag obvious calls; R25 asks for a scoped check.
- **R25 counts arguments inside the parentheses.** A trailing lambda is not an option, so
  `joinToString("") { … }` is a one-argument call.
- **Required callbacks are matched by name** (`onAction`, `on…Click`). A component cannot tell which callbacks are
  required, but click handlers and the MVI `onAction` always are; measurement hooks such as `onTitleRowHeightChange`
  are optional by nature.
- **Lazy `items` with only `count` are exempt.** Skeleton placeholders have no data to key on.
- **Build-script check as a file walk in `tooling/konsist`.** Konsist's scope parses Kotlin sources and the build
  scripts are not its subject, so the test reads every `*.gradle.kts` and `build-logic` source as text. A guard
  assertion fails if it finds no build script, so a wrong root cannot pass silently.
- **R26: enums in domain and presentation, strings only at the data boundary.** `VerbMoodCode` already exists;
  `VerbTenseCode` is added with the 13 tense codes from the API page. The mapper looks the codes up in `entries` and
  drops a mood or tense it does not know (decided with the user: skipping avoids two "unknown" moods sharing a list key
  or scroll anchor). The scroll state saver still writes names, because saved state must be primitive, and reads them
  back with the same lookup; a header position is saved as "no anchor", not as an empty mood code. The Konsist check
  matches properties and parameters named `code`/`…Code` of type `String` outside `data`, `database`, `dto` and
  `entity` packages, which covers the string codes the PR #24 review found.

## Risks / Trade-offs

- [A Java callee added later is reported by the R25 rule] → the finding names the callee; add it to
  `ignoredCallees` in `detekt.yml` with the others.
- [Matching by name misses a renamed type, e.g. a `Result` typealias with another name] → the rule's KDoc lists the
  names; new result types follow the `Result`/`EmptyResult` naming.
- [A future sync with a new tense code hides that tense until the app knows it] → intended; the code is added to the
  enum when the API page lists it.
