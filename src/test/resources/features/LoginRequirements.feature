Feature: Login Requirements

  Background:
    Given the Planetarium application is available

  # security sr1
  Scenario: Password should be masked on the login page
    Given the user is on the login page
    When the user enters a password
    Then the password should be masked

  # happy path
  Scenario: User should be able to log in with valid credentials
    Given the user is logged in as "Batman" with password "Iamthenight1939"
    Then the Planetarium home page should be displayed

#    Examples:
#      | username | password        | ownPlanet | ownMoon | otherPlanet | otherMoon |
#      | Batman   | Iamthenight1939 | Earth     | Luna    | Mars        | Titan     |
#      | Superman | Iamop1938       | Mars      | Titan   | Earth       | Luna      |

   # sad path
  Scenario: User should not be able to log in with invalid credentials
    Given the user is on the login page
    When the user attempts to log in with username "invaliduser" and password "Wrong123"
    Then the login should be rejected

  # security
  Scenario: Unauthenticated user should not access the Planetarium home page
    Given the user is not logged in
    When the user attempts to access the Planetarium home page
    Then access should be denied
    And the user should be redirected to the login page

  # user story 2
  Scenario: Authenticated user should access the Planetarium home page
    Given the user is logged in as "Batman" with password "Iamthenight1939"
    When the user accesses the Planetarium home page
    Then the Planetarium home page should be displayed
