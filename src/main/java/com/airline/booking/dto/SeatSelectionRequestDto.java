package com.airline.booking.dto;

public class SeatSelectionRequestDto {
    private Long flightId;
    private Long passengerProfileId;
    private Long flightSeatId;

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public Long getPassengerProfileId() {
        return passengerProfileId;
    }

    public void setPassengerProfileId(Long passengerProfileId) {
        this.passengerProfileId = passengerProfileId;
    }

    public Long getFlightSeatId() {
        return flightSeatId;
    }

    public void setFlightSeatId(Long flightSeatId) {
        this.flightSeatId = flightSeatId;
    }
}
