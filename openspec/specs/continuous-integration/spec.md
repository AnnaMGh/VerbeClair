# continuous-integration Specification

## Purpose

Automatic checks on GitHub for every change headed to `dev` or `main`, so merges are gated on proof rather than on
manual runs. A fast tier (checks and unit tests, and the iOS simulator tests) covers everyday work; a heavy tier (Android
release build, Android device tests, and iOS frameworks) runs for changes headed to or pushed to `main`.

## Requirements

### Requirement: When CI runs
CI SHALL run on every pull request whose base branch is `dev` or `main` (when it is opened, updated, reopened or marked
ready for review), on every push to `dev` or `main`, and when started by hand. It SHALL NOT run
on pushes to other branches unless they are part of such a pull request. It has two tiers. The **fast checks** (checks
and unit tests, iOS simulator tests) SHALL run for pull requests into `dev` or `main` and for pushes to `dev`. The
**heavy checks** (Android release build, Android device tests, iOS frameworks) SHALL run for pull requests into `main`,
and pushes to `main`. A push to `main` SHALL also run the iOS simulator tests. A run started by
hand SHALL run every check. When a newer run starts for the same pull request, or for a newer push to `dev`, the older
run SHALL be cancelled. Runs for pushes to `main` SHALL NOT be cancelled once started. CI has no scheduled runs; running
the heavy checks nightly on `dev` is a possible later addition, listed in Notion under "Later versions".

#### Scenario: Pull request into dev
- **WHEN** a pull request from a work branch into `dev` is opened
- **THEN** the fast checks run and the heavy checks are skipped

#### Scenario: Pull request into main
- **WHEN** a pull request from `dev` into `main` is opened
- **THEN** the fast checks and the heavy checks run

#### Scenario: Merge into dev
- **WHEN** a pull request is merged into `dev`
- **THEN** the fast checks run on the resulting `dev` commit

#### Scenario: Merge into main
- **WHEN** `dev` is merged into `main` through a pull request
- **THEN** the heavy checks and the iOS simulator tests run on the resulting `main` commit, and the checks and unit
  tests don't

#### Scenario: New commit on an open pull request
- **WHEN** a newer commit is pushed to an open pull request, or to `dev`, while the older run is in progress
- **THEN** the older run of the same pull request, or of the `dev` push, is cancelled

#### Scenario: Push to dev with an open release pull request
- **WHEN** a commit is pushed to `dev` while a pull request from `dev` into `main` is open
- **THEN** both the `dev` push run and the pull request run happen, and neither cancels the other

#### Scenario: Work branch without a pull request
- **WHEN** a commit is pushed to a work branch that has no open pull request into `dev` or `main`
- **THEN** CI does not run

### Requirement: Runs that prove nothing are skipped
CI SHALL NOT start the check jobs for a draft pull request. For a pull request update into `dev`, or a push to `dev`,
whose files are all documentation (`openspec/`, `docs/`, `*.md`, `LICENSE`) or agent configuration (`.claude/`), CI
SHALL skip them only when the previous head's checks and unit tests and iOS simulator tests passed or were skipped. A
non-draft pull request into `main` and a push to `main` SHALL always run. Any other file, and any case where the changed
files can't be determined, SHALL count as code. A skipped job SHALL report Success, so that required checks do not
block the pull request.

#### Scenario: Documentation-only commit after a passing head
- **WHEN** a commit that only changes files under `openspec/` is pushed to an open pull request into `dev`, and the
  previous head's two fast checks passed or were skipped
- **THEN** the check jobs are skipped, their checks show as passing, and only the change-detection job uses runner time

#### Scenario: Documentation-only commit after a failing head
- **WHEN** a commit that only changes files under `openspec/` is pushed, and either fast check of the previous head
  failed, was cancelled, is still running or is missing
- **THEN** the fast checks run, so documentation can't turn a broken head green

#### Scenario: Documentation-only commit on a pull request into main
- **WHEN** a commit that only changes documentation is pushed to a non-draft pull request into `main`
- **THEN** the fast and heavy checks run

#### Scenario: Workflow or script change
- **WHEN** a commit changes `.github/workflows/ci.yml` or a file under `scripts/`
- **THEN** the jobs of the event's tier run

#### Scenario: Draft pull request
- **WHEN** a commit is pushed to a draft pull request
- **THEN** the check jobs are skipped

#### Scenario: Draft marked ready
- **WHEN** a draft pull request is marked ready for review
- **THEN** CI runs on its head commit

