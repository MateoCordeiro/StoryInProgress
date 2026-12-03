Feature: View planets and moons
  US3: As a user I want to see my planets and moons added to the Planetarium so I can track my findings
  Requirements: SR2 (users only interact with their own resources), SR3 (only logged in users access the home page)

  Background:
    Given the Planetarium database has been reset

  # Happy path + SR2 sad path in one outline: each user sees their own seed data and not the other user's
  Scenario Outline: A logged in user only sees their own planets and moons
    Given the user is logged in as "<username>" with password "<password>"
    When the user is on the home page
    Then the celestial table should show planet "<ownPlanet>"
    And the celestial table should show moon "<ownMoon>"
    But the celestial table should not show planet "<otherPlanet>"
    And the celestial table should not show moon "<otherMoon>"

    Examples:
      | username | password        | ownPlanet | ownMoon | otherPlanet | otherMoon |
      | Batman   | Iamthenight1939 | Earth     | Luna    | Mars        | Titan     |
      | Superman | Iamop1938       | Mars      | Titan   | Earth       | Luna      |

  # SR3 sad path
  Scenario: A logged out user cannot access the home page
    Given the user is not logged in
    When the user navigates directly to the home page
    Then the user should see the login page
