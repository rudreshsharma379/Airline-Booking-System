package com.airline.booking.service;

import com.airline.booking.dto.VerifyOtpRequestDto;
import com.airline.booking.model.OtpEntity;
import com.airline.booking.model.OtpType;
import com.airline.booking.model.User;
import com.airline.booking.repository.OtpRepository;
import com.airline.booking.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class OtpServiceImpl implements OtpService {

    private final OtpRepository otpRepository;
    private final UserRepository userRepository;

    public OtpServiceImpl(OtpRepository otpRepository, UserRepository userRepository) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public String generateAndSendOtp(Long userId, OtpType type) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found");
        }

        String otpCode = String.format("%06d", new Random().nextInt(1000000));
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(5);

        Optional<OtpEntity> existingOtp = otpRepository.findByUserIdAndType(userId, type);
        
        OtpEntity otpEntity;
        if (existingOtp.isPresent()) {
            otpEntity = existingOtp.get();
            otpEntity.setOtpCode(otpCode);
            otpEntity.setExpiryTime(expiryTime);
        } else {
            otpEntity = new OtpEntity(userId, otpCode, type, expiryTime);
        }

        otpRepository.save(otpEntity);

        // Simulate sending OTP by printing to console
        System.out.println("SIMULATED OTP SENDING -> Type: " + type + ", User ID: " + userId + ", OTP: " + otpCode);

        // Returning the OTP so the frontend/tests can easily grab it for now
        return otpCode;
    }

    @Override
    @Transactional
    public boolean verifyOtp(VerifyOtpRequestDto requestDto) {
        Optional<OtpEntity> optOtp = otpRepository.findByUserIdAndType(requestDto.getUserId(), requestDto.getOtpType());
        
        if (optOtp.isEmpty()) {
            throw new IllegalArgumentException("No OTP found for the given user and type.");
        }

        OtpEntity otpEntity = optOtp.get();

        if (otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("OTP has expired.");
        }

        if (!otpEntity.getOtpCode().equals(requestDto.getOtpCode())) {
            throw new IllegalArgumentException("Invalid OTP code.");
        }

        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (requestDto.getOtpType() == OtpType.EMAIL) {
            user.setEmailVerified(true);
        } else if (requestDto.getOtpType() == OtpType.PHONE) {
            user.setPhoneVerified(true);
        }

        userRepository.save(user);
        
        // Remove the OTP record since it has been successfully used
        otpRepository.delete(otpEntity);

        return true;
    }
}
