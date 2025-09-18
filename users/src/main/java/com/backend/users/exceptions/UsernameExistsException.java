package com.backend.users.exceptions;

public class UsernameExistsException extends RuntimeException {

    // Username already exists
    public UsernameExistsException(String message) {
        super(message);
    }
}
