Feature: Delete Planets and Moons
  US5: As a user, I want to be able to delete planets and moons to correct my findings

  Background:
    Given the Planetarium database has been reset
    And the user is logged in as "Batman" with password "Iamthenight1939"
    And the user is on the home page
    # Moons load after planets, so once Luna shows the table is fully loaded
    And the celestial table should show moon "Luna"

  #first option: Unable to delete a body from another person, Sad path
  Scenario Outline: Unable to delete another person's celestial body
    When the user deletes the <type> named "<name>"
    And the user checks for a deletion alert
    When the user is not logged in
    And the user is logged in as "<owner>" with password "<ownerPassword>"
    And the user is on the home page
    # Checked first: did the other user's body survive? (SR2)
    Then the celestial table should show <type> "<name>"
    # Then: was the user told the delete was refused?
    And the user should have seen the deletion alert "Invalid <type> name"
    Examples:
      | type   | name  | owner    | ownerPassword |
      | planet | Mars  | Superman | Iamop1938     |
      | moon   | Titan | Superman | Iamop1938     |

  #Second Option: object to be deleted does not exist, Sad path
  Scenario Outline: Name to be deleted does not exist
    Given the celestial table should not show <type> "<name>"
    When the user deletes the <type> named "<name>"
    Then the deletion should be refused with the alert "Invalid <type> name"
    Examples:
      | type   | name    |
      | planet | Krypton |
      | moon   | Namek   |
      | planet | Xoltol  |

  #Third Option: Deleting something with the correct name but incorrect type of body
  Scenario Outline: User attempts to delete a name with the wrong type of body
    Given the user has added a <correctType> named "<name>"
    When the user deletes the <incorrectType> named "<name>"
    Then the deletion should be refused with the alert "Invalid <incorrectType> name"
    And the celestial table should show <correctType> "<name>"
    Examples:
      | name    | correctType | incorrectType |
      | Phobos  | moon        | planet        |
      | Yardrat | planet      | moon          |

  #Happy path: If Name exists in table and proper type, delete the given body
  Scenario Outline: Delete given body with name and type
    Given the user has added a <type> named "<name>"
    When the user deletes the <type> named "<name>"
    Then the <type> "<name>" should be removed from the celestial table
    Examples:
      | type   | name   |
      | moon   | Kronos |
      | planet | SR388  |

  #Happy path: Delete all moons belonging to a deleted planet
  Scenario Outline: Delete all moons belonging to planet being deleted
    Given the user has added a planet named "<planet>"
    And the user has added a moon named "<moon1>" orbiting "<planet>"
    And the user has added a moon named "<moon2>" orbiting "<planet>"
    When the user deletes the planet named "<planet>"
    Then the planet "<planet>" should be removed from the celestial table
    # Luna stays, so seeing it again means the moons have reloaded
    And the celestial table should show moon "Luna"
    And the celestial table should not show moon "<moon1>"
    And the celestial table should not show moon "<moon2>"
    Examples:
      | planet | moon1    | moon2     |
      | Krynn  | Krynn I  | Krynn II  |
      | Toril  | Toril I  | Toril II  |
