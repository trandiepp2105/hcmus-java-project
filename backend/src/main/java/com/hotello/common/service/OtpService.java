package com.hotello.common.service;

/**
 * Service interface for OTP management with Redis
 */
public interface OtpService {
    
    /**
     * Generate and store OTP for email verification
     * 
     * @param email the email address to generate OTP for
     * @return the generated 6-digit OTP code
     */
    String generateOtp(String email);
    
    /**
     * Verify OTP code against stored value
     * 
     * @param email the email address
     * @param otpCode the OTP code to verify
     * @return true if OTP is valid and matches, false otherwise
     */
    boolean verifyOtp(String email, String otpCode);
    
    /**
     * Delete OTP from cache
     * 
     * @param email the email address
     * @return true if OTP was deleted, false if not found
     */
    boolean deleteOtp(String email);
    
    /**
     * Get remaining TTL (Time To Live) for OTP
     * 
     * @param email the email address
     * @return remaining seconds, or -1 if not found, -2 if no expiry
     */
    Long getOtpTtl(String email);
    
    /**
     * Check if OTP exists for email
     * 
     * @param email the email address
     * @return true if OTP exists, false otherwise
     */
    boolean hasOtp(String email);
}
