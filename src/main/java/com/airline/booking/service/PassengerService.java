package com.airline.booking.service;

import com.airline.booking.dto.PassengerRegistrationDto;
import com.airline.booking.model.User;

public interface PassengerService {
    User registerPassenger(PassengerRegistrationDto registrationDto);
}
