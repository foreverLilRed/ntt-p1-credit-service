package com.bank.credit.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Domain exception carrying an HTTP status for API translation.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    /**
     * Creates a business exception.
     *
     * @param message human-readable message
     * @param status  HTTP status to return
     */
    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
