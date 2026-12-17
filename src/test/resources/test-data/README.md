# Shared CSV test data

Input data for parameterized JUnit tests (`@ParameterizedTest` + `@CsvFileSource`).
The values reuse the Sprint 1 Examples tables in `features/OpenAccount.feature` and
`features/AddCelestialBodies.feature` and add rows for boundaries and single-rule
failures. Each `valid` flag follows the SRS rules in the RTM and the checks in
`UserServiceImp`, `PlanetServiceImp`, `MoonServiceImp` and `setup-reset.sql`.

## Format

Every file has the same three columns and a header row:

| Column   | Type      | Meaning                                                              |
|----------|-----------|----------------------------------------------------------------------|
| `value`  | `String`  | The input to try                                                     |
| `valid`  | `boolean` | `true` if the app should accept it, `false` if it should refuse it   |
| `reason` | `String`  | Short label used as the test display name, usually starting with the requirement ID |

Rules for editing:

- No spaces after commas.
- One case per row.
- Empty input is written as `""`. Tests **must** set `emptyValue = ""`, or JUnit will not pass `""` into the test as an empty string.
- Quote any value that contains a space or a comma, e.g. `"Nova 7"`, `"Nova,7"`.
- Never start a row with `#`: JUnit treats that line as a comment and skips it.
- Each value should break only one rule, so the `reason` is the only cause of the result.

## Files

| File               | Field         | Requirements covered |
|--------------------|---------------|----------------------|
| `usernames.csv`    | Username      | UOR1 (seed usernames Batman/Superman already taken), UOR2 (5-30 chars), UOR4 (starts with a letter), UOR6 (letters, digits, `_`, `-` only), SR1 (blank field) |
| `passwords.csv`    | Password      | UOR3 (5-30 chars), UOR5 (starts with a letter), UOR7 (lowercase + uppercase + digit), UOR8 (only `_` and `-` as special chars), SR1 (blank field) |
| `planet-names.csv` | Planet name   | POR1 (1-30 chars), POR2 (letters, digits, space, `_`, `-`), POR3 / A1 / A2 (reserved seed names Earth and Mars) |
| `moon-names.csv`   | Moon name     | MOR1 (1-30 chars), MOR2 (letters, digits, space, `_`, `-`), MOR3 / A1 / A2 (reserved seed names Luna and Titan) |

### What each file assumes

- **Pair each value with a valid value for the other fields.** In `usernames.csv`, use a valid
  password such as `Pass_w0rd`. In `passwords.csv`, use a username that is valid and not taken,
  such as `Username`.
- **State-dependent rows** (`UOR1 taken by seed user`, `reserved seed name`) are only `false`
  against a freshly reset database (`setup-reset.sql`). Unit tests with a mocked DAO must
  stub the lookup to return the existing user, planet or moon for those values.
- **Case variants** (`earth`, `EARTH`, `luna`, ...) are `valid=true`. The SRS does not say
  that names are case-insensitive. The service compares names with `String.equals` /
  `WHERE name = ?`, and the SQLite `UNIQUE` column uses the case-sensitive BINARY
  collation. If the team decides seed names should be reserved regardless of case, flip
  these rows to `false`.
- **Uniqueness between users at runtime** (UOR1, POR3, MOR3, A1: create a name, then try it
  again) depends on test order, so it is not in a static CSV. Keep it in scenario tests.

## Example

```java
@ParameterizedTest(name = "{2}: \"{0}\" valid={1}")
@CsvFileSource(resources = "/test-data/planet-names.csv", numLinesToSkip = 1, emptyValue = "")
void example(String value, boolean valid, String reason) {
    // arrange a Planet named `value` with otherwise valid details, call the service,
    // then assert it is accepted when `valid` is true and refused when it is false
}
```

`TestDataFilesTest` (`com.revature.planetarium.testdata`) checks that every file parses. It
does not test the app.
