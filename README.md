# StoryInProgress

## Description

Automated and manual test suite for the **Planetarium** web app, built by team StoryInProgress for Revature SDET Project 1 (cohort 2497, Sprint 1).

| | |
|---|---|
| **RTM (live)** | [StoryInProgress RTM Google Sheet](https://docs.google.com/spreadsheets/d/1A3d8I7hInF4GlkajFPbR1SQylui9HUTxdpojQz2HAfw/edit?usp=sharing): user stories, requirements, story-to-requirement map, test data |
| **Jira (live)** | Project **StoryInProgress** (key `KAN`) on `lewifig.atlassian.net`: epics, stories, subtasks and defect reports |
| **Jira snapshot** | [JIRA_SNAPSHOT.md](docs/sprint-1/JIRA_SNAPSHOT.md): a dated copy of the board, with every story's status and every defect report in full. The date is at the top of the file. The live board is the real copy. |
| **UAT report** | [UAT_Report.md](docs/sprint-1/UAT_Report.md) |
| **Saved system test report** | [cucumber-report.html](cucumber-report.html) |

## About

The Planetarium lets astronomers save the planets and moons they discover. We act as the testers brought in for quality control. The Sprint 1 goal: build a test suite that finds defects and gives feedback on the user experience.

The suite covers five user stories, each with a happy path and sad paths for its security and business requirements (from the trainer's Software Requirement Specifications):

| Story | As a user I want to... | Owner | Feature file |
|---|---|---|---|
| US1 | open an account | Mateo Cordeiro | `OpenAccount.feature` |
| US2 | securely access my account | David Vidic | `LoginRequirements.feature` |
| US3 | see my planets and moons | Lewis Figueroa | `ViewCelestialBodies.feature` |
| US4 | add new planets and moons | Sathvik Potlapalli | `AddCelestialBodies.feature` |
| US5 | remove planets and moons | David Payare | `DeleteCelestialBodies.feature` |

Requirement IDs (`SR1`–`SR3`, `UOR1`–`UOR8`, `POR1`–`POR7`, `MOR1`–`MOR8`) match the RTM. US1 scenarios are tagged with their story, RTM IDs and Jira keys, and US4 scenarios with their story and Jira keys.

The security checks that can only be done at the API level (SR1 server responses, SR2 access to another user's data by ID) were done by hand. Defects they found are reported in Jira.

## Tech Stack

- **Language:** Java 21
- **Build:** Maven
- **Test frameworks:** Cucumber 8.1.0 (Gherkin feature files, on the JUnit Platform), JUnit 6.1.3
- **Browser automation:** Selenium 4.54.0 with ChromeDriver, using the Page Object Model
- **App (src/main):** Javalin 6.1.3, SQLite JDBC 3.45.2.0, Jackson databind 2.13.4, SLF4J Simple 2.0.10
- **Tools:** Jira (board and defect reports), Google Sheets (RTM), GitHub (pull requests), IntelliJ IDEA

## Project Structure

```
src/main/java/                 Planetarium app source, copied from the trainer's Project 2
src/main/resources/            app pages and images, copied from the trainer's Project 2
src/test/java/com/revature/
  TestRunner.java          one runner for the whole suite; starts and quits Chrome
  pom/                     page objects: LoginPage, RegistrationPage, HomePage
  steps/                   step definitions, one file per feature, plus CommonSteps
src/test/resources/
  features/                one .feature file per user story
  images/                  sample.jpg, sample.png, sample.gif for the image upload tests
docs/sprint-1/
  UAT_Report.md            user acceptance testing scores and write-ups
  JIRA_SNAPSHOT.md         dated copy of the Jira board and defect reports
docs/sprint-2/             Sprint 2 documents (placeholder)
StoryInProgress-RTM.xlsx   old RTM snapshot (2026-11-17). Use the Google Sheet instead.
```

## Running the Tests

### 1. Start the Planetarium

The app is `Planetarium-1.0.jar` in the trainer's repo, under `Projects/Project 1/`. It needs three settings, as environment variables or flags:

| Setting | Flag | Value |
|---|---|---|
| `DATABASE_URL` | `--database-url` | JDBC URL of a SQLite file, e.g. `jdbc:sqlite:planetarium.db` |
| `PLANETARIUM_URL` | `--planetarium-url` | `localhost:8080` |
| `ENVIRONMENT` | `--environment` | `test` (turns on the `/reset` route the tests use) |

```
java -jar path/to/Planetarium-1.0.jar --database-url "jdbc:sqlite:planetarium.db" --planetarium-url localhost:8080 --environment test
```

- **Start it from a folder outside this repo.** The database file is created in the folder you start from, and `planetarium.db` isn't in `.gitignore`.
- If the database file is new, build the tables and seed data with `curl -X POST http://localhost:8080/reset` (in PowerShell, type `curl.exe`). The tests also reset it before each scenario.
- Seed users: `Batman` / `Iamthenight1939` (Earth, Luna) and `Superman` / `Iamop1938` (Mars, Titan).

### 2. Run the suite

With the app running on port 8080 and Chrome installed:

- **IntelliJ:** run `TestRunner`.
- **Command line:** `mvn test` from the repo root.

The run opens Chrome and takes about two minutes.

### 3. Read the results

Every run writes:

- `cucumber-report.html`, for people to read
- `reports/cucumber-report.xml`, JUnit XML for combining with future results

`reports/` is in `.gitignore`. To share a run, copy the report out of `reports/`.

### Sprint 2: Repository, service and API tests

These are JUnit tests and don't need Chrome. Run them from the repo root:

| Layer | Command | Needs the app? | Expected result |
|---|---|---|---|
| Repository | `mvn test -Dtest='*DaoTest'` | No | 74 pass |
| Service | `mvn test -Dtest='*ServiceTest'` | No | 69 pass, 19 fail on purpose |
| API | `mvn test -Dtest='*ApiTest'` | Yes, on port 8080 with `--environment test` (see step 1) | 100 pass, 10 fail on purpose |
| All three layers | `mvn test -Dtest='*DaoTest,*ServiceTest,*ApiTest'` | Yes, for the API tests | 243 pass, 29 fail on purpose |

- A plain `mvn test` also runs `TestRunner` (Cucumber), which needs Chrome, and `TestDataFilesTest`, which checks that the shared CSV files parse.
- The failing tests are known defects. The "Sprint 2 Matrix" tab of the RTM lists them with their Jira keys.

To run all three layers and build the HTML report, even when tests fail:

```
mvn test -Dtest='*DaoTest,*ServiceTest,*ApiTest' -Dmaven.test.failure.ignore=true surefire-report:report-only
```

The run writes:

- `target/reports/surefire.html`, for people to read. To share it, copy the whole `target/reports/` folder, which holds its styling.
- `target/surefire-reports/TEST-*.xml`, one JUnit XML file per test class

The HTML report covers every XML file in `target/surefire-reports/`, including ones left from earlier runs. For a report of only the current run, use `mvn clean test ...` instead of `mvn test ...`.

## Test Results (2026-12-07)

Full suite on `main` (after PR #11): **84 tests, 79 pass, 5 fail.** The HTML and XML reports agree.

| Story | Tests | Pass | UAT score |
|---|---|---|---|
| US1 | 31 | 31 | 3 |
| US2 | 8 | 8 | 3 |
| US3 | 3 | 3 | 3 |
| US4 | 31 | 27 | not scored yet |
| US5 | 11 | 10 | not scored yet |

The Planetarium has intentional defects, so some failures are the result we want. A test that catches a real defect stays failing and gets a defect report in Jira.

| Failing test | Why it fails | Defect report |
|---|---|---|
| US4 PNG image, planet and moon | Real defect (POR7, MOR8): the page silently refuses PNG images | KAN-62 |
| US5 delete another user's moon (Titan) | Real defect (SR2): logged in as Batman, deleting Superman's moon Titan works, and Titan is gone from Superman's account | To be filed |
| US4 GIF image, planet and moon | The GIF is refused correctly, but the page shows no message, and the test expects one | Team decision pending |

Defects found by manual security testing are in Jira too (for example KAN-61, SR2: reading another user's planets and moons through the API). Every defect report, with its security write-up, is copied into [JIRA_SNAPSHOT.md](docs/sprint-1/JIRA_SNAPSHOT.md).

## Sprint 2

The Planetarium app source now lives in `src/main`, copied unchanged from the trainer's Project 2. The repository, service and API tests run against it; see [Running the Tests](#sprint-2-repository-service-and-api-tests).

## Branch Naming Convention

Every piece of work gets its own branch, named:

```
FeatureName-INITIALS
```

For example: `TurnOffLight-MPC`

- **Feature name:** `PascalCase`, describing what the branch does (`TurnOffLight`, `FixLoginCrash`).
- **Initials:** the author's initials in uppercase, as listed in the Contributors table.
- **Separator:** a single hyphen between the two.
- **One feature per branch.** Changes go into `main` through a pull request, not by committing to it directly.

## Contributors

| Name | GitHub | Initials | Role |
| ---- | ------ | -------- | ---- |
| David Payare | [GitHub](https://github.com/dap210003)  | DP | Tester, US5 |
| David Vidic | [GitHub](https://github.com/David-G-Vidic)  | DV | Tester, US2 |
| Lewis Figueroa | [GitHub](https://github.com/l3wls) | LF | Tester, US3; Jira site |
| Mateo Cordeiro | [GitHub](https://github.com/MateoCordeiro) | MC | Tester, US1; repo owner |
| Sathvik Potlapalli | [GitHub](https://github.com/Sathvik1500) | SP | Tester, US4 |

## Acknowledgments

- Trainer Eric Suminski, for the Planetarium app, its requirements and the project instructions.
- [Cucumber](https://cucumber.io/), [Selenium](https://www.selenium.dev/) and [JUnit](https://junit.org/).
