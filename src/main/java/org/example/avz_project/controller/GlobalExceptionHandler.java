package org.example.avz_project.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String dbMessage = ex.getMostSpecificCause().getMessage();

        if (dbMessage != null && dbMessage.contains("violates foreign key constraint")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Error: Operation failed - Cannot delete this record because it is currently in use.");
        }
        if (dbMessage != null && dbMessage.contains("violates unique constraint")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Error: Data conflict - A record with this unique value already exists.");
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).body("Error: Database error - " + dbMessage);
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<String> handleBusinessLogicExceptions(RuntimeException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}