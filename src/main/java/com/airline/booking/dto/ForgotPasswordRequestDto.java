package com.airline.booking.dto;

import com.airline.booking.model.OtpType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ForgotPasswordRequestDto {

    @NotBlank(message = "Identifier (email or phone) is required")
    private String identifier;

    @NotNull(message = "OTP Type is required")
    private OtpType otpType;

    public ForgotPasswordRequestDto() {
    }

    public ForgotPasswordRequestDto(String identifier, OtpType otpType) {
        this.identifier = identifier;
        this.otpType = otpType;
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public OtpType getOtpType() {
        return otpType;
    }

    public void setOtpType(OtpType otpType) {
        this.otpType = otpType;
    }
}
