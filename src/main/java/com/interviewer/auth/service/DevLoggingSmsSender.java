package com.interviewer.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.phone.provider", havingValue = "dev", matchIfMissing = true)
public class DevLoggingSmsSender implements SmsSender {

    private static final Logger log = LoggerFactory.getLogger(DevLoggingSmsSender.class);

    @Override
    public void sendOtp(String phone, String otp) {
        log.info("[DEV SMS] Verification OTP for {} is: {} (valid for 5 minutes)", phone, otp);
    }
}
