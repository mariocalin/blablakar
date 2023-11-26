package com.github.mariocalin.blablakar.core.shared.web;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Collections;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApiExceptionHandlerTest {

    @Mock
    private ConstraintViolationException constraintViolationException;

    @Mock
    private MethodArgumentNotValidException methodArgumentNotValidException;

    @InjectMocks
    private ApiExceptionHandler apiExceptionHandler;

    @Test
    void handleWrongParametersException() {
        final WrongParametersException apiException = new WrongParametersException("Test reason" , Collections.emptyMap());
        final ResponseEntity<ApiError> responseEntity = apiExceptionHandler.handleApiException(apiException);

        assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
        assertEquals("WRONG_PARAMETERS" , responseEntity.getBody().type());
    }

    @Test
    void handleApiRequestException() {
        final ConstraintViolation<?> constraintViolation = mock(ConstraintViolation.class);
        final Path propertyPath = mock(Path.class);

        when(propertyPath.toString()).thenReturn("fieldName");
        when(constraintViolation.getPropertyPath()).thenReturn(propertyPath);

        when(constraintViolationException.getConstraintViolations()).thenReturn(Collections.singleton(constraintViolation));
        final ResponseEntity<ApiError> responseEntity = apiExceptionHandler.handleApiRequestException(constraintViolationException);

        assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
        assertEquals("WRONG_PARAMETERS" , Objects.requireNonNull(responseEntity.getBody()).type());
    }

    @Test
    void handleIllegalArgumentException() {
        final IllegalArgumentException illegalArgumentException = new IllegalArgumentException("Test exception");
        final ResponseEntity<ApiError> responseEntity = apiExceptionHandler.handleIllegalArgumentException(illegalArgumentException);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, responseEntity.getStatusCode());
    }

    @Test
    void handleMethodApiErrorResponseEntity() {
        final BindingResult bindingResult = mock(BindingResult.class);
        final FieldError fieldError = new FieldError("objectName" , "fieldName" , "error message");

        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));
        when(methodArgumentNotValidException.getBindingResult()).thenReturn(bindingResult);

        final ResponseEntity<ApiError> responseEntity =
                apiExceptionHandler.handleMethodApiErrorResponseEntity(methodArgumentNotValidException);

        assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
        assertEquals("WRONG_PARAMETERS" , Objects.requireNonNull(responseEntity.getBody()).type());
    }
}