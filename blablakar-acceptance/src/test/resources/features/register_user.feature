Feature: Register as a user

  Scenario: A person registers with an email, a username and a password
    When a person registers as a user
    Then the user is registered
    And the password is not disclosed

  Scenario: There is only one user with the same username
    Given a registered user
    When another person registers with the same username
    Then the request is rejected because "User already exists"

  Scenario: There is only one user with the same email
    Given a registered user
    When another person registers with the same email
    Then the request is rejected because "User already exists"

  Scenario: The same email in uppercase belongs to the same user
    Given a registered user
    When another person registers with the same email in uppercase
    Then the request is rejected because "User already exists"

  Scenario: The email must be complete
    When a person registers with the email "jane@localhost"
    Then the email is rejected

  Scenario: The username cannot be blank
    When a person registers with a username of only spaces
    Then the username is rejected

  Scenario Outline: The password cannot be too short or too long
    When a person registers with a password of <length> characters
    Then the password is rejected

    Examples:
      | length |
      | 5      |
      | 73     |

  Scenario: The password cannot be blank
    When a person registers with a password of only spaces
    Then the password is rejected
