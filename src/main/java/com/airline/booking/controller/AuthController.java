package com.airline.booking.controller;

import com.airline.booking.dto.AuthResponseDto;
import com.airline.booking.dto.ForgotPasswordRequestDto;
import com.airline.booking.dto.LoginRequestDto;
import com.airline.booking.dto.ResetPasswordRequestDto;
import com.airline.booking.dto.VerifyOtpRequestDto;
import com.airline.booking.model.OtpType;
import com.airline.booking.model.User;
import com.airline.booking.repository.UserRepository;
import com.airline.booking.service.OtpService;
import com.airline.booking.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final OtpService otpService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, OtpService otpService, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.otpService = otpService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequestDto loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            User userDetails = (User) authentication.getPrincipal();

            String jwt = jwtUtil.generateToken(userDetails, loginRequest.isRememberMe());

            return ResponseEntity.ok(new AuthResponseDto(
                    jwt,
                    userDetails.getId(),
                    userDetails.getEmail(),
                    userDetails.getName(),
                    userDetails.getRole().name()
            ));
        } catch (DisabledException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Account is deactivated");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password");
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDto request) {
        try {
            User user = findUserByIdentifier(request.getIdentifier(), request.getOtpType());
            String otpCode = otpService.generateAndSendOtp(user.getId(), request.getOtpType());
            return ResponseEntity.ok("OTP sent to " + request.getIdentifier() + ". (Code: " + otpCode + ")");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequestDto request) {
        try {
            User user = findUserByIdentifier(request.getIdentifier(), request.getOtpType());
            
            VerifyOtpRequestDto verifyRequest = new VerifyOtpRequestDto(user.getId(), request.getOtpType(), request.getOtpCode());
            boolean isVerified = otpService.verifyOtp(verifyRequest);
            
            if (isVerified) {
                user.setPassword(passwordEncoder.encode(request.getNewPassword()));
                userRepository.save(user);
                return ResponseEntity.ok("Password has been reset successfully.");
            }
            
            return ResponseEntity.badRequest().body("Failed to verify OTP.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private User findUserByIdentifier(String identifier, OtpType otpType) {
        if (otpType == OtpType.EMAIL) {
            return userRepository.findByEmail(identifier)
                    .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + identifier));
        } else if (otpType == OtpType.PHONE) {
            return userRepository.findByPhone(identifier)
                    .orElseThrow(() -> new IllegalArgumentException("User not found with phone: " + identifier));
        }
        throw new IllegalArgumentException("Unsupported OTP Type");
    }
}
