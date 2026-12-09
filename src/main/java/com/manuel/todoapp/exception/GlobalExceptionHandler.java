package com.manuel.todoapp.exception;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.manuel.todoapp.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String message,
            Map<String, String> errors) {
        Instant timestamp = Instant.now();

        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), message, timestamp, errors));
    }

    private String acceptedValues(Class<?> enumClass) {
        return Arrays.stream(enumClass.getEnumConstants())
                .map(Object::toString)
                .collect(Collectors.joining(", "));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials() {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Invalid email or password", null);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(DuplicateResourceException ex) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        List<FieldError> fieldErrors = ex.getFieldErrors();

        for (FieldError fieldError : fieldErrors) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid request body", errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMessageNotReadable(HttpMessageNotReadableException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = "Malformed request body";

        if (ex.getCause() instanceof InvalidFormatException invalidFormat && !invalidFormat.getPath().isEmpty()) {
            Map<String, String> errors = new HashMap<>();

            String rejectedValue = invalidFormat.getValue().toString();

            int lastIndex = invalidFormat.getPath().size() - 1;
            String fieldName = invalidFormat.getPath().get(lastIndex).getFieldName();

            String errorMessage = "Invalid value '" + rejectedValue + "'.";

            if (invalidFormat.getTargetType().isEnum()) {
                String acceptedValues = acceptedValues(invalidFormat.getTargetType());
                errorMessage += " Accepted values: " + acceptedValues;
            } else if (invalidFormat.getTargetType() == LocalDateTime.class) {
                // dueDate is a LocalDateTime. Update this branch if its type changes.
                errorMessage += " Expected format: '2026-12-01T18:00:00'";
            }

            errors.put(fieldName, errorMessage);

            return buildErrorResponse(status, message, errors);
        }
        return buildErrorResponse(status, message, null);
    }

    @ExceptionHandler(InvalidSortPropertyException.class)
    public ResponseEntity<ErrorResponse> handleInvalidSortProperty(InvalidSortPropertyException ex) {
        Map<String, String> errors = new HashMap<>();

        String message = "Invalid request parameters";

        errors.put("sort", "Invalid value '" + ex.getProperty() + "'");

        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, errors);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequestParameter(MethodArgumentTypeMismatchException ex) {
        Map<String, String> errors = new HashMap<>();

        String message = "Invalid request parameters";

        String errorMessage = "Invalid value '" + ex.getValue() + "'.";
        String errorKey = ex.getName();

        if (ex.getRequiredType() != null && ex.getRequiredType().isEnum()) {
            String acceptedValues = acceptedValues(ex.getRequiredType());
            errorMessage += " Accepted values: " + acceptedValues;
        }

        errors.put(errorKey, errorMessage);

        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, errors);
    }
}