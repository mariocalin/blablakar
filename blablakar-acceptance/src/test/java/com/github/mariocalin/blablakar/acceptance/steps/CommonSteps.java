package com.github.mariocalin.blablakar.acceptance.steps;

import com.github.mariocalin.blablakar.acceptance.utils.HttpStatus;
import com.github.mariocalin.blablakar.acceptance.utils.RestAssuredResponseAssert;
import io.cucumber.java.en.Then;

public class CommonSteps {
  private final ScenarioState state;

  public CommonSteps(final ScenarioState state) {
    this.state = state;
  }

  @Then("the request is rejected because {string}")
  public void requestIsRejected(final String reason) {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.BAD_REQUEST)
        .hasNonEmptyJsonPath("timestamp")
        .hasNonEmptyJsonPath("type")
        .hasJsonPathValue("reason", reason);
  }
}
