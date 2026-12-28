---
paths:
  - "**/src/test/**"
---

# Test style

The developer guide says what to test and where. This is how to write it.

## Unit tests

- Name domain and handler tests with a sentence in snake case that states the rule:
  `pending_requests_do_not_take_seats`. The name is enough, so do not add `@DisplayName`.
- Name controller tests `method_condition_result`: `createTrip_withoutVehicle_isRejected`.
- Test one behavior in each test. Separate its parts with blank lines, and add `// Arrange`, `// Act` and `// Assert`
  only when the test is long.
- Call the tested handler `sut` and create its mocks with `mock(...)`, without Mockito annotations.
- Use the assertions of AssertJ, not the ones of JUnit.
- Use a fixed date when the test depends on its value: `OffsetDateTime.parse("2030-01-01T10:00:00+01:00")`.
- Write JSON bodies as text blocks.
- When a request is rejected, check the field in `$.error` and that the bus was not called.

## Acceptance tests

- Name each scenario after the business rule: `There is only one vehicle with the same license plate`.
- Reuse the existing steps before you add one.
- Keep step methods short: call `BlablakarApi`, save the response in `ScenarioState` and check it with
  `RestAssuredResponseAssert`.
