package com.hotello.api.controller;

import com.hotello.common.dto.email.EmailRequest;
import com.hotello.common.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for email operations
 */
@RestController
@RequestMapping("/api/emails")
@Tag(name = "Email", description = "Email sending endpoints")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    @Operation(summary = "Send email", description = "Send a simple or HTML email")
    public ResponseEntity<Map<String, String>> sendEmail(@Valid @RequestBody EmailRequest emailRequest) {
        emailService.sendEmail(emailRequest);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Email sent successfully");
        response.put("to", emailRequest.getTo());
        response.put("subject", emailRequest.getSubject());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/send/booking-confirmation")
    @Operation(summary = "Send booking confirmation email")
    public ResponseEntity<Map<String, String>> sendBookingConfirmation(
            @RequestParam String to,
            @RequestParam String customerName,
            @RequestParam String bookingId,
            @RequestParam String hotelName,
            @RequestParam String checkIn,
            @RequestParam String checkOut,
            @RequestParam String roomType,
            @RequestParam String totalPrice,
            @RequestParam(required = false, defaultValue = "") String hotelAddress,
            @RequestParam(required = false, defaultValue = "") String hotelPhone,
            @RequestParam(required = false, defaultValue = "") String checkInTime,
            @RequestParam(required = false, defaultValue = "") String checkOutTime,
            @RequestParam(required = false, defaultValue = "") String guestPhone) {

        emailService.sendBookingConfirmation(to, customerName, bookingId,
                hotelName, checkIn, checkOut, roomType, totalPrice, hotelAddress, hotelPhone, checkInTime,
                checkOutTime, guestPhone);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Booking confirmation email sent successfully");
        response.put("to", to);
        response.put("bookingId", bookingId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/send/password-reset")
    @Operation(summary = "Send password reset email with OTP")
    public ResponseEntity<Map<String, String>> sendPasswordReset(
            @RequestParam String to,
            @RequestParam String userName,
            @RequestParam String otp,
            @RequestParam(defaultValue = "10") int expiryMinutes) {

        emailService.sendPasswordResetEmail(to, userName, otp, expiryMinutes);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password reset email sent successfully");
        response.put("to", to);
        response.put("expiryMinutes", String.valueOf(expiryMinutes));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/send/welcome")
    @Operation(summary = "Send welcome email to new user")
    public ResponseEntity<Map<String, String>> sendWelcome(
            @RequestParam String to,
            @RequestParam String userName) {

        emailService.sendWelcomeEmail(to, userName);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Welcome email sent successfully");
        response.put("to", to);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/test")
    @Operation(summary = "Test email configuration")
    public ResponseEntity<Map<String, String>> testEmail(@RequestParam String to) {
        emailService.sendSimpleEmail(to, "Test Email from Hotello",
                "This is a test email. If you receive this, your email configuration is working correctly!");

        Map<String, String> response = new HashMap<>();
        response.put("message", "Test email sent successfully");
        response.put("to", to);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/send/otp")
    @Operation(summary = "Send OTP verification email (Thymeleaf template)")
    public ResponseEntity<Map<String, String>> sendOtp(
            @RequestParam String to,
            @RequestParam String userName,
            @RequestParam String otpCode) {

        emailService.sendOtpEmail(to, userName, otpCode);

        Map<String, String> response = new HashMap<>();
        response.put("message", "OTP email sent successfully");
        response.put("to", to);
        response.put("otpCode", otpCode);

        return ResponseEntity.ok(response);
    }
}
