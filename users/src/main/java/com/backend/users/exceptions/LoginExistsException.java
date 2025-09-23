package com.backend.users.exceptions;

public class LoginExistsException extends RuntimeException {

    // Login already exists
    public LoginExistsException(String message) {
        super(message);
    }
}
