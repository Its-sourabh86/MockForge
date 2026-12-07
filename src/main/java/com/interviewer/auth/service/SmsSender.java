package com.interviewer.auth.service;

public interface SmsSender {
    void sendOtp(String phone, String otp);
}
