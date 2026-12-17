# VerbeClair work rules

The general rules (R1–R24) live on the Notion **Rules** page and apply to every project:
https://app.notion.com/p/Rules-42cd02620bc180179bf6eefbc6ff64e9

This file holds only what is specific to VerbeClair and refers to those rules by number. It never copies them.
`openspec/config.yaml` stays the authority for sources of truth (Figma, Notion), per-artifact rules and the
definition of done; if the two disagree, `config.yaml` wins. Rules change only through R15: update the Notion page
and this file in the same change.

## How each rule applies here

| Rule | In VerbeClair |
|---|---|
| R1 PR slicing | `openspec/config.yaml`: PR SLICING section, plus the `proposal` and `tasks` rules |
| R2 Architecture | Modules `core/{data,database,designsystem,domain,presentation}`, `feature/*`, `:shared`, `:androidApp`, `iosApp`. Skills: `android-module-structure`, `kmp-module-structure`, `android-compose-architecture`, `android-data-layer` |
| R3 MVI | Skill `android-presentation-mvi`; adaptive structure: `compose-adaptive-layouts` |
| R4 Tests | Skills `android-unit-testing`, `android-integration-testing`, `android-ui-testing`, `kotlin-mutation-testing`. Android device tests run on `emulator-5574` (phone) or `emulator-5576` (tablet), never on another project's emulator. AssertK for assertions in every test source set; `kotlin.test` only for `@Test`, `@BeforeTest`, `@AfterTest`, `@Ignore`: detekt `NonAssertKAssertion` (`tooling/detekt-rules`). Older `kotlin.test` assertions stay in the module baselines until their module moves |
| R5 Errors | Skill `android-error-handling`; detekt `FlowOfResult` (no `Flow`/`StateFlow`/`SharedFlow` of `Result`) |
| R6 Koin | Skill `android-di-koin` |
| R7 Skill first | Skills live in `.claude/skills` |
| R8 Spec-driven flow | `openspec/`, `/opsx:*` skills; order in `AGENTS.md` item 9 |
| R9 Commits | Skill `git-commit` |
| R10 ADRs | Skill `architecture-decision-record` |
| R11 Review readiness | Skill `verify` and `/finalize`; the stop line for `/verify` findings applies to every change and PR slice |
| R12 Version catalog | `gradle/libs.versions.toml`, convention plugins in `build-logic` (skill `android-version-catalog`); Konsist `BuildScriptRulesTest` (no `project(":…")`, no `"group:artifact:version"` in build scripts) |
| R13 UI values | Konsist `StringResourceCompletenessTest` (en/fr/ro); detekt `HardcodedUserFacingString`, `RawColorLiteral`, `ThemeColorDirectUse` |
| R14 Review comments | Skill `superpowers:receiving-code-review` |
| R18 Static analysis | `detekt.yml`, `.editorconfig`, custom rules in `tooling/detekt-rules`, including the good-practice rules `ViewModelInitBlock`, `RequiredCallbackDefaultsToNoOp` and `LazyItemsWithoutKey` |
| R19 Architecture tests | `tooling/konsist`: Structure, LayerPurity, DataLayer, MviContract, TestConvention, StringResourceCompleteness |
| R20 Coverage | Floor per module in its `build.gradle.kts` (`coverageFloor { linePercent }`); PIT on `:core:domain` and `:core:database`; plugin `JacocoConventionPlugin` in `build-logic`. `PreviewAwareCoverageVerification` leaves the `@Preview` functions out of the floor: every method whose name contains `Preview`, and the classes the compiler makes for them |
| R21 CI tiers | `.github/workflows/ci.yml`, task list `scripts/ci/fast-tasks.txt`, `scripts/ci/decide-jobs.sh`, `scripts/ci/task-drift.sh` |
| R22 Agent gates | Hooks in `.claude/hooks`, `scripts/finalize.sh`, `/finalize`, `/verify`, spec `agent-quality-gates` |
| R23 Design | Figma file and Notion pages in `openspec/config.yaml`; icons via skill `figma-to-android-vector`; previews per state |
| R24 Branching | `main` ← `dev` ← work branch, as in `AGENTS.md` item 8 |
| R25 Named arguments | detekt `PositionalLiteralArgument` (a positional `true`, `false`, `null` or `""` in a call with two or more arguments); the rest by review. detekt `style>NamedArguments` stays off in `detekt.yml` |
| R26 Closed sets are enums | Konsist `ClosedSetRulesTest` (no `String` `code`/`…Code` outside the data layer). The API's mood and tense codes (for example `"IMPERATIF"`) stay strings in the data layer; the mapper maps them to `VerbMoodCode`/`VerbTenseCode` and skips an unknown code |

## VerbeClair specifics

- iOS tasks need Xcode set per command: `DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer ./gradlew ...`.
  Never change `xcode-select` or the shell profile.
- Emulators are the `VerbeClair_*` AVDs, started with `scripts/emulator/verbeclair-emulator.sh`; run device tests with
  `ANDROID_SERIAL=emulator-5574 ./gradlew connectedAndroidDeviceTest`.
- `./gradlew build` does not run the Android device tests; "all tests pass" also needs `connectedAndroidDeviceTest`.
- `pr-gate.sh` treats any `gh ... pr create` text as the PR command and requires `--base` explicitly.
