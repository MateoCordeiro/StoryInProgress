# Planetarium – User Acceptance Testing Report (Sprint 1)

Each User Story is scored and justified in a paragraph covering the four UAT questions from the Test Plan:
**Is the service intuitive? Is it easy to use? Does it inspire confidence? Is it pleasing to look at?**

**Scoring:** 1 = bad · 2 = ok · 3 = good · 4 = exceptional
A story with a happy-path defect cannot be scored 3 (good) or 4 (exceptional).

| User Story | Score | Tester |
|---|---|---|
| US1 – Open an account | | |
| US2 – Securely access my account | 3 | David V|
| US3 – See my planets and moons | 3 | Lewis |
| US4 – Add planets and moons | | |
| US5 – Remove planets and moons | | |

---

## US1 – As a new user, I want to open an account with the Planetarium so I can save my celestial findings

**Score:**

**Intuitive:**

**Easy to use:**

**Inspires confidence:**

**Pleasing to look at:**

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

**Score:**

**Intuitive:**

**Easy to use:**

**Inspires confidence:**

**Pleasing to look at:**

---

## US5 – As a user, I want to remove planets and moons from the Planetarium so I can correct my findings

**Score:**

**Intuitive:**

**Easy to use:**

**Inspires confidence:**

**Pleasing to look at:**
