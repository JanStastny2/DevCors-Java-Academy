package com.devcors.javaacademy.lesson6.error;

import com.devcors.javaacademy.lesson6.error.exception.BaseException;
import com.devcors.javaacademy.lesson6.error.model.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(AuthenticationException ex,
                                                             HttpServletRequest request) {
        ErrorResponse errorResponse = new ErrorResponse()
                .setErrorCode("UNAUTHORIZED")
                .setStatus(HttpStatus.UNAUTHORIZED.value())
                .setMessage(ex.getMessage())
                .setTimestamp(OffsetDateTime.now())
                .setPath(request.getRequestURI());

        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex,
                                                             HttpServletRequest request) {
        ErrorResponse errorResponse = new ErrorResponse()
                .setErrorCode("FORBIDDEN")
                .setStatus(HttpStatus.FORBIDDEN.value())
                .setMessage("You do not have permission to access this resource.")
                .setTimestamp(OffsetDateTime.now())
                .setPath(request.getRequestURI());

        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBaseException(BaseException ex,
                                                             HttpServletRequest request) {
        ErrorResponse errorResponse = new ErrorResponse()
                .setErrorCode(ex.getErrorCode())
                .setStatus(ex.getStatus().value())
                .setMessage(ex.getMessage())
                .setTimestamp(OffsetDateTime.now())
                .setPath(request.getRequestURI());

        return new ResponseEntity<>(errorResponse, ex.getStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();

            errors.put(fieldName, errorMessage);
        });

        ErrorResponse errorResponse = new ErrorResponse()
                .setErrorCode(HttpStatus.BAD_REQUEST.name())
                .setStatus(HttpStatus.BAD_REQUEST.value())
                .setMessage("Validation errors: %s".formatted(errors))
                .setTimestamp(OffsetDateTime.now())
                .setPath(request.getRequestURI());

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handException(Exception ex, HttpServletRequest request) {

        log.error("Unhandled exception occurred at {}: ", request.getRequestURI(), ex);

        return new ErrorResponse()
                .setErrorCode(HttpStatus.INTERNAL_SERVER_ERROR.name())
                .setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .setMessage("Server has encountered an error while processing the request")
                .setTimestamp(OffsetDateTime.now())
                .setPath(request.getRequestURI());
    }
}
