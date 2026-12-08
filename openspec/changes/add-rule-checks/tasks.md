## 1. Slice 1: named literal arguments (R25) and streams of results (R5)

- [x] 1.1 `PositionalLiteralArgument` rule, registered and active in `detekt.yml` with `ignoredCallees`; covered by `PositionalLiteralArgumentTest` (bare `true`, `null`, `""`, trailing lambda, builders, ignored callee, test-path exclusion)
- [x] 1.2 `FlowOfResult` rule, registered and active; covered by `FlowOfResultTest`
- [x] 1.3 Name the reported call sites (preview helpers, `ScrollAnchor`, `VerbListItem`, `stateIn`, iOS `setResourceValue`); `./gradlew detekt :androidApp:detektDebug ktlintCheck` passes

## 2. Slice 2: ViewModel init, required callbacks, lazy list keys

- [x] 2.1 `ViewModelInitBlock` rule; covered by `ViewModelInitBlockTest`
- [x] 2.2 `RequiredCallbackDefaultsToNoOp` rule (`onAction`, `on…Click`); covered by `RequiredCallbackDefaultsToNoOpTest`
- [x] 2.3 `LazyItemsWithoutKey` rule (count-only calls exempt); covered by `LazyItemsWithoutKeyTest`
- [x] 2.4 All three registered and active; `./gradlew detekt :androidApp:detektDebug` passes

## 3. Slice 3: build scripts (R12, type-safe accessors)

- [x] 3.1 `BuildScriptRulesTest` in `tooling/konsist`: no `project(":…")`, no `"group:artifact:version"`, and a guard that at least one build script is read; `./gradlew :tooling:konsist:test` passes

## 4. Slice 4: closed sets as enums (R26)

- [x] 4.1 `VerbTenseCode` enum in `:core:domain`; `VerbTense.code` uses it
- [x] 4.2 Details mapper skips unknown mood and tense codes; covered by `VerbDetailsMapperTest` (unknown mood, unknown tense)
- [x] 4.3 `MoodUi`, `TenseUi`, `ConjugationItem`, `ScrollAnchor` and `tenseCardTag` take the enums; the scroll state saver restores them; covered by the existing verb details and scroll state tests
- [x] 4.4 `ClosedSetRulesTest` in `tooling/konsist` (no `String` `code`/`…Code` outside the data layer); `./gradlew :tooling:konsist:test` passes

## 5. Docs

- [x] 5.1 `openspec/RULES.md` rows R5, R12, R18, R25, R26 name the new checks
- [x] 5.2 Notion Rules ("Check:" lines of R25 and R26, "Rule changes" log) and Good practices (tags, "no automatic check yet" list, log) updated

## 6. Done gate

- [ ] 6.1 All tests pass (`./gradlew build` from the root with `DEVELOPER_DIR` set, and `connectedAndroidDeviceTest` on `emulator-5574`); `openspec validate add-rule-checks --strict` reports no errors
