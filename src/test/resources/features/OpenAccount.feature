@US1 @KAN-36
Feature: Open an account
  US1: As a new user I want to open an account with the Planetarium so I can save my celestial findings
  Requirements: SR1, UOR1-UOR8. Test data comes from the Test_Data_Matrix tab of the team RTM.

  Background:
    Given the Planetarium database has been reset
    And the user is on the registration page

  # Happy path: valid data for each requirement creates the account, and the new user can log in
  Scenario Outline: A new user can create an account with valid credentials
    When the user creates an account with username "<username>" and password "<password>"
    Then the user should get the alert "Account created successfully"
    And the browser should go to the login page
    And the user is logged in as "<username>" with password "<password>"
    And the user is on the home page

    @SR1
    Examples: SR1 passwords
      | username | password  |
      | Username | Pass_w0rd |
      | Username | Cens0r_d  |

    @UOR2 @KAN-40
    Examples: UOR2 username length 5 and 30
      | username                       | password  |
      | Three                          | Pass_w0rd |
      | a23456789123456789123456789123 | Pass_w0rd |

    @UOR3 @KAN-43
    Examples: UOR3 password length 5 and 30
      | username | password                       |
      | Username | Appl3                          |
      | Username | qwertYuiopasdfghjk1zxcvbnmqwer |

    @UOR4 @UOR6 @KAN-41
    Examples: UOR4 and UOR6 username format
      | username | password  |
      | First    | Pass_w0rd |
      | aB1_-    | Pass_w0rd |

    @UOR5 @UOR7 @UOR8 @KAN-44
    Examples: UOR5, UOR7 and UOR8 password composition
      | username | password                       |
      | Username | Three5                         |
      | Username | qwertyuiopAsdfghjk1zxcvbnmqwer |
      | Username | Hel1o                          |
      | Username | h3Llo                          |
      | Username | gr_6-A                         |

  # Sad path: the page refuses invalid data with an alert and no account is created
  Scenario Outline: Invalid credentials are refused
    When the user creates an account with username "<username>" and password "<password>"
    Then the user should get the alert "<alert>"
    And the user should still be on the registration page

    @UOR2 @KAN-40
    Examples: UOR2 username length 4 and 31
      | username                        | password  | alert            |
      | Four                            | Pass_w0rd | Invalid username |
      | AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA | Pass_w0rd | Invalid username |

    @UOR3 @KAN-43
    Examples: UOR3 password length 4 and 31
      | username | password                        | alert            |
      | Username | Tr3d                            | Invalid password |
      | Username | adcgjheJssjdhsjncacj4wfksMuscnQ | Invalid password |

    @UOR4 @UOR6 @KAN-41
    Examples: UOR4 and UOR6 username format
      | username | password  | alert            |
      | 7Here    | Pass_w0rd | Invalid username |
      | Ja#/ck   | Pass_w0rd | Invalid username |

    @UOR5 @UOR7 @KAN-44
    Examples: UOR5 and UOR7 password composition
      | username | password                        | alert            |
      | Username | 5Toad                           | Invalid password |
      | Username | 1qwertyuiopasdfghjklzxcvbnmqweR | Invalid password |
      | Username | today                           | Invalid password |
      | Username | TODAY                           | Invalid password |

    # Each value meets every other password rule, so the special character is the only reason to refuse it
    @UOR8 @KAN-44
    Examples: UOR8 password special characters other than _ and -
      | username | password  | alert            |
      | Username | Pass#w0rd | Invalid password |
      | Username | Pa$sw0rd  | Invalid password |

    @SR1 @KAN-46
    Examples: Blank fields
      | username | password  | alert            |
      |          | Pass_w0rd | Invalid username |
      | Username |           | Invalid password |

  # UOR1 happy path: two different usernames can both be registered
  @UOR1 @KAN-42
  Scenario: A second user can register a different username
    Given an account exists with username "Username" and password "Pass_w0rd"
    And the user is on the registration page
    When the user creates an account with username "SecondUsername" and password "Pass_w0rd"
    Then the user should get the alert "Account created successfully"
    And the browser should go to the login page

  # UOR1 sad path: a username that is already taken is refused
  @UOR1 @KAN-42
  Scenario: A username that is already taken cannot be registered again
    Given an account exists with username "Username" and password "Pass_w0rd"
    And the user is on the registration page
    When the user creates an account with username "Username" and password "Cens0r_d"
    Then the account should not be created
    And the user should still be on the registration page

  # SR1: the password is masked while it is typed
  @SR1 @KAN-45
  Scenario Outline: The password is hidden while it is typed
    When the user types the password "<password>" on the registration page
    Then the registration password field should hide the password

    Examples:
      | password  |
      | Pass_w0rd |
      | Cens0r_d  |
