package com.intelligence.exception.handler;

import com.intelligence.exception.ApplicationException;
import com.intelligence.model.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.intelligence.utils.Utility.errorObject;

@RestControllerAdvice
public class ApplicationExceptionHandler {

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ApiResponse<Object>> handleTechnicalException(ApplicationException exception) {
        ApiResponse<Object> response = errorObject(exception.getMessage(), exception.getErrorCode());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
