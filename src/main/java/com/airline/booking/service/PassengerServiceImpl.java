package com.airline.booking.service;

import com.airline.booking.dto.PassengerRegistrationDto;
import com.airline.booking.model.Passenger;
import com.airline.booking.model.Role;
import com.airline.booking.model.User;
import com.airline.booking.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PassengerServiceImpl implements PassengerService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PassengerServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User registerPassenger(PassengerRegistrationDto registrationDto) {
        if (userRepository.findByEmail(registrationDto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email is already registered");
        }

        // Map DTO to entity
        Passenger passenger = new Passenger();
        passenger.setName(registrationDto.getName());
        passenger.setEmail(registrationDto.getEmail());
        passenger.setPhone(registrationDto.getPhone());
        passenger.setDateOfBirth(registrationDto.getDateOfBirth());
        passenger.setPassportId(registrationDto.getPassportId());
        passenger.setPassword(passwordEncoder.encode(registrationDto.getPassword())); // Encrypted password

        return userRepository.save(passenger);
    }
}
