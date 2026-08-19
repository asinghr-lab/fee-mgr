package com.discover.schoolfee.identity.web;

import com.discover.schoolfee.identity.application.DuplicateUsernameException;
import com.discover.schoolfee.identity.application.UserNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateUsernameException.class)
    public ResponseEntity<?> duplicateUsername(
            DuplicateUsernameException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(error(
                        "DUPLICATE_USERNAME",
                        ex.getMessage()));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<?> userNotFound(
            UserNotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error(
                        "USER_NOT_FOUND",
                        ex.getMessage()));
    }


    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> illegalArgument(
            IllegalArgumentException ex) {

        return ResponseEntity
                .badRequest()
                .body(error(
                        "INVALID_REQUEST",
                        ex.getMessage()));
    }

    private Map<String, Object> error(
            String code,
            String message) {

        return Map.of(
                "timestamp",
                LocalDateTime.now(),
                "code",
                code,
                "message",
                message);
    }
}