package com.airline.booking.dto;

import java.util.List;
import java.util.Map;

public class SeatMapDto {
    private Long flightId;
    private String flightNumber;
    private Map<String, List<FlightSeatDto>> seatsByClass;

    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public Map<String, List<FlightSeatDto>> getSeatsByClass() { return seatsByClass; }
    public void setSeatsByClass(Map<String, List<FlightSeatDto>> seatsByClass) { this.seatsByClass = seatsByClass; }
}
