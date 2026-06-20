package com.airline.booking.controller;

import com.airline.booking.dto.ForgotPasswordRequestDto;
import com.airline.booking.dto.LoginRequestDto;
import com.airline.booking.dto.ResetPasswordRequestDto;
import com.airline.booking.model.OtpType;
import com.airline.booking.model.Role;
import com.airline.booking.model.User;
import com.airline.booking.model.Passenger;
import com.airline.booking.repository.UserRepository;
import com.airline.booking.service.OtpService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OtpService otpService;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        Passenger testUser = new Passenger();
        testUser.setName("Auth Test User");
        testUser.setEmail("auth.test@example.com");
        testUser.setPhone("9998887777");
        testUser.setDateOfBirth(LocalDate.of(2000, 1, 1));
        testUser.setPassportId("AUTH123456");
        testUser.setPassword(passwordEncoder.encode("securePass")); // Encrypted
        
        userRepository.save(testUser);
    }

    @Test
    void shouldLoginSuccessfullyWithValidCredentials() throws Exception {
        LoginRequestDto request = new LoginRequestDto("auth.test@example.com", "securePass", false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.type", is("Bearer")))
                .andExpect(jsonPath("$.email", is("auth.test@example.com")))
                .andExpect(jsonPath("$.role", is("ROLE_PASSENGER")));
    }

    @Test
    void shouldLoginSuccessfullyWithRememberMe() throws Exception {
        LoginRequestDto request = new LoginRequestDto("auth.test@example.com", "securePass", true);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.type", is("Bearer")));
    }

    @Test
    void shouldFailLoginWithInvalidPassword() throws Exception {
        LoginRequestDto request = new LoginRequestDto("auth.test@example.com", "wrongPass");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("Invalid email or password")));
    }

    @Test
    void shouldFailLoginWithNonExistentEmail() throws Exception {
        LoginRequestDto request = new LoginRequestDto("nobody@example.com", "securePass", false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("Invalid email or password")));
    }

    @Test
    void shouldFailLoginForDeactivatedUser() throws Exception {
        // Deactivate user first
        User user = userRepository.findByEmail("auth.test@example.com").get();
        user.setActive(false);
        userRepository.save(user);

        LoginRequestDto request = new LoginRequestDto("auth.test@example.com", "securePass", false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("Account is deactivated")));
    }

    @Test
    void shouldTriggerForgotPasswordSuccessfully() throws Exception {
        ForgotPasswordRequestDto request = new ForgotPasswordRequestDto("auth.test@example.com", OtpType.EMAIL);

        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("OTP sent to auth.test@example.com")));
    }

    @Test
    void shouldResetPasswordSuccessfully() throws Exception {
        // Find user to get ID
        User user = userRepository.findByEmail("auth.test@example.com").get();
        // Generate an OTP code to verify
        String otpCode = otpService.generateAndSendOtp(user.getId(), OtpType.EMAIL);

        ResetPasswordRequestDto request = new ResetPasswordRequestDto("auth.test@example.com", OtpType.EMAIL, otpCode, "newSecurePass123");

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Password has been reset successfully."));

        // Verify we can login with the NEW password
        LoginRequestDto loginRequest = new LoginRequestDto("auth.test@example.com", "newSecurePass123", false);
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldFailResetPasswordWithInvalidOtp() throws Exception {
        ResetPasswordRequestDto request = new ResetPasswordRequestDto("auth.test@example.com", OtpType.EMAIL, "111111", "newSecurePass123");

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("No OTP found for the given user and type."));
    }
}
