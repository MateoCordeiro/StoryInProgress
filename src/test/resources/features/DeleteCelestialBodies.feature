Feature: Delete Planets and Moons
  US5:As a user, I want to be able to delete planets and moons to correct my findings

  Background:
    Given : The Planetarium application is available
    And The user is logged in

    #first option: Unable to delete a body from another person, Sad path
    Scenario:Unable to delete another person's celestial body
      Given : "<User>" is logged in
      When : "<Name>" input belongs to "<SecondUser>"
      Then : Alert that deletion attempt failed

    #Second Option: object to be deleted does not exist,Sad path
    Scenario: Name to be deleted does not exist
      Given :"<Name>" is input by the user for deletion
      When :"<Name>" is not found within the table
      Then :Alert user that deletion could not happen

    #Third Option: Deleting something with the correct name but incorrect type of body
    Scenario: User attempts to delete a name with the wrong type of body
      Given :"<Name>" exists with specific "<correctType>"
      When : User inputs "<Name>" to delete with given "<incorrectType>"
      And "<incorrectType>" is different from "<correctType>"
      Then : Alert user that given body was an incorrect body type

      #Happy path: If Name exists in table and proper type, delete the given body
      Scenario: Delete given body with name and type
        Given :  "<Name>" exists with specific "<correctType>"
        When : User inputs "<Name>" to delete with given "<CorrectType>"
        Then : Delete given body from the database

      #Happy path: Delete all moons belonging to a deleted planet
      Scenario: Delete all moons belonging to planet being deleted
        Given : "<Planet>" has one or more moons
        When : User deletes "<Planet>"
        Then : Delete all associated Moons with the "<Planet>"


        