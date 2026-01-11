package com.hotello.androidclient.dto.otp;

/**
 * DTO for OTP generation request
 */
public class OtpRequest {
    private String email;

    public OtpRequest(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
