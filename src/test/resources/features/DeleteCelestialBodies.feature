Feature: Delete Planets and Moons
  US5:As a user, I want to be able to delete planets and moons to correct my findings

  Background:
    Given : The Planetarium application is available
    And The user is logged in

    #first option: Unable to delete a body from another person, Sad path
    Scenario Outline:Unable to delete another person's celestial body
      Given : "<User>" is logged in
      When : "<Name>" input belongs to "<SecondUser>"
      Then : Alert that deletion attempt failed
      Examples:
        | User | Name | SecondUser |
        |Tester1|Baator|Tester2    |



    #Second Option: object to be deleted does not exist,Sad path
    Scenario Outline: Name to be deleted does not exist
      Given :"<Name>" is input by the user for deletion
      When :"<Name>" is not found within the table
      Then :Alert user that deletion could not happen
      Examples:
        | Name |
        |Krypton|
        |Namek  |
        |Xoltol |


    #Third Option: Deleting something with the correct name but incorrect type of body
    Scenario Outline: User attempts to delete a name with the wrong type of body
      Given :"<Name>" exists with specific "<correctType>"
      When : User inputs "<Name>" to delete with given "<incorrectType>"
      And "<incorrectType>" is different from "<correctType>"
      Then : Alert user that given body was an incorrect body type
      Examples:
        | Name | correctType | incorrectType |
        |Phobos| Moon        |Planet         |
        |Yardrat|Planet      |Moon           |

      #Happy path: If Name exists in table and proper type, delete the given body
      Scenario Outline: Delete given body with name and type
        Given :  "<Name>" exists with specific "<correctType>"
        When : User inputs "<Name>" to delete with given "<CorrectType>"
        Then : Delete given body from the database
        Examples:
          | Name | correctType | CorrectType |
          |Kronos|Moon         |Moon         |
          |SR388 |Planet       |Planet       |

      #Happy path: Delete all moons belonging to a deleted planet
      Scenario Outline: Delete all moons belonging to planet being deleted
        Given : "<Planet>" has one or more moons
        When : User deletes "<Planet>"
        Then : Delete all associated Moons with the "<Planet>"
        Examples:
          | Planet |
          |Krynn   |
          |Toril   |
          

#Need examples for each test

