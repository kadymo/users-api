package com.backend.users.exceptions;

public class UserNotFoundException extends RuntimeException {

    // User not found
    public UserNotFoundException(String message) {
        super(message);
    }
}
