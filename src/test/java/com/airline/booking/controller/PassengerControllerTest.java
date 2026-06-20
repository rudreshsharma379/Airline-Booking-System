package com.airline.booking.controller;

import com.airline.booking.dto.PassengerRegistrationDto;
import com.airline.booking.model.User;
import com.airline.booking.model.Passenger;
import com.airline.booking.repository.UserRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PassengerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void shouldRegisterPassengerSuccessfully() throws Exception {
        PassengerRegistrationDto dto = PassengerRegistrationDto.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .passportId("AB1234567")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/passengers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("John Doe")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")))
                .andExpect(jsonPath("$.password").doesNotExist()); // Password should be hidden/null in response
    }

    @Test
    void shouldFailWhenEmailAlreadyExists() throws Exception {
        Passenger existing = new Passenger();
        existing.setName("Jane Doe");
        existing.setEmail("jane.doe@example.com");
        existing.setPhone("0987654321");
        existing.setDateOfBirth(LocalDate.of(1992, 10, 20));
        existing.setPassportId("CD7654321");
        existing.setPassword("password123");
        userRepository.save(existing);

        // Try to register with same email
        PassengerRegistrationDto dto = PassengerRegistrationDto.builder()
                .name("Jane Duplicate")
                .email("jane.doe@example.com")
                .phone("1112223333")
                .dateOfBirth(LocalDate.of(1995, 1, 1))
                .passportId("EF111222")
                .password("password456")
                .build();

        mockMvc.perform(post("/api/passengers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Email is already registered")));
    }

    @Test
    void shouldFailValidationWithInvalidEmail() throws Exception {
        PassengerRegistrationDto dto = PassengerRegistrationDto.builder()
                .name("Bad Email User")
                .email("invalid-email-format") // Invalid email format
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .passportId("AB1234567")
                .password("pass") // Too short
                .build();

        mockMvc.perform(post("/api/passengers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }
}
