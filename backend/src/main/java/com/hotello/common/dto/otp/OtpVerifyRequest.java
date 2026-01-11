package com.hotello.common.dto.otp;

/**
 * DTO for OTP verification request
 */
public class OtpVerifyRequest {
    
    private String email;
    private String otpCode;
    
    // Constructors
    public OtpVerifyRequest() {}
    
    public OtpVerifyRequest(String email, String otpCode) {
        this.email = email;
        this.otpCode = otpCode;
    }
    
    // Getters and Setters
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
    
    @Override
    public String toString() {
        return "OtpVerifyRequest{" +
                "email='" + email + '\'' +
                ", otpCode='[PROTECTED]'" +
                '}';
    }
}
