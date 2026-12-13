package com.roombooking.dto.auth;

public class AuthResponse {
    private  final String token;
    private final String tokenType = "Bearer";
    private final  String userId;
    private final String name;
    private final String email;
    private final String role;

    public AuthResponse(String token, String userId, String name, String email, String role) {
        this.token = token;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getToken() { return token; }
    public String getTokenType() { return tokenType; }
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}
