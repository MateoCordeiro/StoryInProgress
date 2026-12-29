# Sprint 2 Defect Report

**Project:** Planetarium (Team StoryInProgress)
**Sprint:** 2 – Integration & Unit Testing (Jira epic KAN-66)
**Report date:** 2026-12-29
**Source run:** combined suite (`mvn clean test -Dmaven.test.failure.ignore=true surefire-report:report-only`), app started with `--environment test`

Every defect below is a Jira **Bug** in project KAN. Each Jira ticket holds the full report: severity, priority, the SRS requirement it breaks, the test that found it, steps to reproduce, expected vs. actual results, root cause and environment.

## Summary

| | Tests | Passed | Failed | Errors |
|---|---|---|---|---|
| Sprint 2 app tests (repository, service, API) | 332 | 300 | 32 | 0 |
| Sprint 2 CSV test-data checks (`TestDataFilesTest`) | 77 | 77 | 0 | 0 |
| Sprint 1 Cucumber / Selenium (`TestRunner`) | 85 | 79 | 6 | 0 |
| **Combined suite** | **494** | **456** | **38** | **0** |

- **10 new defects** were logged in Sprint 2: 5 High, 3 Medium, 2 Low.
- New Sprint 2 evidence was added to 5 Sprint 1 defects (KAN-61 to KAN-65).
- Every failing test names its Jira key in its `@DisplayName` or comment. Failing tests are left failing on purpose; none are disabled.

## Sprint 2 defects

| Key | Summary | Severity | Priority | Requirement | Layer(s) found |
|---|---|---|---|---|---|
| KAN-96 | `MoonService.createMoon` never validates the planet id ("Invalid planet identifier" is never thrown) | High | High | MOR, SR2 | Service, API |
| KAN-100 | Create moon ignores the planet id in the URL and uses the body's `ownerId` | High | High | MOR, SR2 | API |
| KAN-103 | `DELETE /planetarium/user/{ownerId}/planet/{name}` lets a user delete another user's planet | High | High | SR2 | API |
| KAN-93 | `PlanetService.createPlanet` crashes (`ArrayIndexOutOfBoundsException`) on truncated or empty image data | High | Medium | POR (images) | Service, API (500) |
| KAN-97 | `MoonService.createMoon` crashes (`ArrayIndexOutOfBoundsException`) on truncated or empty image data | High | Medium | MOR (images) | Service, API (500) |
| KAN-94 | `PlanetService.createPlanet` throws `NullPointerException` for a null planet name | Medium | Medium | POR (name length) | Service, API (500) |
| KAN-98 | `MoonService.createMoon` throws `NullPointerException` for a null moon name | Medium | Medium | MOR (name length) | Service, API (500) |
| KAN-92 | `UserService.createUser` accepts a password that starts with a digit | Medium | Low | UOR (start with a letter) | Service |
| KAN-95 | `PlanetService.createPlanet` maps database errors to messages not defined in the spec | Low | Low | POR | Service |
| KAN-99 | `MoonService.createMoon` maps database errors to messages not defined in the spec | Low | Low | MOR | Service, API |

### Highlights

**Ownership is not enforced below the UI (KAN-96, KAN-100, KAN-103).**
The controllers trust ids sent in the URL or request body instead of the logged-in session. As Batman, the API lets you add a moon to Superman's planet Mars, attach a moon to Mars by posting to Earth's URL, and delete Mars outright (its moon Titan goes with it). The UI hides this because it always sends the logged-in user's own id, so only API-level tests could catch it. KAN-96 is the service-level root cause of Sprint 1's KAN-64.

**Bad input crashes the server (KAN-93, KAN-94, KAN-97, KAN-98).**
A missing name or an image shorter than its file header throws an unhandled Java exception in the service layer. The API returns `500 Server Error` instead of `400` with "Invalid planet/moon name" or "Invalid file type".

**Validation gaps and wrong messages (KAN-92, KAN-95, KAN-99).**
The service does not check that a password starts with a letter (the database still blocks it), and database constraint errors are turned into messages the spec does not define, such as "character length fail" instead of "Invalid planet name".

## Sprint 1 defects with new Sprint 2 evidence

