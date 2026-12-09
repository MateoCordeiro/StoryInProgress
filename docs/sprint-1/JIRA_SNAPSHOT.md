# Jira snapshot

**Taken 2026-12-08 at 11:20 AM** (Jira export generated Tue Dec 08 17:20:14 UTC 2026).

A copy of the StoryInProgress Jira board (project key `KAN`) on that date, made from a Jira export of all issues. The live board is the real copy: anything changed after this date isn't here.

52 issues: 3 epics, 5 stories, 39 subtasks and 5 bugs (defect reports).

## Contents

- [Epics](#epics)
- [User stories](#user-stories)
- [Subtasks by story](#subtasks-by-story)
- [Defect reports](#defect-reports)

## Epics

| Key | Epic | Status | Assignee | Stories |
|---|---|---|---|---|
| KAN-8 | User Account Info -Epic1 | To Do | David Vidic | US1 (KAN-36), US2 (KAN-2) |
| KAN-9 | Planet and Moon Operations -Epic 2 | To Do | Unassigned | US3 (KAN-3), US4 (KAN-5), US5 (KAN-6) |
| KAN-39 | Documentation | To Do | Unassigned | none |

## User stories

| Story | Key | Summary | Assignee | Status | Resolved | Subtasks |
|---|---|---|---|---|---|---|
| US1 | KAN-36 | As a new user, I want to open an account with the Planetarium so I can save my celestial findings | mateo cordeiro | Done | 2026-12-05 7:48 PM | 7 of 7 Done |
| US2 | KAN-2 | As a user, I want to securely access my account so I can interact with the Planetarium in a secure environment. | David Vidic | Done | 2026-12-05 12:27 AM | 7 of 7 Done |
| US3 | KAN-3 | As a user, I want to see the planets and moons I’ve added to the Planetarium so I can track my findings. | Lewis Figueroa | Done | 2026-12-03 9:06 AM | 7 of 7 Done |
| US4 | KAN-5 | As a user, I want to add new planets and moons to the Planetarium so I can update my findings. | Sathvik Rao Potlapalli | Done | 2026-12-07 11:26 AM | 0 of 15 Done |
| US5 | KAN-6 | As a user, I want to remove planets and moons from the Planetarium so I can correct my findings. | David Alejandro Payare | Done | 2026-12-07 11:26 AM | 3 of 3 Done |

## Subtasks by story

### US1 (KAN-36), mateo cordeiro

| Key | Summary | Priority | Status |
|---|---|---|---|
| KAN-40 | [UOR2]-Username length | Medium | Done |
| KAN-41 | [UOR4, UOR6]-Username format | High | Done |
| KAN-42 | [UOR1]-Username uniqueness | Highest | Done |
| KAN-43 | [UOR3]-Password length | Medium | Done |
| KAN-44 | [UOR5, UOR7, UOR8]-Password composition | Highest | Done |
| KAN-45 | [SR1]-Password never in plain text | High | Done |
| KAN-46 | [SR1]-Blank fields | Medium | Done |

### US2 (KAN-2), David Vidic

| Key | Summary | Priority | Status |
|---|---|---|---|
| KAN-14 | SR1-Passwords should never be visible in plain text | Medium | Done |
| KAN-17 | SR2- Users should only be able to interact with resources they have added to the Planetarium | Medium | Done |
| KAN-18 | SR3-Only logged in Users should be able to access the Planetarium home page | Medium | Done |
| KAN-19 | UOR2-Usernames should be between 5-30 characters | Medium | Done |
| KAN-20 | UOR3-Passwords should be between 5-30 characters | Medium | Done |
| KAN-21 | UOR6-Usernames should support lower case, upper case, numeric characters, underscores, and dashes | Medium | Done |
| KAN-25 | UOR7-Passwords should contain a lower case, upper case, and numeric character | Medium | Done |

### US3 (KAN-3), Lewis Figueroa

| Key | Summary | Priority | Status |
|---|---|---|---|
| KAN-30 | US3 – Prepare test data for viewing planets and moons | Medium | Done |
| KAN-31 | US3 – Write happy path scenarios for viewing own planets and moons | Medium | Done |
| KAN-33 | US3 – Write sad path scenarios for restricted planet and moon access | Medium | Done |
| KAN-34 | US3 – Implement step definitions for viewing scenarios | Medium | Done |
| KAN-35 | US3 – Perform manual security testing for planet and moon access | Highest | Done |
| KAN-37 | US3 – Execute viewing tests and record results | Medium | Done |
| KAN-38 | US3 – Create defect reports and UAT notes for viewing | Medium | Done |

### US4 (KAN-5), Sathvik Rao Potlapalli

| Key | Summary | Priority | Status |
|---|---|---|---|
| KAN-29 | Users should only be able to make planet with names between 1-30 characters | Medium | In Review |
| KAN-47 | Planet names should support lower case, upper case, numeric characters, white space, underscores, and dashes | Medium | In Review |
| KAN-48 | Planets should have unique names | Medium | In Review |
| KAN-49 | Planets should be “owned” by the user that added it to the Planetarium | Medium | In Review |
| KAN-50 | Planets should allow adding an associated image | Medium | In Progress |
| KAN-51 | Planet images should not be required for the data to be added to the database | Medium | In Progress |
| KAN-52 | JPEG & PNG should be supported for planet images | Medium | In Progress |
| KAN-53 | Moon names should be between 1-30 characters | Medium | In Review |
| KAN-54 | Moon names should support lower case, upper case, numeric characters, white space, underscores, and dashes | Medium | In Review |
| KAN-55 | Moons should have unique names | Medium | In Progress |
| KAN-56 | Moons should be “owned” by the Planet the User adding the moon associated it with | Medium | In Review |
| KAN-57 | Moons should be deleted if their "owner" planet is deleted from the database | Medium | In Progress |
| KAN-58 | Moons should allow adding an associated image | Medium | In Progress |
| KAN-59 | Moon images should not be required for the data to be added to the database | Medium | In Review |
| KAN-60 | JPEG & PNG should be supported for moon images | Medium | In Progress |

### US5 (KAN-6), David Alejandro Payare

| Key | Summary | Priority | Status |
|---|---|---|---|
| KAN-13 | Users should only be able to interact with resources they have added to the Planetarium | Medium | Done |
| KAN-15 | Only logged in Users should be able to access the Planetarium home page | High | Done |
| KAN-16 | Moons should be deleted if their "owner" planet is deleted from the database | Highest | Done |

## Defect reports

| Key | Defect | Assignee | Reporter | Created | Status |
|---|---|---|---|---|---|
| [KAN-61](#kan-61) | Logged-in user can view another user's planets and moons by changing the user ID in the API request | Lewis Figueroa | Lewis Figueroa | 2026-11-24 | To Do |
| [KAN-62](#kan-62) | PNG images are rejected when creating planets and moons | Sathvik Rao Potlapalli | Sathvik Rao Potlapalli | 2026-12-05 | To Do |
| [KAN-63](#kan-63) | delete another user's moon | David Alejandro Payare | mateo cordeiro | 2026-12-07 | To Do |
| [KAN-64](#kan-64) | Create planets and moons in another user's account | Sathvik Rao Potlapalli | mateo cordeiro | 2026-12-07 | To Do |
| [KAN-65](#kan-65) | Login as Null user | David Vidic | David Vidic | 2026-12-07 | To Do |

Each report below is copied in full from Jira's description field.

### KAN-61

**Logged-in user can view another user's planets and moons by changing the user ID in the API request**

| Field | Value |
|---|---|
| Status | To Do (Unresolved) |
| Jira priority | Medium |
| Assignee | Lewis Figueroa |
| Reporter | Lewis Figueroa |
| Created | 2026-11-24 7:43 PM |
| Last updated | 2026-12-07 11:23 AM |
| Linked issues | KAN-35 |

**Requirement:** SR2 – Users should only be able to interact with resources they have added to the Planetarium

**User Story:** US3 – As a user I want to see my planets and moons added to the Planetarium so I can track my findings

**Severity:** High (exposes other users' data)

**Environment:** Planetarium-1.0.jar, localhost:8080, test environment, database reset before testing

**Security write-up:** The feature tested was retrieval of planet and moon data by user ID. While logged in as Batman (user 1), GET requests were sent to `/planetarium/user/2/planet` and `/planetarium/user/2/moon`, which belong to Superman (user 2). Both returned 200 OK with Superman's data (planet Mars, moon Titan). The server does not check that the requested user ID matches the logged-in user.

**Steps to reproduce:**
1. `POST /reset`
2. Log in as Batman / Iamthenight1939
3. `GET /planetarium/user/2/planet` with Batman's session
4. `GET /planetarium/user/2/moon` with Batman's session

**Expected:** Both requests are refused (401 or 403), and no user 2 data is returned.

**Actual:** Both return 200 OK with Superman's planet "Mars" and moon "Titan".

**Notes:** Not visible through normal UI use, because the home page only requests the logged-in user's ID. It's exposed by changing the ID in the URL.

### KAN-62

**PNG images are rejected when creating planets and moons**

| Field | Value |
|---|---|
| Status | To Do (Unresolved) |
| Jira priority | Medium |
| Assignee | Sathvik Rao Potlapalli |
| Reporter | Sathvik Rao Potlapalli |
| Created | 2026-12-05 8:26 PM |
| Last updated | 2026-12-07 8:36 AM |
| Linked issues | KAN-50, KAN-52, KAN-58, KAN-60, KAN-5 |

Requirements: POR7, MOR8 (JPEG and PNG should be supported for planet/moon images)

User Story: US4: As a user, I want to add new planets and moons to the Planetarium so I can update my findings

Severity: Medium (image feature is half broken, but planets and moons can still be created with JPEG or no image)

Steps to Reproduce:
1. Log in as Batman/iamthenight1939
2. Select “Planet”, enter a valid name, and attach a .png image
3. Click Submit

Expected: The planet is created with its image and appears in the table.

Actual: Nothing happens. The planet isn’t created, and no alert is shown. The browser console shows “Invalid file type must be an image.” The same thing happens with moons.

### KAN-63

**delete another user's moon**

| Field | Value |
|---|---|
| Status | To Do (Unresolved) |
| Jira priority | Medium |
| Assignee | David Alejandro Payare |
| Reporter | mateo cordeiro |
| Created | 2026-12-07 9:20 AM |
| Last updated | 2026-12-07 4:00 PM |
| Linked issues | none |

**Requirement**: SR2: Users should only be able to interact with resources they have added to the Planetarium User Story: US5: As a user I want to remove planets and moons from the Planetarium so I can correct my findings Severity: High (another user's data is permanently deleted, with no undo, through the normal page)

**Security** write-up: The feature tested was deleting moons. While logged in as Batman (user 1), the delete form on the home page was used with type "Moon" and name "Titan", a moon that belongs to Superman (user 2). The same request was also sent straight to the API: DELETE /planetarium/moon/Titan with Batman's session cookie. Both times the server answered 204 No Content and deleted Titan from Superman's account. The moon delete URL contains only the moon's name, and the server doesn't check that the moon's planet belongs to the logged-in user. By contrast, deleting Superman's planet Mars the same way is refused (400 Invalid planet name), because the planet delete URL includes the logged-in user's ID.

**Steps to reproduce:**

POST /reset

Log in as Batman / Iamthenight1939. The table shows Earth and Luna only.

In the delete section, choose "Moon", type Titan, click Delete.

Log out, then log in as Superman / Iamop1938.

**Expected**: The delete is refused with the alert "Invalid moon name" (as it is for Superman's planet Mars), and Titan is still in Superman's table. Actual: No alert. The server returns 204 and Batman's table reloads. Titan is gone from Superman's account.

**Severity:**5(Violates Security Requirement 2 and can allow actors to delete information from table without proper authorization)

**Priority:5**(Directly impacts functionality of the Planetarium application by allowing unauthorized deletions)

**Notes**: Unlike KAN-61, this needs no URL editing: any logged-in user can do it from the home page by guessing a moon's name. Moon names are unique across all users (assumption A1), so one name always points at one moon.

### KAN-64

**Create planets and moons in another user's account**

| Field | Value |
|---|---|
| Status | To Do (Unresolved) |
| Jira priority | Medium |
| Assignee | Sathvik Rao Potlapalli |
| Reporter | mateo cordeiro |
| Created | 2026-12-07 9:27 AM |
| Last updated | 2026-12-07 4:00 PM |
| Linked issues | none |

Requirements: SR2: Users should only be able to interact with resources they have added. POR4: Planets should be "owned" by the user that added it to the Planetarium. MOR4: Moons should be "owned" by the Planet the User adding the moon associated it with. User Story: US4: As a user I want to add new planets and moons to the Planetarium so I can update my findings Severity: High (any logged-in user can write data into another user's account)

Security write-up: The feature tested was creating planets and moons. While logged in as Batman (user 1), create requests were sent straight to the API using Superman's IDs. POST /planetarium/user/2/planet with "ownerId": 2 in the body returned 201 Created, and the planet was added to Superman's account. POST /planetarium/planet/1/moon with "ownerId": 2 (Superman's planet Mars) returned 201, and the moon was added orbiting Mars; /planetarium/planet/2/moon gave the same result. The server only checks that the planet body's ownerId matches the user ID in the URL. It never compares either one with the logged-in session. For moons, the number in the URL is ignored, and nothing checks that the chosen planet belongs to the logged-in user. Requests that mix IDs (URL user 1 with ownerId 2, or URL user 2 with ownerId 1) are refused with 400 Invalid owner identifier.

Steps to reproduce:

POST /reset

POST /login as Batman / Iamthenight1939 and keep the session cookie.

POST /planetarium/user/2/planet with body {"planetName": "&lt;any new valid name&gt;", "ownerId": 2}

POST /planetarium/planet/1/moon with body {"moonName": "&lt;any new valid name&gt;", "ownerId": 2}

Log in as Superman / Iamop1938 and open the home page.

Expected: Steps 3 and 4 are refused (401 or 403), and nothing is added to Superman's account. Actual: Both return 201 Created. Superman's account shows a planet he never added, and a moon he never added orbiting Mars.

Notes: The home page itself blocks both cases: planets always use the logged-in user's ID from sessionStorage, and a moon's planet ID must be in the user's own table. So it's only reachable through the API, which is where the Test Plan says SR2 is verified ("verified at the API level by resource ID"). This report covers two related defects (planet and moon). Split it in two if the team wants one report per requirement.

### KAN-65

**Login as Null user**

| Field | Value |
|---|---|
| Status | To Do (Unresolved) |
| Jira priority | Medium |
| Assignee | David Vidic |
| Reporter | David Vidic |
| Created | 2026-12-07 9:42 AM |
| Last updated | 2026-12-07 9:49 AM |
| Linked issues | KAN-2 |

The user account seems to automatically log out when exiting the page. However, if you did not click the log out button before leaving the page and try to navigate back to that page, you will be signed in as a "null" user. The expected behavior here is that you would be redirected to the homepage. This bug does not directly negate the user story but can cause issues. For example, if the user were to bookmark their home page and does not log out before leaving, they will be directed to the null user when opening their bookmark. To bypass this, the user then has to log out of the "null" account before being redirected to the login screen.

Steps to reproduce: Log in &gt; close page/browser &gt; navigate to domain + /planetarium &gt; null user page

Severity: low

Priority: low
