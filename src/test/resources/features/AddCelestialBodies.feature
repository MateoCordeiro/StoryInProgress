@US4
  Feature: Add new planets and moons
    As a user, I want to add new planets and moons to the Planetarium so I can update my findings.
  Background:
    Given the Planetarium database has been reset
    And the user is logged in as "Batman" with password "Iamthenight1939"

    @KAN-51 @KAN-49
    Scenario: Add a planet without an image
      When the user creates a planet named "Nova 7" without an image
      Then the celestial table should show planet "Nova 7"
      When the user refreshes the home page
      Then the celestial table should show planet "Nova 7"
      And the owner ID for planet "Nova 7" should be 1

    @KAN-59 @KAN-56
    Scenario: Add a moon to Earth without an image
      When the user creates a moon named "Nova Minor" orbiting planet ID "1" without an image
      Then the celestial table should show moon "Nova Minor"
      When the user refreshes the home page
      Then the celestial table should show moon "Nova Minor"
      And the owner ID for moon "Nova Minor" should be 1

    @KAN-56
    Scenario: A moon belongs to the planet selected by the user
      When the user creates a planet named "Atlas" without an image
      Then the celestial table should show planet "Atlas"
      When the user creates a moon named "Echo" orbiting the planet named "Atlas"
      Then the celestial table should show moon "Echo"
      And the owner ID for moon "Echo" should match the ID of planet "Atlas"

    @KAN-29 @KAN-53
    Scenario Outline: Accept names at the minimum and maximum lengths
      When the user submits a new <body> named "<name>" using otherwise valid details
      Then the celestial table should show <body> "<name>"

      Examples:
        | body   | name                           |
        | planet | A                              |
        | planet | 123456789012345678901234567890 |
        | moon   | B                              |
        | moon   | 123456789012345678901234567890 |

    @KAN-29 @KAN-53
    Scenario Outline: Reject an empty name or a name longer than 30 characters
      Given the user has noted the current celestial table rows
      When the user submits a new <body> named "<name>" using otherwise valid details
      Then the user should see an invalid <body> name alert
      And the celestial table rows should remain unchanged after refresh

      Examples:
        | body   | name                            |
        | planet |                                 |
        | planet | 1234567890123456789012345678901 |
        | moon   |                                 |
        | moon   | 1234567890123456789012345678901 |

    @KAN-47 @KAN-54
    Scenario Outline: Accept letters, numbers, spaces, underscores, and dashes
      When the user submits a new <body> named "<name>" using otherwise valid details
      Then the celestial table should show <body> "<name>"

      Examples:
        | body   | name       |
        | planet | aB2 A_-b   |
        | moon   | mO7 M_-n   |

    @KAN-47 @KAN-54
    Scenario Outline: Reject a name containing an unsupported character
      Given the user has noted the current celestial table rows
      When the user submits a new <body> named "Nova#7" using otherwise valid details
      Then the user should see an invalid <body> name alert
      And the celestial table rows should remain unchanged after refresh

      Examples:
        | body   |
        | planet |
        | moon   |

    @KAN-48 @KAN-55
    Scenario Outline: Reject a duplicate name in the same account
      When the user submits a new <body> named "<name>" using otherwise valid details
      Then the celestial table should show <body> "<name>"
      When the user submits a new <body> named "<name>" using otherwise valid details
      And the user checks for a creation alert
      Then after refresh exactly one <body> named "<name>" should appear in the celestial table
      And the user should have seen a duplicate <body> name alert

      Examples:
        | body   | name       |
        | planet | Atlas      |
        | moon   | Atlas Minor |

    @KAN-48 @KAN-55
    Scenario Outline: A name already used by another account is unavailable
      When the user submits a new <body> named "<name>" using otherwise valid details
      Then the celestial table should show <body> "<name>"
      When the user logs out
      And the user is logged in as "Superman" with password "Iamop1938"
      And the user has noted the current celestial table rows
      And the user submits a new <body> named "<name>" using otherwise valid details
      And the user checks for a creation alert
      Then the celestial table rows should remain unchanged after refresh
      And the user should have seen a duplicate <body> name alert

      Examples:
        | body   | name       |
        | planet | Solara     |
        | moon   | Solara One |

    @KAN-48 @KAN-55
    Scenario Outline: Reserved seed names cannot be claimed
      Given the user has noted the current celestial table rows
      When the user submits a new <body> named "<name>" using otherwise valid details
      Then the user should see an alert rejecting the <body> name "<name>"
      And the celestial table rows should remain unchanged after refresh

      Examples:
        | body   | name  |
        | planet | Earth |
        | planet | Mars  |
        | moon   | Luna  |
        | moon   | Titan |

    @KAN-56
    Scenario Outline: A moon requires an existing planet
      Given the user has noted the current celestial table rows
      When the user creates a moon named "Drifter" orbiting planet ID "<planetId>" without an image
      Then the user should see an alert rejecting the planet ID
      And the celestial table rows should remain unchanged after refresh

      Examples:
        | planetId |
        |          |
        | 999999   |

    @KAN-50 @KAN-52 @KAN-58 @KAN-60
    Scenario Outline: Save a celestial body with a JPEG or PNG image
      When the user submits a new <body> named "<name>" with image "<file>"
      Then the celestial table should show <body> "<name>"
      When the user refreshes the home page
      Then the uploaded image "<file>" should be displayed for <body> "<name>"

      Examples:
        | body   | name        | file       |
        | planet | Amber World | sample.jpg |
        | planet | Blue World  | sample.png |
        | moon   | Amber Moon  | sample.jpg |
        | moon   | Blue Moon   | sample.png |

    @KAN-52 @KAN-60
    Scenario Outline: Reject an unsupported image format
      Given the user has noted the current celestial table rows
      When the user submits a new <body> named "<name>" with image "sample.gif"
      And the user checks for a creation alert
      Then the celestial table rows should remain unchanged after refresh
      And the user should have seen an invalid file type alert

      Examples:
        | body   | name       |
        | planet | Amber Rock |
        | moon   | Blue Rock  |
