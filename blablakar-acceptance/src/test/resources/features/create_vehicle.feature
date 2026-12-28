Feature: Create a vehicle

  Background:
    Given a logged in user

  Scenario: A user creates a vehicle
    When the user creates a vehicle
    Then the vehicle is created
    And the user is the owner of the vehicle
    And the user can look up the vehicle

  Scenario: A user cannot look up a vehicle that does not exist
    When the user looks up a vehicle that does not exist
    Then the vehicle is not found

  Scenario: The registration date is optional
    When the user creates a vehicle without a registration date
    Then the vehicle is created
    And the vehicle has a registration date

  Scenario: The year of the registration date is at least 1900
    When the user creates a vehicle registered in the year 1899
    Then the registration date is rejected

  Scenario: The registration date cannot be after the current date
    When the user creates a vehicle registered tomorrow
    Then the request is rejected because "The registration date cannot be after the current date"

  Scenario: There is only one vehicle with the same license plate
    Given the user has a vehicle
    When the user creates another vehicle with the same license plate
    Then the request is rejected because "License plate already exists"

  Scenario: The model has at most 100 characters
    When the user creates a vehicle with a model of 101 characters
    Then the model is rejected

  Scenario Outline: The license plate has two letters, four numbers and three consonants
    When the user creates a vehicle with the license plate "<license plate>"
    Then the license plate is rejected

    Examples:
      | license plate |
      | E1234BCD      |
      | ES123BCD      |
      | ES1234ACS     |
