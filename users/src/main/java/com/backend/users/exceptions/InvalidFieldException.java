package com.backend.users.exceptions;

public class InvalidFieldException extends RuntimeException {

    // Invalid field value
    public InvalidFieldException(String message) {
        super(message);
    }
}
