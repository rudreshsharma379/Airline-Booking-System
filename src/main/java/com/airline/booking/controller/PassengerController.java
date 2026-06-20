package com.airline.booking.controller;

import com.airline.booking.dto.PassengerRegistrationDto;
import com.airline.booking.model.User;
import com.airline.booking.service.PassengerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/passengers")
public class PassengerController {

    private final PassengerService passengerService;

    public PassengerController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerPassenger(@Valid @RequestBody PassengerRegistrationDto passengerRegistrationDto) {
        try {
            User registeredUser = passengerService.registerPassenger(passengerRegistrationDto);
            registeredUser.setPassword(null); // Hide password in response
            return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
