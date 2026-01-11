package com.hotello.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception to be thrown when a client request violates a business rule 
 * that prevents the operation, resulting in a 400 Bad Request.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST) 
public class OperationNotAllowedException extends RuntimeException {
    
    public OperationNotAllowedException(String message) {
        super(message);
    }

    public OperationNotAllowedException(String message, Throwable cause) {
        super(message, cause);
    }
}