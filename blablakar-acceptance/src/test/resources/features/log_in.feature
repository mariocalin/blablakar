Feature: Log in as a user

  Background:
    Given a registered user

  Scenario: A user logs in with their credentials
    When the user logs in
    Then the user is granted access

  Scenario: A user can write their email in uppercase to log in
    When the user logs in with their email in uppercase
    Then the user is granted access

  Scenario: The password must be correct
    When the user logs in with a wrong password
    Then the user is not granted access

  Scenario: The user must be registered
    When someone logs in with an email that is not registered
    Then the user is not granted access

  Scenario: A text that is not an email gets the same answer as an unknown email
    When someone logs in with a text that is not an email
    Then the user is not granted access

  Scenario: A user must log in to use the app
    When the user creates a vehicle
    Then the user is asked to log in

  Scenario: A session that the app did not grant is not accepted
    Given the user has a session that the app did not grant
    When the user creates a vehicle
    Then the user is asked to log in
