package com.routeseeker.demo.exceptions;

public class UserNotFound extends RuntimeException {
    public UserNotFound(Long userId) {
        super("User not found with id " + userId);
    }
    public UserNotFound() {
        super("User not found");
    }
}
