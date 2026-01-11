package com.hotello.androidclient.dto.otp;

/**
 * DTO for OTP verification request
 */
public class OtpVerifyRequest {
    private String email;
    private String otpCode;

    public OtpVerifyRequest(String email, String otpCode) {
        this.email = email;
        this.otpCode = otpCode;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOtpCode() {
        return otpCode;
    }

    public void setOtpCode(String otpCode) {
        this.otpCode = otpCode;
    }
}
