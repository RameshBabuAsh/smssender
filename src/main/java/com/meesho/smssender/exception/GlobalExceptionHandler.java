package com.meesho.smssender.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.meesho.smssender.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
          .getFieldErrors()
          .forEach(error ->
              errors.put(error.getField(), error.getDefaultMessage())
          );

        ErrorResponse response = new ErrorResponse(
                "FAILED",
                errors
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson() {
        return new ResponseEntity<>(
            new ErrorResponse("FAILED", Map.of("error", "Invalid JSON format")),
            HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(BlockedNumberException.class)
    public ResponseEntity<?> handleBlockedNumber(BlockedNumberException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(
                    Map.of(
                        "status", "FAILED",
                        "info", ex.getMessage()
                    )
                );
    }

}
