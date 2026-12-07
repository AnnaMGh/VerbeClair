## MODIFIED Requirements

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
