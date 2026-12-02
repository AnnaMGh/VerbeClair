## MODIFIED Requirements

### Requirement: Check coverage and device tests before the agent pushes
When the agent pushes commits that change Kotlin, Gradle, detekt or editorconfig files, the project SHALL first run the
JaCoCo coverage floor checks, the iOS simulator tests and the Android instrumented tests on the project's own emulator,
cheapest first, followed by the coverage floor of the modules measured from those instrumented tests, and SHALL deny
the push with a trimmed failure report when any of them fails. A pass SHALL be remembered for the commit it ran on and SHALL NOT
be committed. The check SHALL NOT use or modify an emulator of another project.

#### Scenario: Coverage floor not met
- **WHEN** the agent pushes and a module is below its coverage floor
- **THEN** the push is denied and the report names the module and the floor

#### Scenario: Device coverage floor not met
- **WHEN** the agent pushes, the instrumented tests pass and a module measured from them is below its coverage floor
- **THEN** the push is denied and the report names the module and the floor

#### Scenario: iOS simulator test fails
- **WHEN** the agent pushes and an iOS simulator test fails
- **THEN** the push is denied, the report names the failing test, and the emulator is not started

#### Scenario: Instrumented test fails
- **WHEN** the agent pushes and an Android instrumented test fails
- **THEN** the push is denied, the report names the failing test, and the device coverage floor is not checked

#### Scenario: All checks pass
- **WHEN** the agent pushes and the coverage floors, the iOS simulator tests, the instrumented tests and the device
  coverage floor pass
- **THEN** the push goes ahead and the commit is recorded as checked

#### Scenario: Same commit pushed again
- **WHEN** the agent pushes a commit that was already recorded as checked
- **THEN** no check runs and the push goes ahead

#### Scenario: Nothing relevant pushed
- **WHEN** the agent pushes commits that change no Kotlin, Gradle, detekt or editorconfig file
- **THEN** no check runs

#### Scenario: Branch deletion or dry run
- **WHEN** the agent deletes a remote branch or runs a push with `--dry-run`
- **THEN** no check runs

#### Scenario: Other project's emulator is connected
- **WHEN** another project's emulator is running while the agent pushes
- **THEN** the instrumented tests and the device coverage floor run only on the VerbeClair emulator

### Requirement: Only the developer can run `/finalize`
The project SHALL provide a `/finalize` skill that runs detekt, the Konsist tests, the full build, the coverage floor
check, the Android instrumented tests on the project's own emulator, the coverage floor of the modules measured from
those tests, and the `/verify` review. The agent SHALL NOT be
able to invoke it; only the developer can. `/finalize` SHALL never use or modify an emulator of another project.

#### Scenario: Developer runs /finalize
- **WHEN** the developer types `/finalize`
- **THEN** every listed check runs and the result is either ready to push or a list of what failed

#### Scenario: Device coverage floor not met
- **WHEN** the instrumented tests pass and a module measured from them is below its coverage floor
- **THEN** no pass is recorded and the report names the module and the floor

#### Scenario: Agent tries to run /finalize
- **WHEN** the agent attempts to invoke `/finalize` on its own
- **THEN** the skill is not available to it

#### Scenario: Other project's emulator is connected
- **WHEN** another project's emulator is running while `/finalize` runs
- **THEN** the instrumented tests and the device coverage floor run only on the VerbeClair emulator
