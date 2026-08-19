package com.discover.schoolfee.identity.application;

public class UserNotFoundException
        extends RuntimeException {

    public UserNotFoundException(Long id) {
        super("User not found: " + id);
    }
}