package com.github.mariocalin.blablakar.app.shared.web;

import static com.github.mariocalin.blablakar.app.shared.web.ApiError.INTERNAL_ERROR;
import static com.github.mariocalin.blablakar.app.shared.web.ApiError.WRONG_PARAMETERS;

import com.github.mariocalin.blablakar.core.arch.CommandException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import tools.jackson.core.JacksonException;

@RestControllerAdvice
public class ApiExceptionHandler {
  private static final Logger logger = LoggerFactory.getLogger(ApiExceptionHandler.class);

  @ExceptionHandler(value = {BusinessErrorException.class})
  public ResponseEntity<ApiError> handleBusinessError(final BusinessErrorException ex) {
    logger.debug(ex.getMessage(), ex);
    return ResponseEntity.badRequest().body(ApiError.of(ex.type(), reasonOf(ex)));
  }

  @ExceptionHandler(value = {NotFoundException.class})
  public ResponseEntity<ApiError> handleNotFound(final NotFoundException ex) {
    logger.debug(ex.getMessage(), ex);
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(ApiError.of(ApiError.NOT_FOUND, reasonOf(ex)));
  }

  /** A parameter of the path is wrong, such as an id that is not a UUID. */
  @ExceptionHandler(value = {HandlerMethodValidationException.class})
  public ResponseEntity<ApiError> handleWrongPathParameter(
      final HandlerMethodValidationException ex) {
    final Map<String, String> violationMap = this.getParameterViolationMap(ex);
    logger.debug("Wrong parameters in the path: {}", violationMap);
    final var apiError =
        new ApiError(
            OffsetDateTime.now(ZoneOffset.UTC), "wrong parameters", WRONG_PARAMETERS, violationMap);
    return ResponseEntity.badRequest().body(apiError);
  }

  @ExceptionHandler(value = {ConstraintViolationException.class})
  public ResponseEntity<ApiError> handleApiRequestException(final ConstraintViolationException ex) {
    logger.debug(ex.getMessage(), ex);
    final Map<String, String> violationMap = this.getParameterViolationMap(ex);
    final var apiError =
        new ApiError(
            OffsetDateTime.now(ZoneOffset.UTC), "wrong parameters", WRONG_PARAMETERS, violationMap);
    return ResponseEntity.badRequest().body(apiError);
  }

  @ExceptionHandler(value = {IllegalArgumentException.class, CommandException.class})
  public ResponseEntity<ApiError> handleInternalError(final Exception ex) {
    logger.error(ex.getMessage(), ex);
    return ResponseEntity.internalServerError().body(ApiError.of(INTERNAL_ERROR, "Internal error"));
  }

  @ExceptionHandler(value = {Exception.class})
  public ResponseEntity<ApiError> handleUnexpectedError(final Exception ex) throws Exception {
    if (ex instanceof ErrorResponse) {
      // Spring MVC errors, such as a wrong HTTP method, keep their own status. Throwing the same
      // exception again lets the next Spring resolver handle it.
      throw ex;
    }
    logger.error(ex.getMessage(), ex);
    return ResponseEntity.internalServerError().body(ApiError.of(INTERNAL_ERROR, "Internal error"));
  }

  @ExceptionHandler(value = {MethodArgumentNotValidException.class})
  public ResponseEntity<ApiError> handleMethodApiErrorResponseEntity(
      final MethodArgumentNotValidException ex) {
    final Map<String, String> violationMap = this.getParameterViolationMap(ex);
    // The message of the exception has the rejected values, such as a password
    logger.debug("Wrong fields in the request: {}", violationMap);
    final var apiError =
        new ApiError(
            OffsetDateTime.now(ZoneOffset.UTC), "wrong parameters", WRONG_PARAMETERS, violationMap);
    return ResponseEntity.badRequest().body(apiError);
  }

  @ExceptionHandler(value = {HttpMessageNotReadableException.class})
  public ResponseEntity<ApiError> handleUnreadableRequest(
      final HttpMessageNotReadableException ex) {
    logger.debug(ex.getMessage(), ex);
    final var apiError =
        new ApiError(
            OffsetDateTime.now(ZoneOffset.UTC),
            "wrong parameters",
            WRONG_PARAMETERS,
            this.getUnreadableFieldMap(ex));
    return ResponseEntity.badRequest().body(apiError);
  }

  private static String reasonOf(final Exception ex) {
    return Objects.requireNonNull(ex.getMessage());
  }

  private Map<String, String> getUnreadableFieldMap(final HttpMessageNotReadableException ex) {
    if (!(ex.getCause() instanceof final JacksonException jacksonException)) {
      return Map.of();
    }

    final String fieldName =
        jacksonException.getPath().stream()
            .map(JacksonException.Reference::getPropertyName)
            .filter(Objects::nonNull)
            .collect(Collectors.joining("."));

    return fieldName.isEmpty() ? Map.of() : Map.of(fieldName, "invalid format");
  }

  private Map<String, String> getParameterViolationMap(
      final ConstraintViolationException exception) {
    final Map<String, String> violationMap = new HashMap<>();

    final Set<ConstraintViolation<?>> violations = exception.getConstraintViolations();
    for (final ConstraintViolation<?> violation : violations) {
      final String paramName = violation.getPropertyPath().toString();
      final String message = violation.getMessage();
      violationMap.put(paramName, message);
    }

    return violationMap;
  }

  private Map<String, String> getParameterViolationMap(
      final MethodArgumentNotValidException exception) {
    final Map<String, String> violationMap = new HashMap<>();

    final BindingResult bindingResult = exception.getBindingResult();
    for (final FieldError fieldError : bindingResult.getFieldErrors()) {
      final String paramName = fieldError.getField();
      final String message =
          Objects.requireNonNullElse(fieldError.getDefaultMessage(), "invalid value");
      violationMap.put(paramName, message);
    }

    return violationMap;
  }

  private Map<String, String> getParameterViolationMap(
      final HandlerMethodValidationException exception) {
    final Map<String, String> violationMap = new HashMap<>();

    for (final ParameterValidationResult result : exception.getParameterValidationResults()) {
      final String paramName =
          Objects.requireNonNullElse(result.getMethodParameter().getParameterName(), "parameter");
      for (final MessageSourceResolvable error : result.getResolvableErrors()) {
        final String message =
            Objects.requireNonNullElse(error.getDefaultMessage(), "invalid value");
        violationMap.put(paramName, message);
      }
    }

    return violationMap;
  }
}
