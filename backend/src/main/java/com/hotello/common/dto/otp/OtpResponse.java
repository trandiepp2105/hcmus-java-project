package com.hotello.common.dto.otp;

/**
 * DTO for OTP response
 */
public class OtpResponse {
    
    private boolean success;
    private String message;
    private String email;
    private Long expiresInSeconds;
    
    // Constructors
    public OtpResponse() {}
    
    public OtpResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    
    public OtpResponse(boolean success, String message, String email, Long expiresInSeconds) {
        this.success = success;
        this.message = message;
        this.email = email;
        this.expiresInSeconds = expiresInSeconds;
    }
    
    // Static factory methods
    public static OtpResponse success(String message, String email, Long expiresInSeconds) {
        return new OtpResponse(true, message, email, expiresInSeconds);
    }
    
    public static OtpResponse success(String message) {
        return new OtpResponse(true, message);
    }
    
    public static OtpResponse error(String message) {
        return new OtpResponse(false, message);
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Long getExpiresInSeconds() {
        return expiresInSeconds;
    }
    
    public void setExpiresInSeconds(Long expiresInSeconds) {
        this.expiresInSeconds = expiresInSeconds;
    }
    
    @Override
    public String toString() {
        return "OtpResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", email='" + email + '\'' +
                ", expiresInSeconds=" + expiresInSeconds +
                '}';
    }
}
