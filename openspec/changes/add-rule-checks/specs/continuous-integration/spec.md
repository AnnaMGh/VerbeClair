## ADDED Requirements

### Requirement: Project conventions are checked
The checks and unit tests check SHALL fail when production code breaks one of these Notion rules or good practices, and
SHALL pass on code that follows them. Test source sets are not checked by these rules.

- R25: in a call with two or more arguments inside its parentheses, a `true`, `false`, `null` or `""` argument is
  named. Collection builders and callees that cannot take named arguments (Java) are listed as exceptions.
- R5: no `Flow`, `StateFlow` or `SharedFlow` (mutable or not) has `Result` or `EmptyResult` as its element type.
- A ViewModel has no `init` block.
- A composable parameter named `onAction` or `on…Click` has no `{}` default.
- An `items` or `itemsIndexed` call of a lazy list or grid passes a `key`, unless it only passes a `count`.
- R12: no build script declares a module dependency with `project(":…")` or a library with a
  `"group:artifact:version"` string.
- R26: outside the data layer (`data`, `database`, `dto` and `entity` packages), no property or parameter named `code`
  or ending in `Code` has type `String`.

#### Scenario: Unnamed boolean
- **WHEN** production code calls `registerVerification(name, true)`
- **THEN** the checks and unit tests check fails and its log names the call and asks for a named argument

#### Scenario: Named boolean and single argument
- **WHEN** production code calls `registerVerification(name, deviceTask = true)` or `MutableStateFlow(false)`
- **THEN** that call is not reported

#### Scenario: Stream of results
- **WHEN** a repository declares `fun observe(): Flow<Result<Verb, DataError>>`
- **THEN** the check fails and its log names the type

#### Scenario: Work in a ViewModel init
- **WHEN** a class extending `ViewModel` has an `init` block
- **THEN** the check fails and its log names the ViewModel

#### Scenario: Optional click handler
- **WHEN** a composable declares `onFavouriteClick: () -> Unit = {}`
- **THEN** the check fails; `onTitleRowHeightChange: (Int) -> Unit = {}` is not reported

#### Scenario: Lazy items without a key
- **WHEN** a lazy list calls `items(verbs) { … }` with no `key`
- **THEN** the check fails; `items(count = 3) { Skeleton() }` is not reported

#### Scenario: Module dependency by path
- **WHEN** a build script declares `implementation(project(":core:domain"))`
- **THEN** the check fails and its log names the build script

#### Scenario: String code outside the data layer
- **WHEN** a presentation model declares `val moodCode: String`
- **THEN** the check fails and its log names the declaration; the same property in an `entity` package is not reported
