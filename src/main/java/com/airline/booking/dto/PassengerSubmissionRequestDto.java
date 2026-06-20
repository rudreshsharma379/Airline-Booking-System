package com.airline.booking.dto;

import java.util.List;

public class PassengerSubmissionRequestDto {
    private List<PassengerRequestDto> passengers;
    private BookingContactRequestDto contact;

    public List<PassengerRequestDto> getPassengers() {
        return passengers;
    }

    public void setPassengers(List<PassengerRequestDto> passengers) {
        this.passengers = passengers;
    }

    public BookingContactRequestDto getContact() {
        return contact;
    }

    public void setContact(BookingContactRequestDto contact) {
        this.contact = contact;
    }
}
