package com.airline.booking.dto;

import com.airline.booking.model.OtpType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class VerifyOtpRequestDto {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "OTP Type is required")
    private OtpType otpType;

    @NotBlank(message = "OTP Code is required")
    private String otpCode;

    public VerifyOtpRequestDto() {
    }

    public VerifyOtpRequestDto(Long userId, OtpType otpType, String otpCode) {
        this.userId = userId;
        this.otpType = otpType;
        this.otpCode = otpCode;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public OtpType getOtpType() {
        return otpType;
    }

    public void setOtpType(OtpType otpType) {
        this.otpType = otpType;
    }

    public String getOtpCode() {
        return otpCode;
    }

    public void setOtpCode(String otpCode) {
        this.otpCode = otpCode;
    }
}
