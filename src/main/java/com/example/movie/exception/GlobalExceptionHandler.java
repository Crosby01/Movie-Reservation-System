
package com.example.movie.exception;

import com.example.movie.dto.response.ApiErrorResponse;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiErrorResponse> handleValidation(
                        MethodArgumentNotValidException exception) {

                Map<String, String> errors = exception.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .collect(Collectors.toMap(
                                                error -> error.getField(),
                                                error -> error.getDefaultMessage(),
                                                (first, second) -> first,
                                                LinkedHashMap::new));

                return buildResponse(
                                HttpStatus.BAD_REQUEST,
                                "Validation failed",
                                errors);
        }

        @ExceptionHandler(AuthenticationException.class)
        public ResponseEntity<ApiErrorResponse> handleAuthentication(
                        AuthenticationException exception) {

                return buildResponse(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password",
                                Map.of());
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ApiErrorResponse> handleBadRequest(
                        IllegalArgumentException exception) {

                return buildResponse(
                                HttpStatus.CONFLICT,
                                exception.getMessage(),
                                Map.of());
        }

        @ExceptionHandler(NoSuchElementException.class)
        public ResponseEntity<ApiErrorResponse> handleNotFound(
                        NoSuchElementException exception) {

                return buildResponse(
                                HttpStatus.NOT_FOUND,
                                exception.getMessage(),
                                Map.of());
        }

        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<ApiErrorResponse> handleConflict(
                        IllegalStateException exception) {

                return buildResponse(
                                HttpStatus.CONFLICT,
                                exception.getMessage(),
                                Map.of());
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ApiErrorResponse> handleDataIntegrityViolation(
                        DataIntegrityViolationException exception) {

                if (hasSqlState(exception, "23P01")) {
                        return buildResponse(
                                        HttpStatus.CONFLICT,
                                        "This auditorium already has an overlapping screening",
                                        Map.of());
                }

                return buildResponse(
                                HttpStatus.CONFLICT,
                                "The operation violates a database constraint",
                                Map.of());
        }

        private boolean hasSqlState(Throwable exception, String expectedState) {

                Throwable current = exception;

                while (current != null) {

                        if (current instanceof SQLException sqlException
                                        && expectedState.equals(sqlException.getSQLState())) {
                                return true;
                        }

                        current = current.getCause();
                }

                return false;
        }

        private ResponseEntity<ApiErrorResponse> buildResponse(
                        HttpStatus status,
                        String message,
                        Map<String, String> details) {

                ApiErrorResponse response = new ApiErrorResponse(
                                Instant.now(),
                                status.value(),
                                status.getReasonPhrase(),
                                message,
                                details);

                return ResponseEntity.status(status).body(response);
        }
}
