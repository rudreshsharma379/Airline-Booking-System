package com.airline.booking.service;

import com.airline.booking.dto.VerifyOtpRequestDto;
import com.airline.booking.model.OtpType;

public interface OtpService {
    String generateAndSendOtp(Long userId, OtpType type);
    boolean verifyOtp(VerifyOtpRequestDto requestDto);
}
