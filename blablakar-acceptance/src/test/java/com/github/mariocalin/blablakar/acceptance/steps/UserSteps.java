package com.github.mariocalin.blablakar.acceptance.steps;

import com.github.mariocalin.blablakar.acceptance.api.BlablakarApi;
import com.github.mariocalin.blablakar.acceptance.utils.HttpStatus;
import com.github.mariocalin.blablakar.acceptance.utils.RestAssuredResponseAssert;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import org.apache.commons.lang3.RandomStringUtils;

public class UserSteps {
  private final BlablakarApi api;
  private final ScenarioState state;

  private final String username = RandomStringUtils.insecure().nextAlphabetic(8);
  private final String email =
      RandomStringUtils.insecure().nextAlphabetic(10).toLowerCase(Locale.ROOT) + "@mail.com";
  private final String password = RandomStringUtils.insecure().nextAlphabetic(12);

  public UserSteps(final BlablakarApi api, final ScenarioState state) {
    this.api = api;
    this.state = state;
  }

  @Given("a registered user")
  public void registeredUser() {
    register();
    userIsRegistered();
    state.userId = state.response.jsonPath().getString("userId");
    state.userEmail = email;
  }

  @Given("a logged in user")
  public void loggedInUser() {
    registeredUser();
    logIn();
    userIsGrantedAccess();
    api.authenticateWith(state.response.jsonPath().getString("access_token"));
  }

  @Given("the user has a session that the app did not grant")
  public void sessionNotGrantedByTheApp() {
    api.authenticateWith(forgedToken(state.userId));
  }

  @When("a person registers as a user")
  public void register() {
    state.response =
        api.registerUser(Map.of("username", username, "email", email, "password", password));
  }

  @When("another person registers with the same username")
  public void registerWithSameUsername() {
    state.response =
        api.registerUser(
            Map.of("username", username, "email", "other-" + email, "password", password));
  }

  @When("another person registers with the same email")
  public void registerWithSameEmail() {
    state.response =
        api.registerUser(
            Map.of("username", "other" + username, "email", email, "password", password));
  }

  @When("another person registers with the same email in uppercase")
  public void anotherPersonRegistersWithTheSameEmailInUppercase() {
    state.response =
        api.registerUser(
            Map.of(
                "username",
                "other" + username,
                "email",
                email.toUpperCase(Locale.ROOT),
                "password",
                password));
  }

  @When("a person registers with the email {string}")
  public void registerWithEmail(final String otherEmail) {
    state.response =
        api.registerUser(Map.of("username", username, "email", otherEmail, "password", password));
  }

  @When("a person registers with a username of only spaces")
  public void registerWithBlankUsername() {
    final String blank = " ".repeat(username.length());
    state.response =
        api.registerUser(Map.of("username", blank, "email", email, "password", password));
  }

  @When("a person registers with a password of {int} characters")
  public void registerWithPasswordOfLength(final int length) {
    registerWithPassword("a".repeat(length));
  }

  @When("a person registers with a password of only spaces")
  public void registerWithBlankPassword() {
    registerWithPassword(" ".repeat(password.length()));
  }

  @When("the user logs in")
  public void logIn() {
    state.response = api.logIn(email, password);
  }

  @When("the user logs in with a wrong password")
  public void logInWithWrongPassword() {
    state.response = api.logIn(email, "not-" + password);
  }

  @When("the user logs in with their email in uppercase")
  public void theUserLogsInWithTheirEmailInUppercase() {
    state.response = api.logIn(email.toUpperCase(Locale.ROOT), password);
  }

  @When("someone logs in with an email that is not registered")
  public void logInWithUnknownEmail() {
    state.response = api.logIn("unknown-" + email, password);
  }

  @When("someone logs in with a text that is not an email")
  public void logInWithTextThatIsNotAnEmail() {
    state.response = api.logIn(username, password);
  }

  @Then("the user is registered")
  public void userIsRegistered() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.CREATED)
        .hasHeaderWithValue("location", "/api/v1/user")
        .hasNonEmptyJsonPath("userId")
        .hasJsonPathValue("username", username)
        .hasJsonPathValue("email", email);
  }

  @Then("the email is rejected")
  public void emailIsRejected() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.BAD_REQUEST)
        .hasNonEmptyJsonPath("error.email");
  }

  @Then("the username is rejected")
  public void usernameIsRejected() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.BAD_REQUEST)
        .hasNonEmptyJsonPath("error.username");
  }

  @Then("the password is rejected")
  public void passwordIsRejected() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.BAD_REQUEST)
        .hasNonEmptyJsonPath("error.password");
  }

  @Then("the password is not disclosed")
  public void passwordIsNotDisclosed() {
    RestAssuredResponseAssert.assertThat(state.response).jsonPathNotPresent("password");
  }

  @Then("the user is not granted access")
  public void userIsNotGrantedAccess() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.UNAUTHORIZED)
        .hasHeaderWithValue("WWW-Authenticate", "Basic realm=\"Blablakar\", charset=\"UTF-8\"");
  }

  @Then("the user is asked to log in")
  public void userIsAskedToLogIn() {
    RestAssuredResponseAssert.assertThat(state.response).hasStatusCode(HttpStatus.UNAUTHORIZED);
  }

  @Then("the user is granted access")
  public void userIsGrantedAccess() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.OK)
        .hasNonEmptyJsonPath("access_token")
        .hasJsonPathValue("token_type", "Bearer");
  }

  private void registerWithPassword(final String otherPassword) {
    state.response =
        api.registerUser(Map.of("username", username, "email", email, "password", otherPassword));
  }

  /** A token for the user that looks valid, but with a signature that the app did not make. */
  private static String forgedToken(final String userId) {
    final String header = base64Url("{\"alg\":\"HS256\"}");
    final String claims = base64Url("{\"sub\":\"" + userId + "\",\"exp\":4102444800}");
    return header + "." + claims + "." + base64Url("not-the-signature-of-the-app");
  }

  private static String base64Url(final String text) {
    return Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(text.getBytes(StandardCharsets.UTF_8));
  }
}
