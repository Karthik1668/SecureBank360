package com.karthik.securebank360.dto;

public class JwtResponse {
    private final String token;
    private final UserResponse user;

    public JwtResponse(String token, UserResponse user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() { return token; }
    public UserResponse getUser() { return user; }
}