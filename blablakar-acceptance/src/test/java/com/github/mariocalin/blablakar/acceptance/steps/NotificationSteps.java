package com.github.mariocalin.blablakar.acceptance.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.mariocalin.blablakar.acceptance.api.MailpitApi;
import com.github.mariocalin.blablakar.acceptance.utils.HttpStatus;
import com.github.mariocalin.blablakar.acceptance.utils.RestAssuredResponseAssert;
import io.cucumber.java.en.Then;
import io.restassured.path.json.JsonPath;
import java.time.Duration;
import java.time.Instant;

public class NotificationSteps {
  /** The emails are sent in the background, every 200 ms with the acceptance profile. */
  private static final Duration EMAIL_TIMEOUT = Duration.ofSeconds(10);

  private static final Duration SEVERAL_DISPATCHES = Duration.ofSeconds(1);

  private final MailpitApi mailpit;
  private final ScenarioState state;

  public NotificationSteps(final MailpitApi mailpit, final ScenarioState state) {
    this.mailpit = mailpit;
    this.state = state;
  }

  @Then("the owner gets an email that says that a user has requested a seat in the trip")
  public void ownerGetsEmailOfSeatRequest() throws InterruptedException {
    final var emails = waitForEmailsOfTheOwner();

    assertThat(emails.getList("messages.Subject", String.class))
        .containsExactly("A user has requested a seat in your trip");
    assertThat(textOf(emails.getString("messages[0].ID"))).contains(state.tripName);
  }

  @Then("the owner gets no emails")
  public void ownerGetsNoEmails() throws InterruptedException {
    // An email that should not exist would need some time to arrive
    Thread.sleep(SEVERAL_DISPATCHES);
    assertThat(emailsOfTheOwner().getList("messages")).isEmpty();
  }

  private JsonPath waitForEmailsOfTheOwner() throws InterruptedException {
    final var deadline = Instant.now().plus(EMAIL_TIMEOUT);
    var emails = emailsOfTheOwner();
    while (emails.getList("messages").isEmpty() && Instant.now().isBefore(deadline)) {
      Thread.sleep(Duration.ofMillis(100));
      emails = emailsOfTheOwner();
    }
    return emails;
  }

  private JsonPath emailsOfTheOwner() {
    final var response = mailpit.findEmailsTo(state.userEmail);
    RestAssuredResponseAssert.assertThat(response).hasStatusCode(HttpStatus.OK);
    return response.jsonPath();
  }

  private String textOf(final String emailId) {
    final var response = mailpit.findEmail(emailId);
    RestAssuredResponseAssert.assertThat(response).hasStatusCode(HttpStatus.OK);
    return response.jsonPath().getString("Text");
  }
}
