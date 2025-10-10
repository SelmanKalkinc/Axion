package com.axion.user.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

// AI Generated
@ControllerAdvice
public class UserExceptionHandler {

    @ExceptionHandler(UserException.class)
    public ResponseEntity<UserApiError> handleUserException(UserException ex, HttpServletRequest request) {
        UserApiError error = new UserApiError(
                ex.getErrorCode().getCode(),
                ex.getErrorCode().getMessage(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(error, HttpStatus.valueOf(ex.getErrorCode().getCode()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<UserApiError> handleGenericException(Exception ex, HttpServletRequest request) {
        UserApiError error = new UserApiError(
                500,
                "Internal Server Error",
                ex.getMessage() != null ? ex.getMessage() : "Something went wrong",
                request.getRequestURI()
        );
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

