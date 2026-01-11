package com.hotello.androidclient.dto.auth;

/**
 * Login response DTO containing JWT tokens and user ID
 */
public class LoginResponse {
    private Integer userId;
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Long expiresIn;

    // Constructors
    public LoginResponse() {
    }

    // Getters
    public Integer getUserId() {
        return userId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    // Setters
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }
}
