package com.airline.booking.dto;

import java.util.List;

public class InitiateBookingRequestDto {
    private String email;
    private List<Long> flightIds;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Long> getFlightIds() {
        return flightIds;
    }

    public void setFlightIds(List<Long> flightIds) {
        this.flightIds = flightIds;
    }
}
