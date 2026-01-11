package com.hotello.common.service.impl;

import com.hotello.common.service.OtpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

/**
 * Implementation of OTP service using Redis cache
 * - OTP expires in 3 minutes (180 seconds)
 * - Email is hashed with SHA-256 to create Redis key
 * - OTP is 6-digit numeric code
 */
@Service
public class OtpServiceImpl implements OtpService {
    
    private static final Logger logger = LoggerFactory.getLogger(OtpServiceImpl.class);
    
    private static final String OTP_PREFIX = "otp:";
    private static final long OTP_EXPIRY_SECONDS = 180; // 3 minutes
    
    private final RedisTemplate<String, String> redisTemplate;
    private final SecureRandom secureRandom;
    
    public OtpServiceImpl(@Qualifier("otpRedisTemplate") RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.secureRandom = new SecureRandom();
    }
    
    @Override
    public String generateOtp(String email) {
        try {
            // Generate 6-digit OTP
            String otp = String.format("%06d", secureRandom.nextInt(1000000));
            
            // Hash email to create Redis key
            String key = createRedisKey(email);
            
            // Store in Redis with 3 minutes TTL
            redisTemplate.opsForValue().set(key, otp, OTP_EXPIRY_SECONDS, TimeUnit.SECONDS);
            
            logger.info("OTP generated for email: {} (key: {})", maskEmail(email), key);
            return otp;
        } catch (Exception e) {
            logger.error("Failed to generate OTP for email: {}", maskEmail(email), e);
            throw new RuntimeException("Failed to generate OTP", e);
        }
    }
    
    @Override
    public boolean verifyOtp(String email, String otpCode) {
        try {
            String key = createRedisKey(email);
            String storedOtp = redisTemplate.opsForValue().get(key);
            
            if (storedOtp == null) {
                logger.warn("OTP not found or expired for email: {}", maskEmail(email));
                return false;
            }
            
            boolean isValid = storedOtp.equals(otpCode);
            
            if (isValid) {
                logger.info("OTP verified successfully for email: {}", maskEmail(email));
                // Auto-delete after successful verification
                deleteOtp(email);
            } else {
                logger.warn("Invalid OTP attempt for email: {}", maskEmail(email));
            }
            
            return isValid;
        } catch (Exception e) {
            logger.error("Failed to verify OTP for email: {}", maskEmail(email), e);
            return false;
        }
    }
    
    @Override
    public boolean deleteOtp(String email) {
        try {
            String key = createRedisKey(email);
            Boolean deleted = redisTemplate.delete(key);
            
            if (Boolean.TRUE.equals(deleted)) {
                logger.info("OTP deleted for email: {}", maskEmail(email));
                return true;
            } else {
                logger.warn("OTP not found for deletion, email: {}", maskEmail(email));
                return false;
            }
        } catch (Exception e) {
            logger.error("Failed to delete OTP for email: {}", maskEmail(email), e);
            return false;
        }
    }
    
    @Override
    public Long getOtpTtl(String email) {
        try {
            String key = createRedisKey(email);
            Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            
            if (ttl != null && ttl > 0) {
                logger.debug("OTP TTL for email {}: {} seconds", maskEmail(email), ttl);
            }
            
            return ttl;
        } catch (Exception e) {
            logger.error("Failed to get OTP TTL for email: {}", maskEmail(email), e);
            return -1L;
        }
    }
    
    @Override
    public boolean hasOtp(String email) {
        try {
            String key = createRedisKey(email);
            Boolean exists = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            logger.error("Failed to check OTP existence for email: {}", maskEmail(email), e);
            return false;
        }
    }
    
    /**
     * Create Redis key by hashing email with SHA-256
     * 
     * @param email the email address
     * @return hashed key with prefix "otp:"
     */
    private String createRedisKey(String email) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(email.toLowerCase().trim().getBytes(StandardCharsets.UTF_8));
            
            // Convert to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return OTP_PREFIX + hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.error("SHA-256 algorithm not found", e);
            throw new RuntimeException("Failed to hash email", e);
        }
    }
    
    /**
     * Mask email for logging (show only first 3 chars and domain)
     * Example: john.doe@example.com -> joh***@example.com
     * 
     * @param email the email to mask
     * @return masked email
     */
    private String maskEmail(String email) {
        if (email == null || email.length() < 5) {
            return "***";
        }
        
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            String prefix = email.substring(0, Math.min(3, atIndex));
            String domain = email.substring(atIndex);
            return prefix + "***" + domain;
        }
        
        return email.substring(0, 3) + "***";
    }
}
