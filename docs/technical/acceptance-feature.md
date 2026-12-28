# Add a Cucumber feature

[Documentation](../README.md) / Technical

How you add a `.feature` file to `blablakar-acceptance`, from the requirement to a passing test. For the layers of the
module and how the step classes share data, read the [blablakar-acceptance README](../../blablakar-acceptance/README.md)
first.

The example adds the feature of `VEH-3 Delete a vehicle`, which is not implemented yet. You usually write the feature
together with the use case, so its endpoint may not exist yet either.

## 1. Start from the requirements

Each `.feature` file covers one feature of the [functional specification](../functional/specification.md), and each
scenario checks one of its requirements. Do not write a scenario for every case of the validation: the controller tests
check those. Write one for each rule that the user sees.

`VEH-3` has two requirements, so the feature has two scenarios:

- `VEH-3.1`: a vehicle owner can delete a vehicle.
- `VEH-3.2`: a vehicle with `PENDING` trips cannot be deleted.

## 2. Write the scenarios

Create the file in `src/test/resources/features`. Name it after the feature, in `snake_case`, and use the name of the
feature in the specification as its title:

```gherkin
Feature: Delete a vehicle

  Background:
    Given a logged in user
    And the user has a vehicle

  Scenario: A vehicle owner deletes a vehicle
    When the user deletes the vehicle
    Then the vehicle is deleted
    And the user cannot look up the vehicle

  Scenario: A vehicle with pending trips cannot be deleted
    Given the user has a trip with the vehicle
    When the user deletes the vehicle
    Then the request is rejected because "The vehicle has pending trips"
```

- Name each scenario after the rule it checks, as a sentence that is true.
- Put the `Given` steps that every scenario needs in `Background`.
- Use the words of the product, without paths, status codes or JSON.
- For a rule with several values, use a `Scenario Outline` with `Examples`, as `create_vehicle.feature` does for the
  license plate.
- For a business error, use the common step `Then the request is rejected because "<reason>"`. The reason is the text
  of the value of the error enum, the same text that the API returns in `reason`.

## 3. Find the steps that are missing

Look for the steps you need in the step classes before you write new ones. In the example, `a logged in user`,
`the user has a vehicle` and the rejection step already exist.

Cucumber does not generate the steps: you write them in Java, and `mvn test` compiles them with the rest of the tests.
It does tell you which ones are missing. Use a dry run, which matches each step to a method but does not run it, so it
does not need the application. `make check-steps` does it for all the features. For only one:

```shell
mvn test -pl blablakar-acceptance -Dcucumber.execution.dry-run=true \
  -Dcucumber.features=src/test/resources/features/delete_vehicle.feature
```

Each step without a method fails with `UndefinedStepException` and a snippet of the method to write:

```text
The step 'the user deletes the vehicle' is undefined.
You can implement this step using the snippet(s) below:

@When("the user deletes the vehicle")
public void the_user_deletes_the_vehicle() {
```

Copy the annotation, but give the method a name that you would write yourself, such as `deleteVehicle`.

## 4. Add the steps

Put each step in the class of its area: `UserSteps`, `VehicleSteps` or `TripSteps`. For a new area, create a class in
the `steps` package. Cucumber finds it without any configuration, because `junit-platform.properties` sets that package
as the glue. The class asks for `BlablakarApi` and `ScenarioState` in its constructor, as the other step classes do.

Each kind of step has its own job:

| Step    | What it does                                                                            |
|---------|-----------------------------------------------------------------------------------------|
| `Given` | Prepares the data, checks that it worked and saves the ids that later steps need        |
| `When`  | Calls `BlablakarApi` and saves the response in `state.response`                         |
| `Then`  | Checks `state.response` with `RestAssuredResponseAssert`                                |

A `Given` checks its own result, as `userHasVehicle` does. If the data cannot be created, the scenario then fails at
the step that caused it, and not at a later `Then` with a message that is hard to understand.

The steps of the example, in `VehicleSteps`:

```java
@When("the user deletes the vehicle")
public void deleteVehicle() {
  state.response = api.deleteVehicle(state.vehicleId);
}

@Then("the vehicle is deleted")
public void vehicleIsDeleted() {
  RestAssuredResponseAssert.assertThat(state.response).hasStatusCode(HttpStatus.NO_CONTENT);
}

@Then("the user cannot look up the vehicle")
public void userCannotLookUpVehicle() {
  RestAssuredResponseAssert.assertThat(api.findVehicle(state.vehicleId))
      .hasStatusCode(HttpStatus.NOT_FOUND);
}
```

`the user has a trip with the vehicle` goes in `TripSteps`, because it creates a trip. It reads the id of the vehicle
from `ScenarioState`, which `VehicleSteps` saved there.

## 5. Add the endpoint to the client

If a step calls an endpoint that `BlablakarApi` does not have, add one method for it. The method only builds the
request: it takes the body or the ids and returns the `Response`, without checks.

```java
public Response deleteVehicle(final String vehicleId) {
  return request().delete("/api/v1/vehicle/{vehicleId}", vehicleId);
}
```

Copy the path from the controller. A wrong path answers `404` if the user is logged in, and `401` if not, as
[A 401 can hide a wrong path](developer-guide.md#a-401-can-hide-a-wrong-path) explains.

## 6. Share data between steps

If a later step needs data that a step of another class creates, add a field to `ScenarioState`, as `vehicleId` is. Data
that only one class needs stays in a field of that class, as the body of the vehicle in `VehicleSteps`.

Use random data for anything that must be unique, such as usernames, emails and license plates. All the scenarios run
against the same application, and its data stays from one scenario to the next.

## 7. Run the feature

While you work, start the application with `make run` in another terminal and run only your feature. The path is
relative to the module:

```shell
mvn test -pl blablakar-acceptance -Dblablakar.url=http://localhost:8080 \
  -Dcucumber.features=src/test/resources/features/delete_vehicle.feature
```

Cucumber logs a warning that `cucumber.features` ignores the other selectors. That is expected.

When the feature passes, run `make check`. It runs all the features against a new application, as the build does.

## 8. Finish

- If the feature is part of a new use case, go on with the
  [checklist for a new use case](developer-guide.md#checklist-for-a-new-use-case).
- Update the [Project status](../functional/project-status.md) for the requirements that the feature checks.
