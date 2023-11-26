package com.github.mariocalin.blablakar.core.shared.web;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(ApiExceptionHandler.class);
    private static final String WRONG_PARAMETERS = "WRONG_PARAMETERS";

    @ExceptionHandler(value = {WrongParametersException.class})
    public ResponseEntity<ApiError> handleApiException(final WrongParametersException apiException) {
        logger.debug(apiException.getMessage(), apiException);
        final ApiError apiError = new ApiError(LocalDateTime.now(), apiException.getMessage(), WRONG_PARAMETERS, apiException.fields());
        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(value = {ConstraintViolationException.class})
    public ResponseEntity<ApiError> handleApiRequestException(final ConstraintViolationException ex) {
        logger.debug(ex.getMessage(), ex);
        final Map<String, String> violationMap = this.getParameterViolationMap(ex);
        final var apiError = new ApiError(LocalDateTime.now(), "wrong parameters", WRONG_PARAMETERS, violationMap);
        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(value = {IllegalArgumentException.class})
    public ResponseEntity<ApiError> handleIllegalArgumentException(final IllegalArgumentException ex) {
        logger.debug(ex.getMessage(), ex);
        return ResponseEntity.internalServerError().build();
    }

    @ExceptionHandler(value = {MethodArgumentNotValidException.class})
    public ResponseEntity<ApiError> handleMethodApiErrorResponseEntity(final MethodArgumentNotValidException ex) {
        logger.debug(ex.getMessage(), ex);
        final Map<String, String> violationMap = this.getParameterViolationMap(ex);
        final var apiError = new ApiError(LocalDateTime.now(), "wrong parameters", WRONG_PARAMETERS, violationMap);
        return ResponseEntity.badRequest().body(apiError);
    }

    private Map<String, String> getParameterViolationMap(final ConstraintViolationException exception) {
        final Map<String, String> violationMap = new HashMap<>();

        final Set<ConstraintViolation<?>> violations = exception.getConstraintViolations();
        for (final ConstraintViolation<?> violation : violations) {
            final String paramName = violation.getPropertyPath().toString();
            final String message = violation.getMessage();
            violationMap.put(paramName, message);
        }

        return violationMap;
    }

    private Map<String, String> getParameterViolationMap(final MethodArgumentNotValidException exception) {
        final Map<String, String> violationMap = new HashMap<>();

        final BindingResult bindingResult = exception.getBindingResult();
        for (final FieldError fieldError : bindingResult.getFieldErrors()) {
            final String paramName = fieldError.getField();
            final String message = fieldError.getDefaultMessage();
            violationMap.put(paramName, message);
        }

        return violationMap;
    }
}
