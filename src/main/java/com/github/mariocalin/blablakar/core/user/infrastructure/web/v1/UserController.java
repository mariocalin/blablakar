package com.github.mariocalin.blablakar.core.user.infrastructure.web.v1;

import java.net.URI;

import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.CommandResult;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.IdProvider;
import com.github.mariocalin.blablakar.core.shared.web.RestBaseController;
import com.github.mariocalin.blablakar.core.user.application.command.RegisterUserCommand;
import com.github.mariocalin.blablakar.core.user.application.command.RegisterUserCommandHandlerError;
import com.github.mariocalin.blablakar.core.user.application.query.FindUserByIdQuery;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.Password;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class UserController extends RestBaseController implements UserEndpoint {

  @Autowired
  public UserController(final QueryBus queryBus, final CommandBus commandBus) {
    super(queryBus, commandBus);
  }

  @Override
  public ResponseEntity<UserResource> registerUser(
      @Valid @RequestBody final RegisterUserRequest registerUserRequest) {
    final var registerUserCommand = new RegisterUserCommand(Email.from(registerUserRequest.email()),
        Username.from(registerUserRequest.userName()), Password.from(registerUserRequest.password()));
    final CommandResult<User, RegisterUserCommandHandlerError> result = commandBus.handle(registerUserCommand);
    return ResponseEntity.created(URI.create("/v1/user")).body(this.mapToUserResource(result.getSuccessValue()));
  }

  private UserResource mapToUserResource(final User successValue) {
    return new UserResource(successValue.getUserId().getPlainValue(), successValue.getEmail().value,
        successValue.getUserName().value);
  }

  @Override
  public ResponseEntity<UserResource> getCurrentUserInformation() {
    final var query = new FindUserByIdQuery(new UserId(IdProvider.from(currentUser().getUserId())));
    return this.queryBus.handle(query).map(this::mapToUserResource).map(ResponseEntity::ok).orElse(ResponseEntity.badRequest().build());
  }
}
