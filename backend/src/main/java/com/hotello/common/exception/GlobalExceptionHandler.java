package com.hotello.common.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import com.hotello.common.dto.response.ErrorResponse;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

        /**
         * Xử lý ResourceNotFoundException
         */
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
                        ResourceNotFoundException ex) {
                log.warn("Resource not found: {}", ex.getMessage());
                ErrorResponse response = ErrorResponse.builder()
                                .status(HttpStatus.NOT_FOUND.value())
                                .message(ex.getMessage())
                                .errorCode("RESOURCE_NOT_FOUND")
                                .timestamp(LocalDateTime.now())
                                .build();
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        /**
         * Xử lý InvalidDataException
         */
        @ExceptionHandler(InvalidDataException.class)
        public ResponseEntity<ErrorResponse> handleInvalidDataException(
                        InvalidDataException ex) {
                log.warn("Invalid data: {}", ex.getMessage());
                ErrorResponse response = ErrorResponse.builder()
                                .status(HttpStatus.BAD_REQUEST.value())
                                .message(ex.getMessage())
                                .errorCode("INVALID_DATA")
                                .timestamp(LocalDateTime.now())
                                .build();
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        /**
         * Xử lý MethodArgumentNotValidException (validation error)
         */
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidationException(
                        MethodArgumentNotValidException ex) {
                Map<String, String> errors = new HashMap<>();
                ex.getBindingResult().getFieldErrors()
                                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
                log.warn("Validation error: {}", errors);
                ErrorResponse response = ErrorResponse.builder()
                                .status(HttpStatus.BAD_REQUEST.value())
                                .message("Validation failed")
                                .errorCode("VALIDATION_ERROR")
                                .details(errors)
                                .timestamp(LocalDateTime.now())
                                .build();
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        /**
         * Xử lý NoHandlerFoundException (404 Not Found)
         */
        @ExceptionHandler(NoHandlerFoundException.class)
        public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(
                        NoHandlerFoundException ex) {
                log.warn("Endpoint not found: {} {}", ex.getHttpMethod(), ex.getRequestURL());
                ErrorResponse response = ErrorResponse.builder()
                                .status(HttpStatus.NOT_FOUND.value())
                                .message("Endpoint not found")
                                .errorCode("ENDPOINT_NOT_FOUND")
                                .path(ex.getRequestURL())
                                .timestamp(LocalDateTime.now())
                                .build();
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        /**
         * Xử lý tất cả exception khác (generic exception handler)
         */
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
                log.error("Unexpected error occurred", ex);
                ErrorResponse response = ErrorResponse.builder()
                                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                                .message("An unexpected error occurred. Please try again later.")
                                .errorCode("INTERNAL_SERVER_ERROR")
                                .timestamp(LocalDateTime.now())
                                .build();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
}
