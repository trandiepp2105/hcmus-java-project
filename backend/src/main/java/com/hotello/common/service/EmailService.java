package com.hotello.common.service;

import com.hotello.common.dto.email.EmailRequest;

/**
 * Email service interface for sending emails
 */
public interface EmailService {

    /**
     * Send a simple text email
     * 
     * @param to      recipient email address
     * @param subject email subject
     * @param text    email body (plain text)
     */
    void sendSimpleEmail(String to, String subject, String text);

    /**
     * Send an HTML email
     * 
     * @param to          recipient email address
     * @param subject     email subject
     * @param htmlContent email body (HTML)
     */
    void sendHtmlEmail(String to, String subject, String htmlContent);

    /**
     * Send email using EmailRequest DTO
     * 
     * @param emailRequest email request data
     */
    void sendEmail(EmailRequest emailRequest);

    /**
     * Send booking confirmation email
     * 
     * @param to           recipient email
     * @param customerName customer name
     * @param bookingId    booking ID
     * @param hotelName    hotel name
     * @param checkIn      check-in date
     * @param checkOut     check-out date
     * @param roomType     room type
     * @param totalPrice   total price
     * @param hotelAddress hotel address
     * @param hotelPhone   hotel phone number
     * @param checkInTime  check-in time
     * @param checkOutTime check-out time
     * @param guestPhone   guest phone number
     */
    void sendBookingConfirmation(String to, String customerName, String bookingId,
            String hotelName, String checkIn, String checkOut,
            String roomType, String totalPrice, String hotelAddress, String hotelPhone,
            String checkInTime, String checkOutTime, String guestPhone);

    /**
     * Send password reset email with OTP
     * 
     * @param to            recipient email
     * @param userName      user name
     * @param otp           one-time password
     * @param expiryMinutes OTP expiry time in minutes
     */
    void sendPasswordResetEmail(String to, String userName, String otp, int expiryMinutes);

    /**
     * Send welcome email to new users
     * 
     * @param to       recipient email
     * @param userName user name
     */
    void sendWelcomeEmail(String to, String userName);

    /**
     * Send OTP verification email using Thymeleaf template
     * 
     * @param to       recipient email
     * @param userName user name
     * @param otpCode  OTP code (6 digits)
     */
    void sendOtpEmail(String to, String userName, String otpCode);
}
