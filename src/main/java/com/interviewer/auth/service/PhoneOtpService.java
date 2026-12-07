package com.interviewer.auth.service;

import com.interviewer.common.exception.BadRequestException;
import com.interviewer.common.exception.ResourceNotFoundException;
import com.interviewer.user.entity.UserEntity;
import com.interviewer.user.repository.UserRepository;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PhoneOtpService {

    private static final Logger log = LoggerFactory.getLogger(PhoneOtpService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Duration OTP_TTL = Duration.ofMinutes(5);
    private static final Duration COOLDOWN_TTL = Duration.ofSeconds(60);
    private static final int MAX_ATTEMPTS = 5;

    private final StringRedisTemplate redisTemplate;
    private final SmsSender smsSender;
    private final UserRepository userRepository;

    public PhoneOtpService(
            StringRedisTemplate redisTemplate,
            SmsSender smsSender,
            UserRepository userRepository
    ) {
        this.redisTemplate = redisTemplate;
        this.smsSender = smsSender;
        this.userRepository = userRepository;
    }

    public String startVerification(UUID userId, String rawPhone) {
        String phone = normalizePhone(rawPhone);
        String cooldownKey = cooldownKey(userId);

        if (Boolean.TRUE.equals(redisTemplate.hasKey(cooldownKey))) {
            log.warn("OTP cooldown active for userId={}", userId);
            throw new BadRequestException("Please wait 60 seconds before requesting another OTP.");
        }

        String otp = String.valueOf(100_000 + RANDOM.nextInt(900_000));
        redisTemplate.opsForValue().set(codeKey(userId), phone + ":" + otp, OTP_TTL);
        redisTemplate.opsForValue().set(attemptsKey(userId), "0", OTP_TTL);
        redisTemplate.opsForValue().set(cooldownKey, "1", COOLDOWN_TTL);

        smsSender.sendOtp(phone, otp);
        log.info("OTP generated and stored in Redis: userId={}, phone={}", userId, phone);
        return phone;
    }

    @Transactional
    public UserEntity verifyOtp(UUID userId, String rawPhone, String rawCode) {
        String phone = normalizePhone(rawPhone);
        String code = rawCode == null ? "" : rawCode.trim();

        String codeKey = codeKey(userId);
        String attemptsKey = attemptsKey(userId);

        String stored = redisTemplate.opsForValue().get(codeKey);
        if (stored == null) {
            throw new BadRequestException("OTP expired or not requested. Please request a new code.");
        }

        int sep = stored.lastIndexOf(':');
        String storedPhone = stored.substring(0, sep);
        String storedOtp = stored.substring(sep + 1);

        if (!storedPhone.equals(phone)) {
            throw new BadRequestException("Phone number does not match the active OTP request.");
        }

        if (!storedOtp.equals(code)) {
            Long attempts = redisTemplate.opsForValue().increment(attemptsKey);
            int count = attempts != null ? attempts.intValue() : 1;
            if (count >= MAX_ATTEMPTS) {
                redisTemplate.delete(codeKey);
                redisTemplate.delete(attemptsKey);
                throw new BadRequestException("Too many incorrect attempts. Please request a new OTP.");
            }
            throw new BadRequestException("Incorrect OTP. " + (MAX_ATTEMPTS - count) + " attempts remaining.");
        }

        redisTemplate.delete(codeKey);
        redisTemplate.delete(attemptsKey);
        redisTemplate.delete(cooldownKey(userId));

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setPhone(phone);
        user.setPhoneVerified(true);
        user.setUpdatedAt(Instant.now());
        log.info("Phone verified successfully: userId={}, phone={}", userId, phone);
        return userRepository.save(user);
    }

    public static String normalizePhone(String raw) {
        if (raw == null) {
            throw new BadRequestException("Mobile number is required.");
        }
        String cleaned = raw.replaceAll("[\\s\\-()]", "");
        if (cleaned.matches("^[6-9]\\d{9}$")) {
            return "+91" + cleaned;
        }
        if (cleaned.matches("^\\+[1-9]\\d{7,14}$")) {
            return cleaned;
        }
        throw new BadRequestException("Enter a valid 10-digit Indian mobile number or +country code.");
    }

    private static String codeKey(UUID userId) {
        return "otp:code:" + userId;
    }

    private static String attemptsKey(UUID userId) {
        return "otp:attempts:" + userId;
    }

    private static String cooldownKey(UUID userId) {
        return "otp:cooldown:" + userId;
    }
}
