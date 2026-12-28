package com.github.mariocalin.blablakar.app.user.in.web.v1;

import com.github.mariocalin.blablakar.app.shared.web.BusinessErrorException;
import com.github.mariocalin.blablakar.app.shared.web.NotFoundException;
import com.github.mariocalin.blablakar.app.shared.web.RestBaseController;
import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.user.application.command.RegisterUserCommand;
import com.github.mariocalin.blablakar.core.user.application.command.RegisterUserCommandHandlerError;
import com.github.mariocalin.blablakar.core.user.application.query.FindUserByIdQuery;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.PlainPassword;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class UserController extends RestBaseController implements UserEndpoint {

  public UserController(final QueryBus queryBus, final CommandBus commandBus) {
    super(queryBus, commandBus);
  }

  @Override
  public ResponseEntity<UserResource> registerUser(
      @Valid @RequestBody final RegisterUserRequest registerUserRequest) {
    final var registerUserCommand =
        new RegisterUserCommand(
            Email.from(registerUserRequest.email()),
            Username.from(registerUserRequest.username()),
            PlainPassword.from(registerUserRequest.password()));
    final Result<User, RegisterUserCommandHandlerError> result =
        commandBus.handle(registerUserCommand);

    return switch (result) {
      case Result.Ok(final var user) ->
          ResponseEntity.created(URI.create("/api/v1/user")).body(this.mapToUserResource(user));
      case Result.Err(final var error) -> throw mapErrorToResponse(error);
    };
  }

  private BusinessErrorException mapErrorToResponse(final RegisterUserCommandHandlerError error) {
    return new BusinessErrorException(error, error.value());
  }

  private UserResource mapToUserResource(final User successValue) {
    return new UserResource(
        successValue.userId().value().toString(),
        successValue.email().value(),
        successValue.userName().value());
  }

  @Override
  public ResponseEntity<UserResource> getCurrentUserInformation() {
    final var query = new FindUserByIdQuery(currentUser());
    return this.queryBus
        .handle(query)
        .map(this::mapToUserResource)
        .map(ResponseEntity::ok)
        .orElseThrow(() -> new NotFoundException("The user does not exist"));
  }
}
