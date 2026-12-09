# Planetarium – User Acceptance Testing Report (Sprint 1)

Each User Story is scored and justified in a paragraph covering the four UAT questions from the Test Plan:
**Is the service intuitive? Is it easy to use? Does it inspire confidence? Is it pleasing to look at?**

**Scoring:** 1 = bad · 2 = ok · 3 = good · 4 = exceptional
A story with a happy-path defect cannot be scored 3 (good) or 4 (exceptional).

| User Story | Score | Tester  |
|---|-------|---------|
| US1 – Open an account | 3     | Mateo C |
| US2 – Securely access my account | 3     | David V |
| US3 – See my planets and moons | 3     | Lewis   |
| US4 – Add planets and moons |    1   |  Sathvik   |
| US5 – Remove planets and moons | 3     | David P |

---

## US1 – As a new user, I want to open an account with the Planetarium so I can save my celestial findings

**Score: 3 (Good)**

**Intuitive:** The page has one clear job: a "Create Account" heading, a username field, a password field and a Create button, and the login page links to it with "Create an Account". What the page never explains is what a valid username or password looks like (5–30 characters, starting with a letter, a password with a lowercase letter, an uppercase letter and a number, and only `_` and `-` as special characters). A new user only learns the rules by getting them wrong.

**Easy to use:** With valid details, creating an account takes a few seconds, and the user is sent straight to the login page. Mistakes are harder to recover from. Invalid input brings up a browser pop-up that only says "Invalid username" or "Invalid password", without saying which rule was broken. Choosing a username that is already taken shows nothing at all: the server refuses it, but the page ignores the response, so the user is left on the form not knowing what happened. The fields use placeholder text instead of labels, which disappears once the user starts typing and gives screen readers less to work with. After signing up, the user has to type the same credentials again to log in.

**Inspires confidence:** The password is masked while it is typed and is sent in the body of the request, not in the URL. A manual security check found that the server never returns the password in plain text after registering or logging in (SR1). The silent failure on a duplicate username works against confidence, because the user can't tell whether an account was created. The browser pop-ups also feel dated compared with messages shown on the page.

**Pleasing to look at:** The form is a simple dark card centered on a plain black background, so there is nothing to distract from it, but it feels bare and has none of the space theme. The "login" link back to the login page is very small and hard to read or click.

**Test Findings:** All 31 automated US1 tests pass: 13 valid accounts created, 14 invalid inputs refused, 2 username uniqueness checks and 2 password masking checks. No happy-path defects were found. The main usability issue is that a duplicate username gets no feedback on the page, even though the server responds with "Invalid username".

---

## US2 – As a user, I want to securely access my account so I can interact with the Planetarium in a secure environment

**Score: 3 (Good)**

**Intuitive:** Incredibly intuitive. The Login page has one purpose that is aligned with the user story. The Login page lets users enter their credentials and access their home page or navigate to the register page.

**Easy to use:** Yes, the page requires minimal technical knowledge to navigate. The page lacks login instructions such as an "enter password here: " phrase or help section. These may not be needed due to the simple layout of the page. However, those are commonly found features a user might expect. The page works well with screen readers, making it accessible for blind or impaired users. 

**Inspires confidence:** As an existing user, the page would be trustworthy. However, as a new user or outsider, I would have no context from the page or even know why I need an account in the first place. This is fine for an internal product, but a product intended for the public should include an about section. The page lacks security indicators and security certificates, which can lead to lower confidence in the security and encryption of the site.

**Pleasing to look at:** The lack of distraction is nice. As far as styling goes, there are some missing margins/padding. The "Create an Account" button should be larger for ease of use, especially on mobile devices, and to increase readability. The page lacks any brand-specific theming.

**Test Findings:** The login page is fully functional and provides the user with the ability to securely access their account. The account seems to automatically log out when exiting the page. However, if you did not hit the log out button before leaving the page and try to navigate back to that page, you will be signed in as a "null" user. The expected behavior here is that you would be redirected to the homepage. This bug does not directly negate the user story but can cause issues. For example, if the user were to bookmark their home page and does not log out before leaving, they will be directed to the null user when opening their bookmark. To bypass this, the user then has to log out of user "null" before being redirected to the login screen.

