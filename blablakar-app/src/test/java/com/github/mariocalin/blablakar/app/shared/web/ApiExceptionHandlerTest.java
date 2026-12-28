package com.github.mariocalin.blablakar.app.shared.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.github.mariocalin.blablakar.core.arch.CommandException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.Collections;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@ExtendWith(MockitoExtension.class)
class ApiExceptionHandlerTest {

  @Mock private ConstraintViolationException constraintViolationException;

  @Mock private MethodArgumentNotValidException methodArgumentNotValidException;

  @InjectMocks private ApiExceptionHandler apiExceptionHandler;

  private final MockMvc mockMvc =
      MockMvcBuilders.standaloneSetup(new FailingController())
          .setControllerAdvice(new ApiExceptionHandler())
          .build();

  @Test
  void an_unexpected_exception_is_an_internal_error() throws Exception {
    mockMvc
        .perform(get("/failing/"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.type").value("INTERNAL_ERROR"))
        .andExpect(jsonPath("$.reason").value("Internal error"));
  }

  @Test
  void the_errors_of_spring_mvc_keep_their_status() throws Exception {
    mockMvc.perform(post("/failing/")).andExpect(status().isMethodNotAllowed());
  }

  @Test
  void a_business_error_has_its_own_type() {
    final var exception = new BusinessErrorException(TestError.SOME_RULE, "Test reason");

    final ResponseEntity<ApiError> responseEntity =
        apiExceptionHandler.handleBusinessError(exception);

    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    final ApiError error = Objects.requireNonNull(responseEntity.getBody());
    assertEquals("SOME_RULE", error.type());
    assertEquals("Test reason", error.reason());
  }

  @Test
  void handleApiRequestException() {
    final ConstraintViolation<?> constraintViolation = mock(ConstraintViolation.class);
    final Path propertyPath = mock(Path.class);

    when(propertyPath.toString()).thenReturn("fieldName");
    when(constraintViolation.getPropertyPath()).thenReturn(propertyPath);
    when(constraintViolation.getMessage()).thenReturn("error message");

    when(constraintViolationException.getConstraintViolations())
        .thenReturn(Collections.singleton(constraintViolation));
    final ResponseEntity<ApiError> responseEntity =
        apiExceptionHandler.handleApiRequestException(constraintViolationException);

    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals("WRONG_PARAMETERS", Objects.requireNonNull(responseEntity.getBody()).type());
  }

  @Test
  void handleInternalError() {
    final IllegalArgumentException illegalArgumentException =
        new IllegalArgumentException("Test exception");
    ResponseEntity<ApiError> responseEntity =
        apiExceptionHandler.handleInternalError(illegalArgumentException);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, responseEntity.getStatusCode());

    final CommandException commandException =
        new CommandException("Test exception", new RuntimeException());
    responseEntity = apiExceptionHandler.handleInternalError(commandException);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, responseEntity.getStatusCode());
  }

  @Test
  void handleMethodApiErrorResponseEntity() {
    final BindingResult bindingResult = mock(BindingResult.class);
    final FieldError fieldError = new FieldError("objectName", "fieldName", "error message");

    when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));
    when(methodArgumentNotValidException.getBindingResult()).thenReturn(bindingResult);

    final ResponseEntity<ApiError> responseEntity =
        apiExceptionHandler.handleMethodApiErrorResponseEntity(methodArgumentNotValidException);

    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals("WRONG_PARAMETERS", Objects.requireNonNull(responseEntity.getBody()).type());
  }

  @Test
  void a_wrong_field_without_a_message_gets_a_default_one() throws Exception {
    final var bindingResult = new BeanPropertyBindingResult(new Object(), "request");
    bindingResult.addError(new FieldError("request", "name", null, false, null, null, null));
    final var parameter = new MethodParameter(Object.class.getMethod("equals", Object.class), 0);

    final ResponseEntity<ApiError> responseEntity =
        apiExceptionHandler.handleMethodApiErrorResponseEntity(
            new MethodArgumentNotValidException(parameter, bindingResult));

    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertThat(Objects.requireNonNull(responseEntity.getBody()).error())
        .containsEntry("name", "invalid value");
  }

  @RestController
  private static class FailingController {

    @GetMapping("/failing/")
    public String fail() {
      throw new NullPointerException("Unexpected error");
    }
  }

  private enum TestError {
    SOME_RULE
  }
}
