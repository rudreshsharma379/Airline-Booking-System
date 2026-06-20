package com.airline.booking.dto;

import com.airline.booking.model.User;

import java.util.List;

public class UserProfileResponseDto {
    private User user;
    private List<BookingDto> bookings;
    private List<DocumentDto> documents;
    private List<PassengerProfileDto> savedPassengers;

    public UserProfileResponseDto(User user, List<BookingDto> bookings, List<DocumentDto> documents, List<PassengerProfileDto> savedPassengers) {
        this.user = user;
        this.bookings = bookings;
        this.documents = documents;
        this.savedPassengers = savedPassengers;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<BookingDto> getBookings() {
        return bookings;
    }

    public void setBookings(List<BookingDto> bookings) {
        this.bookings = bookings;
    }

    public List<DocumentDto> getDocuments() {
        return documents;
    }

    public void setDocuments(List<DocumentDto> documents) {
        this.documents = documents;
    }

    public List<PassengerProfileDto> getSavedPassengers() {
        return savedPassengers;
    }

    public void setSavedPassengers(List<PassengerProfileDto> savedPassengers) {
        this.savedPassengers = savedPassengers;
    }
}
