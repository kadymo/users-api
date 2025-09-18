package com.backend.users.exceptions;

public class EmailExistsException extends RuntimeException {

    // Email already exists
    public EmailExistsException(String message) {
        super(message);
    }
}
