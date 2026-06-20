package com.airline.booking.security;

import com.airline.booking.model.Role;
import com.airline.booking.model.User;
import com.airline.booking.model.Admin;
import com.airline.booking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class JwtAuthenticationFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String validJwtToken;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        Admin testUser = new Admin();
        testUser.setName("Filter Test User");
        testUser.setEmail("filter.test@example.com");
        testUser.setPhone("1112223333");
        testUser.setDateOfBirth(LocalDate.of(1995, 5, 5));
        testUser.setPassword(passwordEncoder.encode("securePass"));
        userRepository.save(testUser);

        validJwtToken = jwtUtil.generateToken(testUser);
    }

    @Test
    void shouldDenyAccessToSecuredEndpointWithoutToken() throws Exception {
        // Assume there is a secured endpoint, e.g., anything not whitelisted. 
        // We can just try to hit a non-existent URL or a dummy secured one to see 401 instead of 404 (if security intercepts first)
        // Spring Security intercepts /api/unknown and since it's not whitelisted, requires auth.
        mockMvc.perform(get("/api/secured-dummy"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAllowAccessWithValidToken() throws Exception {
        // Hitting an endpoint that doesn't exist but is secured.
        // It should return 404 Not Found instead of 401 Unauthorized because the token is valid.
        mockMvc.perform(get("/api/secured-dummy")
                        .header("Authorization", "Bearer " + validJwtToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDenyAccessWithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/secured-dummy")
                        .header("Authorization", "Bearer " + validJwtToken + "invalid"))
                .andExpect(status().isUnauthorized());
    }
}
