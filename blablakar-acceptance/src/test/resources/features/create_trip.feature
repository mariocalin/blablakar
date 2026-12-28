Feature: Create a trip

  Background:
    Given a logged in user

  Scenario: A vehicle owner creates a trip
    Given the user has a vehicle with 4 seats
    When the user creates a trip from Murcia to Madrid for tomorrow
    Then the trip is created
    And the trip is pending
    And the trip has 4 available seats

  Scenario: A trip can offer fewer seats than the vehicle has
    Given the user has a vehicle with 4 seats
    When the user creates a trip from Murcia to Madrid for tomorrow with 2 seats
    Then the trip is created
    And the trip has 2 available seats

  Scenario: A trip cannot offer more seats than the vehicle has
    Given the user has a vehicle with 4 seats
    When the user creates a trip from Murcia to Madrid for tomorrow with 5 seats
    Then the request is rejected because "The trip cannot have more seats than the vehicle"

  Scenario: The vehicle must exist
    When the user creates a trip with a vehicle that does not exist
    Then the request is rejected because "The user is not the owner of the vehicle"

  Scenario: The destination must be a place on the Earth
    Given the user has a vehicle with 4 seats
    When the user creates a trip from Murcia to the latitude 91 and the longitude 0
    Then the destination is rejected

  Scenario: The year of the trip date is at most 9999
    Given the user has a vehicle with 4 seats
    When the user creates a trip from Murcia to Madrid in the year 10000
    Then the trip date is rejected

  Scenario: The trip must have a name
    Given the user has a vehicle with 4 seats
    When the user creates a trip from Murcia to Madrid with a blank name
    Then the trip name is rejected
