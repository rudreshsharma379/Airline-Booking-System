package com.airline.booking.controller;

import com.airline.booking.dto.CreateDocumentRequestDto;
import com.airline.booking.dto.CreatePassengerProfileRequestDto;
import com.airline.booking.dto.UpdateProfileRequestDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.BookingStatus;
import com.airline.booking.model.Document;
import com.airline.booking.model.DocumentType;
import com.airline.booking.model.PassengerProfile;
import com.airline.booking.model.Role;
import com.airline.booking.model.User;
import com.airline.booking.model.Passenger;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.DocumentRepository;
import com.airline.booking.repository.PassengerProfileRepository;
import com.airline.booking.repository.UserRepository;
import com.airline.booking.security.JwtUtil;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private PassengerProfileRepository passengerProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private String validJwtToken;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        Passenger testUser = new Passenger();
        testUser.setName("Old Name");
        testUser.setEmail("user@example.com");
        testUser.setPhone("1234567890");
        testUser.setDateOfBirth(LocalDate.of(1990, 1, 1));
        testUser.setPassportId("OLD123");
        testUser.setPassword(passwordEncoder.encode("password"));
        userRepository.save(testUser);

        Booking booking = new Booking(testUser, "REF12345", LocalDateTime.of(2025, 10, 10, 10, 0), BookingStatus.CONFIRMED, new BigDecimal("499.99"));
        bookingRepository.save(booking);

        Document document = new Document(testUser, DocumentType.PASSPORT, "PASS123", LocalDate.of(2020, 1, 1), LocalDate.of(2030, 1, 1), "USA");
        documentRepository.save(document);

        PassengerProfile passenger = new PassengerProfile(testUser, "John", "Doe", LocalDate.of(2010, 5, 5), "Male", "KIDPASS123", null, "Kid Meal", "Window", null);
        passengerProfileRepository.save(passenger);

        validJwtToken = jwtUtil.generateToken(testUser);
    }

    @Test
    void shouldGetProfileSuccessfully() throws Exception {
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", "Bearer " + validJwtToken))
                .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.name", is("Old Name")))
                .andExpect(jsonPath("$.user.email", is("user@example.com")))
                .andExpect(jsonPath("$.bookings", hasSize(1)))
                .andExpect(jsonPath("$.bookings[0].bookingReference", is("REF12345")))
                .andExpect(jsonPath("$.bookings[0].status", is("CONFIRMED")))
                .andExpect(jsonPath("$.bookings[0].totalAmount", is(499.99)))
                .andExpect(jsonPath("$.documents", hasSize(1)))
                .andExpect(jsonPath("$.documents[0].documentType", is("PASSPORT")))
                .andExpect(jsonPath("$.documents[0].documentNumber", is("PASS123")))
                .andExpect(jsonPath("$.documents[0].issuingCountry", is("USA")))
                .andExpect(jsonPath("$.savedPassengers", hasSize(1)))
                .andExpect(jsonPath("$.savedPassengers[0].firstName", is("John")))
                .andExpect(jsonPath("$.savedPassengers[0].documentNumber", is("KIDPASS123")));
    }

    @Test
    void shouldUpdateProfileSuccessfully() throws Exception {
        UpdateProfileRequestDto updateRequest = new UpdateProfileRequestDto(
                "New Name", "0987654321", LocalDate.of(1995, 5, 5), "NEW456", "Vegetarian", "Window", "Wheelchair", false, false, "Jane Doe", "555-1234", "Spouse"
        );

        mockMvc.perform(put("/api/users/profile")
                        .header("Authorization", "Bearer " + validJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("New Name")))
                .andExpect(jsonPath("$.phone", is("0987654321")))
                .andExpect(jsonPath("$.passportId", is("NEW456")))
                .andExpect(jsonPath("$.mealPreference", is("Vegetarian")))
                .andExpect(jsonPath("$.seatPreference", is("Window")))
                .andExpect(jsonPath("$.specialAssistance", is("Wheelchair")))
                .andExpect(jsonPath("$.emailNotificationsEnabled", is(false)))
                .andExpect(jsonPath("$.smsNotificationsEnabled", is(false)))
                .andExpect(jsonPath("$.emergencyContactName", is("Jane Doe")))
                .andExpect(jsonPath("$.emergencyContactPhone", is("555-1234")))
                .andExpect(jsonPath("$.emergencyContactRelation", is("Spouse")))
                .andExpect(jsonPath("$.phoneVerified", is(false)));
    }

    @Test
    void shouldDenyAccessToProfileWithoutToken() throws Exception {
        mockMvc.perform(get("/api/users/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldDeactivateProfileSuccessfully() throws Exception {
        mockMvc.perform(put("/api/users/profile/deactivate")
                        .header("Authorization", "Bearer " + validJwtToken))
                .andExpect(status().isOk())
                .andExpect(content().string("Account successfully deactivated."));

        // Verify it was deactivated in DB
        User updatedUser = userRepository.findByEmail("user@example.com").get();
        assert !updatedUser.isActive();
    }

    @Test
    void shouldDeleteProfileSuccessfully() throws Exception {
        mockMvc.perform(delete("/api/users/profile")
                        .header("Authorization", "Bearer " + validJwtToken))
                .andExpect(status().isOk())
                .andExpect(content().string("Account successfully deleted."));

        // Verify it was deleted in DB
        assert userRepository.findByEmail("user@example.com").isEmpty();
    }

    @Test
    void shouldManageDocumentsSuccessfully() throws Exception {
        // 1. Add new document
        CreateDocumentRequestDto addReq = new CreateDocumentRequestDto(DocumentType.NATIONAL_ID, "NAT999", LocalDate.of(2015, 1, 1), LocalDate.of(2025, 1, 1), "CAN");
        
        String responseContent = mockMvc.perform(post("/api/users/documents")
                        .header("Authorization", "Bearer " + validJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentType", is("NATIONAL_ID")))
                .andExpect(jsonPath("$.documentNumber", is("NAT999")))
                .andReturn().getResponse().getContentAsString();
                
        // Extract ID (cheap way since we know Jackson maps it)
        Long docId = objectMapper.readTree(responseContent).get("id").asLong();

        // 2. Update document
        CreateDocumentRequestDto updateReq = new CreateDocumentRequestDto(DocumentType.NATIONAL_ID, "NAT999-UPDATED", LocalDate.of(2015, 1, 1), LocalDate.of(2026, 1, 1), "CAN");
        mockMvc.perform(put("/api/users/documents/" + docId)
                        .header("Authorization", "Bearer " + validJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentNumber", is("NAT999-UPDATED")));

        // 3. Delete document
        mockMvc.perform(delete("/api/users/documents/" + docId)
                        .header("Authorization", "Bearer " + validJwtToken))
                .andExpect(status().isOk())
                .andExpect(content().string("Document deleted successfully"));
                
        // Verify deletion
        assert documentRepository.findById(docId).isEmpty();
    }

    @Test
    void shouldManagePassengerProfilesSuccessfully() throws Exception {
        // 1. Add new passenger
        CreatePassengerProfileRequestDto addReq = new CreatePassengerProfileRequestDto("Jane", "Doe", LocalDate.of(1990, 2, 2), "Female", "PASSPORT999", "FREQ123", "Vegan", "Aisle", "Hearing Impaired");
        
        String responseContent = mockMvc.perform(post("/api/users/passengers")
                        .header("Authorization", "Bearer " + validJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Jane")))
                .andExpect(jsonPath("$.mealPreference", is("Vegan")))
                .andReturn().getResponse().getContentAsString();
                
        Long passId = objectMapper.readTree(responseContent).get("id").asLong();

        // 2. Update passenger
        CreatePassengerProfileRequestDto updateReq = new CreatePassengerProfileRequestDto("Jane Updated", "Doe", LocalDate.of(1990, 2, 2), "Female", "PASSPORT999", "FREQ123", "Vegan", "Aisle", "Hearing Impaired");
        mockMvc.perform(put("/api/users/passengers/" + passId)
                        .header("Authorization", "Bearer " + validJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Jane Updated")));

        // 3. Delete passenger
        mockMvc.perform(delete("/api/users/passengers/" + passId)
                        .header("Authorization", "Bearer " + validJwtToken))
                .andExpect(status().isOk())
                .andExpect(content().string("Passenger profile deleted successfully"));
                
        // Verify deletion
        assert passengerProfileRepository.findById(passId).isEmpty();
    }
}