### Requirement: Checks and unit tests check
CI SHALL run, on a Linux runner and as explicit Gradle tasks, the Android debug build, Android lint of the app's debug
build, the JVM and Android host unit tests, compilation of every module's Android instrumented tests without running
them, ktlint formatting, detekt (including its type-resolved analysis of the app's debug build) with the tests of the
project's own rules, and the Konsist architecture rules. It SHALL NOT build the Android release variant. The Konsist
rules SHALL apply to all production source sets (`commonMain`, `androidMain`, `iosMain`, `jvmMain`) and to all test
source sets (`commonTest`, `iosTest`, `androidHostTest`, `androidDeviceTest`), and detekt and ktlint SHALL apply the
test-specific settings to all of the test source sets. The check SHALL fail if any task fails, and SHALL fail when a
test, detekt, ktlint or debug lint task of `./gradlew build` is neither in its task list nor in a named exclusion.

#### Scenario: Everything builds
- **WHEN** the debug build, every unit test and every static check passes
- **THEN** the checks and unit tests check passes

#### Scenario: Unit test failure
- **WHEN** a unit test or a detekt rule fails
- **THEN** the checks and unit tests check fails and its log shows the failure

#### Scenario: Broken instrumented test source
- **WHEN** an Android instrumented test source file no longer compiles
- **THEN** the checks and unit tests check fails without starting an emulator

#### Scenario: New module's tests are missing from the list
- **WHEN** a change adds a module whose test task is not in the task list
- **THEN** the checks and unit tests check fails and its log names the missing task

#### Scenario: Formatting violation
- **WHEN** a Kotlin file in any source set, `commonTest` included, breaks the formatting rules
- **THEN** the checks and unit tests check fails and its log names the file, line and rule

#### Scenario: Architecture rule violation in shared code
- **WHEN** a class in `commonMain` breaks an architecture rule, for example a ViewModel without a public state flow
- **THEN** the checks and unit tests check fails and its log names the class and the rule

#### Scenario: Preview in a separate file
- **WHEN** a `@Preview` is declared in a file that does not declare the composable it previews, for example a `*Previews.kt` file
- **THEN** the checks and unit tests check fails and its log names the preview

#### Scenario: Test-only rule in a multiplatform test source set
- **WHEN** a test in `commonTest` breaks a rule meant for test code, for example a banned mocking library
- **THEN** the checks and unit tests check fails, in the same way as for a test in `androidHostTest`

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

### Requirement: iOS simulator tests check
CI SHALL run every module's `commonTest` and `iosTest` tests on the iOS simulator, as a debug test build, on a macOS
runner with Xcode. It SHALL NOT compile for iOS devices or link the frameworks. The check fails if any task fails.

#### Scenario: iOS tests pass
- **WHEN** the iOS simulator code compiles and every test passes on the iOS simulator
- **THEN** the iOS simulator tests check passes

#### Scenario: iOS test failure
- **WHEN** an iOS simulator test fails
- **THEN** the iOS simulator tests check fails and its log shows the failing test, while the other checks are
  unaffected

### Requirement: Android device tests check
CI SHALL run `./gradlew connectedAndroidDeviceTest` on an Android emulator in the heavy tier, so that every module's
`commonTest` (including Compose UI tests) runs as instrumented tests. The check fails if any test fails or the emulator
can't start.

#### Scenario: Instrumented tests pass
- **WHEN** every instrumented test passes on the emulator
- **THEN** the Android device tests check passes

#### Scenario: Compose UI test failure
- **WHEN** a Compose UI test in `commonTest` fails on the emulator
- **THEN** the Android device tests check fails and the test report is available from the run

#### Scenario: Emulator or runner failure
- **WHEN** the emulator crashes or the test step fails or is killed before the tests finish, while the runner is still alive
- **THEN** the Android device tests check fails, and the run shows the memory state and any out-of-memory kernel
  messages

#### Scenario: Pull request into dev
- **WHEN** a pull request into `dev` is opened or updated
- **THEN** no emulator is started

### Requirement: Pull request caches are removed
The caches written by a pull request SHALL be deleted when the pull request is closed or merged, so that they don't
push the repository over its cache limit and evict the caches of `dev`.

#### Scenario: Pull request merged
- **WHEN** a pull request is merged or closed
- **THEN** every cache under its `refs/pull/<n>/merge` ref is deleted and the caches of `dev` are untouched

#### Scenario: Pull request without caches
- **WHEN** a pull request closes and wrote no caches (for example a draft or a documentation-only one)
- **THEN** the cleanup finishes successfully without deleting anything

### Requirement: Secrets
CI SHALL give the dataset token to Gradle only through the `FRENCH_VERBS_DATASET_TOKEN` repository secret, exposed as
an environment variable, and SHALL NOT need a `local.properties` file. Secret values SHALL never be printed, written to
artifacts, or committed. The workflow SHALL have read-only access to the repository contents.

#### Scenario: Dataset download in CI
- **WHEN** the build needs the bundled dataset
- **THEN** it authenticates with the secret's value and the log shows the value masked

#### Scenario: Secret missing
- **WHEN** the repository secret is not set
- **THEN** the dataset download fails with the build's message naming the missing token, and the check fails

### Requirement: Merge gating
Every check job and the change-detection job SHALL have stable names. `dev` SHALL require `Changes`,
`Checks and unit tests` and `iOS simulator tests`. `main` SHALL require those three and `Android release build`,
`Android device tests` and `iOS frameworks`. `Changes` is required because the jobs that depend on it are skipped, and
so count as passed, when it fails. A pull request whose required checks have not passed SHALL NOT be mergeable once the
settings are applied. The settings are applied only with the user's approval.

#### Scenario: Failing check blocks the merge
- **WHEN** the required checks are enabled and any one of them fails on a pull request
- **THEN** GitHub does not allow merging that pull request

#### Scenario: Change detection fails
- **WHEN** the change-detection job fails
- **THEN** the pull request can't be merged

#### Scenario: All checks pass
- **WHEN** all required checks pass and the user approves of the change
- **THEN** the pull request can be merged

### Requirement: Coverage floors
The checks and unit tests job SHALL verify the line coverage of the unit tests of every module that has a JVM or Android
host test target against that module's floor, and SHALL fail if any module is below its floor. A module that has no
such target but has Android device tests SHALL be measured from the coverage of those device tests instead. Its floor
SHALL be checked by the Android device tests job right after the tests pass, because it needs the emulator, and SHALL
NOT be checked by the checks and unit tests job. A floor starts at the coverage measured when it is introduced and
SHALL only be raised, never lowered, unless the pull request states the reason. The target for every module is 80 %,
and a new module SHALL start at 80 %. A module that has neither a JVM or Android host test target nor device tests is
exempt, as are the `:tooling:*` build-tooling modules (plain Kotlin/JVM, outside the app and removed by the next
change), and the exempt modules SHALL be listed where the floors are defined, so that an exemption is visible and not
accidental.

#### Scenario: Module at or above its floor
- **WHEN** a module's measured coverage is equal to or higher than its floor
- **THEN** the coverage check passes for that module

#### Scenario: Module below its floor
- **WHEN** a change lowers a module's measured coverage below its floor
- **THEN** the job that checks that module fails and its log names the module, its coverage and its floor

#### Scenario: Floor raised with new tests
- **WHEN** a pull request adds tests that raise a module's coverage and raises its floor to match
- **THEN** the coverage check passes, and later changes are held to the higher floor

#### Scenario: Module measured from device tests
- **WHEN** a module has no JVM or Android host test target but has Android device tests
- **THEN** the checks and unit tests job skips it without needing an emulator, and the Android device tests job checks
  its coverage floor after the device tests pass

#### Scenario: Device tests fail
- **WHEN** an Android device test fails
- **THEN** the coverage floor of the modules measured from device tests is not checked

#### Scenario: Device coverage data is missing
- **WHEN** the coverage floor of a module measured from device tests is checked and no device test ran
- **THEN** the check fails and says to run the device tests first, and does not pass without measuring

#### Scenario: Exempt module
- **WHEN** a module has neither a JVM or Android host test target nor device tests
- **THEN** it is listed as exempt, has no floor, and its coverage does not fail the check

### Requirement: Android release build check
In the heavy tier, CI SHALL build the Android release variant of the app and run detekt's type-resolved analysis of
the release build. The check fails if either fails.

#### Scenario: Release build breaks
- **WHEN** the release variant of a pull request into `main` doesn't build
- **THEN** the `Android release build` check fails and its log shows the failure

### Requirement: iOS frameworks check
In the heavy tier, CI SHALL link the debug and release frameworks for the iOS simulator and the iOS device on a macOS
runner, in a job of its own with a 60 minute limit. The check fails if any framework fails to link or the limit is
reached. CI does not build the Xcode app.

#### Scenario: Frameworks link
- **WHEN** all four frameworks link
- **THEN** the `iOS frameworks` check passes

#### Scenario: Device code doesn't compile
- **WHEN** production code compiles for the simulator but not for an iOS device
- **THEN** the `iOS frameworks` check fails

### Requirement: Mutation testing
The checks and unit tests job SHALL run Pitest mutation testing on the JVM unit tests of `:core:domain` and
`:core:database`. No minimum score SHALL be enforced. An error while running Pitest SHALL fail the job. The score
SHALL be shown in the run's summary, and the report SHALL be available from the run.

#### Scenario: Low mutation score
- **WHEN** Pitest completes and some mutations survive
- **THEN** the job doesn't fail because of the score, and the summary and report show the result

#### Scenario: Pitest can't run
- **WHEN** Pitest stops with an error
- **THEN** the checks and unit tests check fails and its log shows the error
