package com.routeseeker.demo.dto;

import org.springframework.security.core.userdetails.UserDetails;

public class LoginResponse {
    private final String jwtToken;
    private final Long userId;

    public LoginResponse(String jwtToken, Long userId) {
        System.out.println("JWT Token: " + jwtToken);
        this.jwtToken = jwtToken;
        this.userId = userId;
    }

    public String getToken() {
        return this.jwtToken;
    }
    public Long getUserId() {
        return this.userId;
    }
}
