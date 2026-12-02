package com.example.expenseapproval.website.exception;

import org.springframework.http.HttpStatus;

/** A business error with an HTTP status and a message for the user. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
