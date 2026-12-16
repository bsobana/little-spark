package com.earringboutique.dto;

import com.earringboutique.model.Role;

public class AuthResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private Long expiresInMinutes;
    private Long userId;
    private String name;
    private String email;
    private Role role;
    private String message;

    public AuthResponse() {
    }

    public AuthResponse(String accessToken, long expiresInMinutes, Long userId,
                        String name, String email, Role role) {
        this.accessToken = accessToken;
        this.expiresInMinutes = expiresInMinutes;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getExpiresInMinutes() {
        return expiresInMinutes;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