| Key | Summary | Sprint 2 evidence |
|---|---|---|
| KAN-61 | A logged-in user can view another user's planets and moons by changing the user id | `RetrievalApiTest`: Batman's session gets 200 with Superman's data |
| KAN-62 | PNG images are rejected when creating planets and moons | Service and API tests **accept** PNG, so the defect is in the front end |
| KAN-63 | A user can delete another user's moon | `MoonDeleteApiTest`: Batman deletes Titan and gets 204 |
| KAN-64 | Planets and moons can be created in another user's account | `PlanetCreateApiTest` / `MoonCreateApiTest`: 201; root cause KAN-96 |
| KAN-65 | Login as a null user | `AuthenticationApiTest`: the home page loads with no user identity (200) |

## Failing tests mapped to defects

### Sprint 2 (32 failures)

| Test class | Failing test(s) | Count | Defect |
|---|---|---|---|
| `UserServiceTest` | `createUser_passwordStartsWithDigit_throwsInvalidPassword` | 1 | KAN-92 |
| `PlanetCreateServiceTest` | `createPlanet_truncatedImage_throwsInvalidFileType` [1–3] | 3 | KAN-93 |
| `PlanetCreateServiceTest` | `createPlanet_nullName_throwsInvalidName` | 1 | KAN-94 |
| `PlanetCreateServiceTest` | `createPlanet_daoConstraintError_mapsToPlanetFail` [1–4] | 4 | KAN-95 |
| `MoonCreateServiceTest` | `createMoon_invalidPlanetId_throwsInvalidPlanet` [1–2] | 2 | KAN-96 |
| `MoonCreateServiceTest` | `createMoon_truncatedImage_throwsInvalidFileType` [1–3] | 3 | KAN-97 |
| `MoonCreateServiceTest` | `createMoon_nullName_throwsInvalidName` | 1 | KAN-98 |
| `MoonCreateServiceTest` | `createMoon_daoConstraintError_mapsToMoonFail` [1–4] | 4 | KAN-99 |
| `RetrievalApiTest` | `getPlanets_otherUser_isRefused`, `getMoons_otherUser_isRefused` | 2 | KAN-61 |
| `PlanetCreateApiTest` | `createPlanet_otherUser_isRefused` | 1 | KAN-64 |
| `PlanetCreateApiTest` | `createPlanet_truncatedImage_returns400` | 1 | KAN-93 |
| `PlanetCreateApiTest` | `createPlanet_missingName_returns400` | 1 | KAN-94 |
| `MoonCreateApiTest` | `createMoon_otherUsersPlanet_isRefused` | 1 | KAN-64, KAN-96 |
| `MoonCreateApiTest` | `createMoon_nonexistentPlanet_returns400` | 1 | KAN-96, KAN-99 |
| `MoonCreateApiTest` | `createMoon_planetMismatch_returns400` | 1 | KAN-100 |
| `MoonCreateApiTest` | `createMoon_truncatedImage_returns400` | 1 | KAN-97 |
| `MoonCreateApiTest` | `createMoon_missingName_returns400` | 1 | KAN-98 |
| `AuthenticationApiTest` | `authentication_missingUserIdentity_doesNotDisplayNullUser` | 1 | KAN-65 |
| `MoonDeleteApiTest` | `deleteMoon_otherPersonsMoon` | 1 | KAN-63 |
| `PlanetDeleteApiTest` | `deletePlanet_otherUserViaUrl_isRefused` | 1 | KAN-103 |

### Sprint 1 Cucumber (6 failures)

| Scenario | Count | Defect |
|---|---|---|
| Save a planet / moon with a PNG image | 2 | KAN-62 |
| Unable to delete another person's moon (Titan) | 1 | KAN-63 |
| User must log in again after closing the browser | 1 | Sprint 1 session defect (see Jira) |
| Reject a planet / moon with a GIF image (no "Invalid file type" alert) | 2 | **Not yet logged** |

## Open items

- **GIF alert:** uploading a GIF is rejected, but no "Invalid file type" alert is shown. Two Cucumber scenarios fail on this, and it does not have a Jira ticket yet.
- **KAN-101:** not a defect. The test tried to delete a moon named "Moon", which does not exist, so 400 is the correct response. The test now uses Luna and passes. Close as "not a bug".
- **KAN-102:** duplicate of KAN-63 (deleting another user's moon). Link it as a duplicate of KAN-63.

## Severity and priority scale

| Severity | Meaning |
|---|---|
| High | Breaks security (SR2) or crashes the server |
| Medium | Wrong behavior with a workaround, or an unhandled error on bad input |
| Low | Wrong message or a gap another layer already covers |

Priority reflects how soon the team recommends fixing it: High = before release, Medium = next sprint, Low = when convenient.
