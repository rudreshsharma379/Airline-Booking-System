package com.airline.booking.controller;

import com.airline.booking.dto.VerifyOtpRequestDto;
import com.airline.booking.model.OtpType;
import com.airline.booking.service.OtpService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verification")
public class VerificationController {

    private final OtpService otpService;

    public VerificationController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestParam Long userId, @RequestParam OtpType type) {
        try {
            String otpCode = otpService.generateAndSendOtp(userId, type);
            // In a real application, do not return the OTP. This is for easy testing.
            return ResponseEntity.ok("OTP sent successfully. Code: " + otpCode);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequestDto requestDto) {
        try {
            boolean isVerified = otpService.verifyOtp(requestDto);
            return ResponseEntity.ok(requestDto.getOtpType() + " verified successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
