package com.sprint.bank.exception;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDateTime;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BankingException.class)
    public ResponseEntity<Map<String, Object>> bank(BankingException e) {
        return body(e.getStatus(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException e) {
        String m = e.getBindingResult().getFieldErrors().stream().map(FieldError::getDefaultMessage).findFirst().orElse("Invalid input");
        return body(HttpStatus.BAD_REQUEST, m);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> other(Exception e) {
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error");
    }

    private ResponseEntity<Map<String, Object>> body(HttpStatus s, String m) {
        Map<String, Object> x = new LinkedHashMap<>();
        x.put("timestamp", LocalDateTime.now());
        x.put("status", s.value());
        x.put("message", m);
        return ResponseEntity.status(s).body(x);
    }
}
