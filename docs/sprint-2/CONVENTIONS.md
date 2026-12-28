# Test Conventions

How the Sprint 2 repository, service and API tests are written. To run them, see [Running the Tests](../../README.md#sprint-2-repository-service-and-api-tests) in the main README.

## Folders and class names

Everything is under `src/test/java/com/revature/planetarium/`:

| Package | Class name | What it tests |
|---|---|---|
| `repository` | `*DaoTest` | DAOs against a real SQLite file |
| `service` | `*ServiceTest` | Services with a mocked DAO |
| `api` | `*ApiTest` | HTTP endpoints of the running app |
| `testdata` | `TestDataFilesTest` | Only that the shared CSV files parse |

- Names end in `Test`, so Surefire finds them without extra setup.
- Planet and moon create tests have their own classes, apart from the read tests: `PlanetCreateDaoTest` covers `createPlanet`, and `PlanetDaoTest` covers `readPlanet` and `readPlanetsByOwner`.

## Base classes and seed data

- **`RepositoryTestBase`** points the app at `target/planetarium-test.db` and reloads `setup-reset.sql` before each test.
- **`ApiTestBase`** sets `baseURI` and stops with a clear message if the app isn't reachable. Before each test it calls `POST /reset` and logs in as Batman (`batmanSession`). Use `loginAndGetCookie(username, password)` for anyone else.

| User | Planet | Moon |
|---|---|---|
| Batman (id 1) | Earth (id 1) | Luna (id 1) |
| Superman (id 2) | Mars (id 2) | Titan (id 2) |

A moon's `ownerId` is its **planet** id, not a user id.

## Test structure

- Arrange / Act / Assert comments, and one objective per test.
- Method names follow `method_condition_expectedResult`.
- `@DisplayName` on each class and test. Parameterized tests also name each case.
- A header comment on each class: the ticket, plus what a reader needs to know (seed data, table constraints, order of checks).

`TestDataFilesTest` is a simple parse check, so it skips the Arrange / Act / Assert comments, `@DisplayName` and the naming pattern.

```java
@Test
@DisplayName("readPlanetsByOwner: owner 1 returns exactly one planet, Earth")
void readPlanetsByOwner_owner1_returnsEarthOnly() throws SQLException {
    // Arrange
    int ownerId = 1;

    // Act
    List<Planet> planets = planetDao.readPlanetsByOwner(ownerId);

    // Assert
    assertEquals(1, planets.size());
    assertEquals("Earth", planets.get(0).getPlanetName());
    assertEquals(1, planets.get(0).getOwnerId());
}
```

## Repository layer

Real SQLite, no Mockito. Each negative case breaks one rule, and the test checks that the `SQLException` message names the constraint:

```java
SQLException ex = assertThrows(SQLException.class, () -> planetDao.createPlanet(planet));

assertTrue(ex.getMessage().contains("name_length_check"),
        "Unexpected message: " + ex.getMessage());
```

## Service layer

The DAO is a `@Mock`, with `@ExtendWith(MockitoExtension.class)`. Stubs are strict, so stub only the DAO calls the test reaches. For invalid input, check the message and that nothing was created:

```java
PlanetFail ex = assertThrows(PlanetFail.class, () -> planetService.createPlanet(OWNER_ID, planet));

assertEquals(INVALID_NAME, ex.getMessage());
verify(planetDao, never()).createPlanet(any());
```

`lenient()` is only for a stub that is reached because of a defect. The one use is the planet id test in `MoonCreateServiceTest`.

## API layer

Rest Assured `given()` / `when()` / `then()` against the app on port 8080, started with `--environment test`. Send the session as the `JSESSIONID` cookie, and check the status plus the body where there is one:

```java
given()
    .cookie(SESSION_COOKIE, batmanSession)
    .contentType(ContentType.JSON)
    .body(planet)
.when()
    .post(CREATE_PATH, BATMAN_ID)
.then()
    .statusCode(400)
    .body(equalTo(INVALID_OWNER));
```

## Test data

Shared inputs are CSV files in `src/test/resources/test-data`, with the columns `value,valid,reason`. The editing rules are in [its README](../../src/test/resources/test-data/README.md). The `reason` goes in the test name, and `emptyValue = ""` keeps the empty-string rows:

```java
@ParameterizedTest(name = "{2}: \"{0}\" valid={1}")
@CsvFileSource(resources = "/test-data/planet-names.csv", numLinesToSkip = 1, emptyValue = "")
```

## Known defects

A test that catches a real defect stays failing. Don't use `@Disabled` or change the expected result. Mark it with an "Expected defect" comment. API tests also put the Jira key in the comment and the `@DisplayName`:

```java
@DisplayName("KAN-94: POST with no planetName field returns 400 Invalid planet name")
void createPlanet_missingName_returns400() {
    // Expected defect KAN-94: the missing name is not handled as "Invalid planet name".
```

Service tests describe the defect without its key. Every failing test has a Jira bug and a row in the RTM's "Sprint 2 Matrix" tab, which lists the keys.

## Git

- Branches are named `FeatureName-INITIALS`, as in the [README](../../README.md#branch-naming-convention). For example: `CreateApiTests-LF`.
- Start commit messages with the ticket key: `KAN-80: Add PlanetCreateServiceTest for createPlanet`.
- One pull request per ticket. Changes go into `main` through a pull request, never by committing to it directly.
