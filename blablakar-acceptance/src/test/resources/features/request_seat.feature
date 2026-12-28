Feature: Request a seat in a trip

  Background:
    Given a logged in user
    And the user has a vehicle with 4 seats

  Scenario: A user requests a seat in the trip of another user
    Given the user has a trip with 2 seats
    When another user requests a seat in the trip
    Then the seat is requested

  Scenario: The owner is notified of the request
    Given the user has a trip with 2 seats
    When another user requests a seat in the trip
    Then the owner gets an email that says that a user has requested a seat in the trip

  Scenario: The owner is not notified of a request that is rejected
    Given the user has a trip with 2 seats
    When the user requests a seat in the trip
    Then the owner gets no emails

  Scenario: A user has only one request for each trip
    Given the user has a trip with 2 seats
    And another user has requested a seat in the trip
    When that user requests a seat in the trip again
    Then the request is rejected because "The user has already requested a seat"

  Scenario: The owner cannot request a seat in the trip
    Given the user has a trip with 2 seats
    When the user requests a seat in the trip
    Then the request is rejected because "The owner cannot request a seat in his or her own trip"

  Scenario: A full trip has no seats for more users
    Given the user has a trip with 1 seat
    And another user has requested a seat in the trip
    When another user requests a seat in the trip
    Then the request is rejected because "The trip has no available seats"

  Scenario: The trip must exist
    When the user requests a seat in a trip that does not exist
    Then the trip is not found
