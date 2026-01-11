package com.hotello.common.service.impl;

import com.hotello.common.dto.email.EmailRequest;
import com.hotello.common.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Implementation of EmailService for sending emails
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.email.from}")
    private String fromEmail;

    @Value("${app.email.reply-to}")
    private String replyToEmail;

    public EmailServiceImpl(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Override
    public void sendSimpleEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            message.setReplyTo(replyToEmail);

            mailSender.send(message);
            logger.info("Simple email sent successfully to: {}", to);
        } catch (Exception e) {
            logger.error("Failed to send simple email to: {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // true = isHtml
            helper.setReplyTo(replyToEmail);

            mailSender.send(message);
            logger.info("HTML email sent successfully to: {}", to);
        } catch (MessagingException e) {
            logger.error("Failed to send HTML email to: {}", to, e);
            throw new RuntimeException("Failed to send HTML email", e);
        }
    }

    @Override
    public void sendEmail(EmailRequest emailRequest) {
        if (emailRequest.isHtml()) {
            sendHtmlEmail(emailRequest.getTo(), emailRequest.getSubject(), emailRequest.getContent());
        } else {
            sendSimpleEmail(emailRequest.getTo(), emailRequest.getSubject(), emailRequest.getContent());
        }
    }

    @Override
    public void sendBookingConfirmation(String to, String customerName, String bookingId,
            String hotelName, String checkIn, String checkOut,
            String roomType, String totalPrice, String hotelAddress, String hotelPhone,
            String checkInTime, String checkOutTime, String guestPhone) {
        String subject = "[HOTELLO] Thông tin đặt phòng tại " + hotelName + " - Mã đặt chỗ " + bookingId;
        String htmlContent = buildBookingConfirmationHtml(customerName, bookingId, hotelName,
                checkIn, checkOut, roomType, totalPrice, hotelAddress, hotelPhone, checkInTime, checkOutTime,
                guestPhone);
        sendHtmlEmail(to, subject, htmlContent);
    }

    @Override
    public void sendPasswordResetEmail(String to, String userName, String otp, int expiryMinutes) {
        String subject = "Password Reset Request - Hotello";
        String htmlContent = buildPasswordResetHtml(userName, otp, expiryMinutes);
        sendHtmlEmail(to, subject, htmlContent);
    }

    @Override
    public void sendWelcomeEmail(String to, String userName) {
        String subject = "Welcome to Hotello!";
        String htmlContent = buildWelcomeHtml(userName);
        sendHtmlEmail(to, subject, htmlContent);
    }

    // ========================================
    // HTML Email Templates
    // ========================================

    private String buildBookingConfirmationHtml(String customerName, String bookingId,
            String hotelName, String checkIn, String checkOut,
            String roomType, String totalPrice, String hotelAddress, String hotelPhone,
            String checkInTime, String checkOutTime, String guestPhone) {
        // Use custom times or defaults
        String displayCheckInTime = (checkInTime != null && !checkInTime.isEmpty()) ? checkInTime : "2:00 CH";
        String displayCheckOutTime = (checkOutTime != null && !checkOutTime.isEmpty()) ? checkOutTime : "12:00 CH";
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "  <meta charset='UTF-8'>" +
                "  <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "  <style>" +
                "    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Arial, sans-serif; margin: 0; padding: 0; background-color: #f5f5f5; }"
                +
                "    .container { max-width: 600px; margin: 20px auto; background-color: #ffffff; border-radius: 12px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }"
                +
                "    .header { background-color: #6b6b6b; color: white; padding: 10px 20px; text-align: center; font-size: 18px; font-weight: 500; }"
                +
                "    .content { background-color: #2d2d2d; color: white; padding: 10px; }" +
                "    .hotel-name { font-size: 18px; font-weight: 600; margin-bottom: 8px; }" +
                "    .date-range { font-size: 12px; color: #b0b0b0; margin-bottom: 15px; }" +
                "    .detail-section { margin-bottom: 20px; }" +
                "    .detail-row { display: flex; align-items: flex-start; margin-bottom: 20px; }" +
                "    .icon-wrapper { width: 40px; flex-shrink: 0; display: flex; align-items: center; justify-content: center; }"
                +
                "    .icon { width: 24px; height: 24px; background-color: #ffffff; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 14px; color: #2d2d2d; }"
                +
                "    .detail-content { flex: 1; }" +
                "    .detail-label { font-size: 12px; color: #b0b0b0; margin-bottom: 4px; }" +
                "    .detail-value { font-size: 16px; font-weight: 500; line-height: 1.4; }" +
                "    .detail-value-large { font-size: 20px; font-weight: 600; }" +
                "    .timeline { padding-left: 0; margin-left: 15px; }" +
                "    .timeline-item { position: relative; padding-bottom: 20px; }" +
                "    .timeline-item:last-child { padding-bottom: 0; }" +
                "    .info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-top: 10px; }" +
                "    .info-item { }" +
                "    .info-label { font-size: 12px; color: #b0b0b0; margin-bottom: 4px; }" +
                "    .info-value { font-size: 15px; font-weight: 500; }" +
                "    .footer { background-color: #f5f5f5; padding: 20px; text-align: center; color: #666; font-size: 12px; }"
                +
                "    .button-group { display: flex; gap: 20px; margin-top: 20px; }" +
                "    .button { flex: 1; padding: 12px; border-radius: 8px; text-align: center; text-decoration: none; font-weight: 500; font-size: 14px; display: block; }"
                +
                "    .button-primary { background-color: #5eb3e4; color: white; margin-right: 20px; }" +
                "    .button-secondary { background-color: #1a5f7a; color: white; }" +
                "  </style>" +
                "</head>" +
                "<body>" +
                "  <div class='container'>" +
                "    <div class='header'>" +
                "      Thông tin đặt chỗ" +
                "    </div>" +
                "    <div class='content'>" +
                "      <div class='hotel-name'>" + hotelName + "</div>" +
                "      <div class='date-range'>" + checkIn + " – " + checkOut + "</div>" +
                "      " +
                "      <div class='timeline'>" +
                "        <div class='timeline-item'>" +
                "          <div class='detail-label'>Thời gian nhận phòng bắt đầu lúc " + displayCheckInTime + "</div>"
                +
                "          <div class='detail-value-large'>" + checkIn + "</div>" +
                "        </div>" +
                "        <div class='timeline-item'>" +
                "          <div class='detail-label'>Trả phòng trước " + displayCheckOutTime + "</div>" +
                "          <div class='detail-value-large'>" + checkOut + "</div>" +
                "        </div>" +
                "      </div>" +
                "      " +
                "      <div class='detail-section'>" +
                "        <div class='detail-label'>Địa chỉ</div>" +
                "        <div class='detail-value'>"
                + (hotelAddress != null && !hotelAddress.isEmpty() ? hotelAddress
                        : "Địa chỉ khách sạn sẽ được cập nhật")
                + "</div>" +
                "      </div>" +
                "      " +
                "      <div class='info-grid'>" +
                "        <div class='info-item'>" +
                "          <div class='info-label'>Mã đặt phòng</div>" +
                "          <div class='info-value'>" + bookingId + "</div>" +
                "        </div>" +
                "        <div class='info-item'>" +
                "          <div class='info-label'>Điện thoại</div>" +
                "          <div class='info-value'>"
                + (guestPhone != null && !guestPhone.isEmpty() ? guestPhone : "+84 XXX XXX XXX") + "</div>" +
                "        </div>" +
                "      </div>" +
                "      " +
                "      <div >" +
                "        <div class='info-label'>Tên người đặt phòng</div>" +
                "        <div class='info-value'>" + customerName + "</div>" +
                "      </div>" +
                "      " +
                "      <div class='button-group'>" +
                "        <a href='https://www.google.com/maps/search/?api=1&query=" +
                URLEncoder.encode(hotelName, StandardCharsets.UTF_8) +
                "' class='button button-primary'>Chỉ đường</a>" +
                "        <a href='tel:"
                + (hotelPhone != null && !hotelPhone.isEmpty() ? hotelPhone.replaceAll("[^0-9+]", "") : "") +
                "' class='button button-secondary'>Gọi</a>" +
                "      </div>" +
                "    </div>" +
                "    <div class='footer'>" +
                "      <p>Đây là email tự động, vui lòng không trả lời.</p>" +
                "      <p>Nếu có thắc mắc, liên hệ với chúng tôi tại " + replyToEmail + "</p>" +
                "      <p>&copy; 2025 Hotello. All rights reserved.</p>" +
                "    </div>" +
                "  </div>" +
                "</body>" +
                "</html>";
    }

    private String buildPasswordResetHtml(String userName, String otp, int expiryMinutes) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "  <meta charset='UTF-8'>" +
                "  <style>" +
                "    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "    .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "    .header { background-color: #FF5722; color: white; padding: 20px; text-align: center; }" +
                "    .content { background-color: #f9f9f9; padding: 30px; }" +
                "    .otp-box { background-color: white; padding: 30px; margin: 20px 0; text-align: center; " +
                "              border: 2px dashed #FF5722; border-radius: 5px; }" +
                "    .otp-code { font-size: 32px; font-weight: bold; color: #FF5722; letter-spacing: 5px; }" +
                "    .warning { background-color: #fff3cd; padding: 15px; border-left: 4px solid #ffc107; margin: 20px 0; }"
                +
                "    .footer { text-align: center; padding: 20px; color: #777; font-size: 12px; }" +
                "  </style>" +
                "</head>" +
                "<body>" +
                "  <div class='container'>" +
                "    <div class='header'>" +
                "      <h1>🔐 Password Reset Request</h1>" +
                "    </div>" +
                "    <div class='content'>" +
                "      <h2>Hello " + userName + ",</h2>" +
                "      <p>We received a request to reset your password. Use the OTP code below to proceed:</p>" +
                "      <div class='otp-box'>" +
                "        <p style='margin: 0; color: #666;'>Your OTP Code</p>" +
                "        <div class='otp-code'>" + otp + "</div>" +
                "        <p style='margin: 10px 0 0 0; color: #666; font-size: 14px;'>Valid for " + expiryMinutes
                + " minutes</p>" +
                "      </div>" +
                "      <div class='warning'>" +
                "        <strong>⚠️ Security Notice:</strong> If you didn't request this password reset, " +
                "        please ignore this email and your password will remain unchanged." +
                "      </div>" +
                "    </div>" +
                "    <div class='footer'>" +
                "      <p>This is an automated email. Please do not reply.</p>" +
                "      <p>&copy; 2025 Hotello. All rights reserved.</p>" +
                "    </div>" +
                "  </div>" +
                "</body>" +
                "</html>";
    }

    private String buildWelcomeHtml(String userName) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "  <meta charset='UTF-8'>" +
                "  <style>" +
                "    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "    .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "    .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }" +
                "    .content { background-color: #f9f9f9; padding: 30px; }" +
                "    .features { background-color: white; padding: 20px; margin: 20px 0; border-radius: 5px; }" +
                "    .feature-item { padding: 10px 0; }" +
                "    .button { background-color: #4CAF50; color: white; padding: 12px 30px; text-decoration: none; " +
                "             border-radius: 5px; display: inline-block; margin: 20px 0; }" +
                "    .footer { text-align: center; padding: 20px; color: #777; font-size: 12px; }" +
                "  </style>" +
                "</head>" +
                "<body>" +
                "  <div class='container'>" +
                "    <div class='header'>" +
                "      <h1>🎉 Welcome to Hotello!</h1>" +
                "    </div>" +
                "    <div class='content'>" +
                "      <h2>Hello " + userName + ",</h2>" +
                "      <p>Welcome aboard! We're thrilled to have you join the Hotello community.</p>" +
                "      <div class='features'>" +
                "        <h3>What you can do:</h3>" +
                "        <div class='feature-item'>✓ Browse thousands of hotels worldwide</div>" +
                "        <div class='feature-item'>✓ Book rooms with best price guarantee</div>" +
                "        <div class='feature-item'>✓ Manage your bookings easily</div>" +
                "        <div class='feature-item'>✓ Earn rewards on every stay</div>" +
                "      </div>" +
                "      <p>Start exploring amazing hotels and plan your next adventure!</p>" +
                "      <center>" +
                "        <a href='#' class='button'>Start Exploring</a>" +
                "      </center>" +
                "    </div>" +
                "    <div class='footer'>" +
                "      <p>Need help? Contact us at " + replyToEmail + "</p>" +
                "      <p>&copy; 2025 Hotello. All rights reserved.</p>" +
                "    </div>" +
                "  </div>" +
                "</body>" +
                "</html>";
    }

    @Override
    public void sendOtpEmail(String to, String userName, String otpCode) {
        try {
            // Create Thymeleaf context with variables
            Context context = new Context();
            context.setVariable("name", userName);
            context.setVariable("otpCode", otpCode);

            // Process template
            String htmlContent = templateEngine.process("email/otp-verification", context);

            // Send email
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Mã xác thực tài khoản Hotello");
            helper.setText(htmlContent, true);
            helper.setReplyTo(replyToEmail);

            mailSender.send(message);
            logger.info("OTP email sent successfully to: {}", to);
        } catch (MessagingException e) {
            logger.error("Failed to send OTP email to: {}", to, e);
            throw new RuntimeException("Failed to send OTP email", e);
        }
    }
}
