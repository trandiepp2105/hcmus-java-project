package com.hotello.api.controller;

import com.hotello.common.dto.otp.OtpRequest;
import com.hotello.common.dto.otp.OtpResponse;
import com.hotello.common.dto.otp.OtpVerifyRequest;
import com.hotello.common.service.EmailService;
import com.hotello.common.service.OtpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for OTP operations
 */
@RestController
@RequestMapping("/api/otp")
@Tag(name = "OTP", description = "OTP generation and verification endpoints")
public class OtpController {
    
    private final OtpService otpService;
    private final EmailService emailService;
    
    public OtpController(OtpService otpService, EmailService emailService) {
        this.otpService = otpService;
        this.emailService = emailService;
    }
    
    /**
     * Generate OTP and send via email
     * 
     * POST /api/otp/generate
     * Body: { "email": "user@example.com" }
     */
    @PostMapping("/generate")
    @Operation(summary = "Generate OTP", description = "Generate 6-digit OTP and send to email (expires in 3 minutes)")
    public ResponseEntity<OtpResponse> generateOtp(@Valid @RequestBody OtpRequest request) {
        String email = request.getEmail();
        
        // Check if OTP already exists
        if (otpService.hasOtp(email)) {
            Long ttl = otpService.getOtpTtl(email);
            return ResponseEntity.badRequest()
                    .body(OtpResponse.error("OTP already sent. Please wait " + ttl + " seconds before requesting again."));
        }
        
        // Generate OTP
        String otp = otpService.generateOtp(email);
        
        // Send OTP via email
        try {
            emailService.sendOtpEmail(email, extractName(email), otp);
        } catch (Exception e) {
            // If email fails, delete OTP from cache
            otpService.deleteOtp(email);
            return ResponseEntity.internalServerError()
                    .body(OtpResponse.error("Failed to send OTP email: " + e.getMessage()));
        }
        
        return ResponseEntity.ok(
                OtpResponse.success("OTP sent to email successfully", email, 180L)
        );
    }
    
    /**
     * Verify OTP code
     * 
     * POST /api/otp/verify
     * Body: { "email": "user@example.com", "otpCode": "123456" }
     */
    @PostMapping("/verify")
    @Operation(summary = "Verify OTP", description = "Verify OTP code for email")
    public ResponseEntity<OtpResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        boolean isValid = otpService.verifyOtp(request.getEmail(), request.getOtpCode());
        
        if (isValid) {
            return ResponseEntity.ok(
                    OtpResponse.success("OTP verified successfully")
            );
        } else {
            return ResponseEntity.badRequest()
                    .body(OtpResponse.error("Invalid or expired OTP"));
        }
    }
    
    /**
     * Extract name from email (part before @)
     * Example: john.doe@example.com -> john.doe
     */
    private String extractName(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            return email.substring(0, atIndex);
        }
        return "User";
    }
}