---

## US3 – As a user, I want to see my planets and moons added to the Planetarium so I can track my findings

**Score: 3 (Good)**

**Intuitive:** The home page clearly presents the user's planets and moons in a single table, and the greeting makes it obvious which user is logged in. The Owner column displays the owner's user ID number rather than a username.

**Easy to use:** Each row is labeled with its type, so planets and moons can be told apart, although the moon image looks similar to a planet image. With only a few items the table is easy to read, but there's no searching, filtering or grouping; rows are only ordered by ID. With a larger collection, finding a specific planet or moon would become difficult.

**Inspires confidence:** The page works, but it feels dated and clunky for a modern web app and could use improvement. Confidence is also reduced by a security issue found during testing: a logged-in user can retrieve another user's planets and moons by changing the user ID in the API request. Users expect their data to be private, so this undermines trust in the application.

**Pleasing to look at:** The background image fits well with the planet and moon images, with no visual conflict. The text is readable and understandable, but the font is small and would benefit from being larger. Overall, the core purpose of viewing one's planets and moons is fully met, and the issues noted are improvements rather than blockers.

---

## US4 – As a user, I want to add new planets and moons to the Planetarium so I can update my findings

**Score:** Bad

**Intuitive:** Selecting Planet or Moon changes the form, and the “Submit Planet” and “Submit Moon” buttons make the action clear. Adding a moon takes more thought because the form asks for the orbited planet’s numeric ID. To add a moon to Earth, the user has to find Earth in the table and enter its ID.

**Easy to use:**  Adding a planet or moon with a JPEG takes only a few steps. The new row appears in the table and remains after refresh. Creating a body without an image also works. The difficulty comes when an upload fails: submitting a PNG leaves the user on the form with no new row, and submitting a GIF gives no message explaining which file types are accepted.

**Inspires confidence:** Seeing a saved finding after refresh gives the user a way to confirm success. A valid PNG, however, prevents the entire finding from being saved. With no explanation on the page, the user has to check the table to discover that the submission failed. This supported workflow is the reason for the score of 1.

**Pleasing to look at:** The star-field background and planet images fit the purpose of the app. The creation controls are grouped directly above the results table, which makes it easy to see where a new entry should appear. The small buttons and closely spaced creation and deletion controls make the form harder to scan.

---

## US5 – As a user, I want to remove planets and moons from the Planetarium so I can correct my findings

**Score:** 3(Good)

**Intuitive:** The design of the function is simple to look at, being one text input bar at the top of the homepage with the default text saying "name for celestial body to be deleted" and an option tag detailing whether the object being deleted is a planet or moon.There being only one text field to work with also makes it more easily understandable what the various elements in the delete bar do in relation to a delete function.

**Easy to use:** The application is also incredibly easy to use, with there only being a single text field to fill in and the options between planet and moon also being the same options used for adding a planet or moon, meaning that anyone who can figure out how to differentiate between adding a moon and a planet can also figure out how to handle deleting those objects types. Furthermore, the system does give alerts if you attempt to delete an object if an object of the given type doesn't exist, meaning if a user attempts to delete an existing object but give the wrong type, then they would be alerted an object with the name of the appropriate type did not exist, cluing the user in to check for the proper type prior to deletion.

**Inspires confidence:** The application covers most use cases for the deleting an object from the system and offers sufficient protection against most user defects (deleting wrong type, deleting a nonexistant object, deleting a moon from a planet, deleting all moons when the planet is deleted, deleting a planet as a different user). However, there is an issue where a user can delete a moon from a planet even if they are a different user than the on who added it, meaning that users can affect some data of other users, making there be a potential issue of confidence in the authorization protections of the data in the application.

**Pleasing to look at:** The application is easy to parse data within,  however it is a relatively simple visual which could be seen as boring to some people.

**Test Findings:** There was one issue with the test cases ran here where it turned out a user could send a request to delete a moon and it would be deleted from the system, even if the user making the deletion attempt wasn't the one who initially created the moon being deleted. This issue is a high severity defect as ir\t violates the idea of only authorized users making changes to data they are responsible for, and is of a high priority since this is an issue that can effect general operation of the application for users/ 
