package com.airline.booking.controller;

import com.airline.booking.dto.VerifyOtpRequestDto;
import com.airline.booking.model.OtpEntity;
import com.airline.booking.model.OtpType;
import com.airline.booking.model.Role;
import com.airline.booking.model.User;
import com.airline.booking.model.Passenger;
import com.airline.booking.repository.OtpRepository;
import com.airline.booking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class VerificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;

    @BeforeEach
    void setUp() {
        otpRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new Passenger();
        testUser.setName("OTP Test User");
        testUser.setEmail("otp.test@example.com");
        testUser.setPhone("9998887777");
        testUser.setDateOfBirth(LocalDate.of(2000, 1, 1));
        ((Passenger) testUser).setPassportId("OTP123456");
        testUser.setPassword("securePass");
        testUser = userRepository.save(testUser);
    }

    @Test
    void shouldSendAndVerifyEmailOtpSuccessfully() throws Exception {
        // 1. Request OTP to be sent
        MvcResult sendResult = mockMvc.perform(post("/api/verification/send-otp")
                        .param("userId", testUser.getId().toString())
                        .param("type", "EMAIL"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("OTP sent successfully")))
                .andReturn();

        // 2. Fetch OTP from DB to verify it
        Optional<OtpEntity> otpOpt = otpRepository.findByUserIdAndType(testUser.getId(), OtpType.EMAIL);
        assertTrue(otpOpt.isPresent(), "OTP should be saved in the database");
        String otpCode = otpOpt.get().getOtpCode();

        // 3. Verify the OTP
        VerifyOtpRequestDto verifyReq = new VerifyOtpRequestDto(testUser.getId(), OtpType.EMAIL, otpCode);

        mockMvc.perform(post("/api/verification/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(verifyReq)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("EMAIL verified successfully")));

        // 4. Assert that passenger emailVerified flag is now true
        User updatedUser = userRepository.findById(testUser.getId()).get();
        assertTrue(updatedUser.isEmailVerified(), "User email should be verified");
    }

    @Test
    void shouldFailVerificationWithWrongOtp() throws Exception {
        // 1. Request OTP to be sent
        mockMvc.perform(post("/api/verification/send-otp")
                        .param("userId", testUser.getId().toString())
                        .param("type", "PHONE"))
                .andExpect(status().isOk());

        // 2. Verify with wrong OTP
        VerifyOtpRequestDto verifyReq = new VerifyOtpRequestDto(testUser.getId(), OtpType.PHONE, "000000");

        mockMvc.perform(post("/api/verification/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(verifyReq)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Invalid OTP code")));
    }
}
