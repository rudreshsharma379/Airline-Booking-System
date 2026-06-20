package com.airline.booking.dto;

import java.time.LocalDate;

public class FlightLegRequestDto {
    private String source;
    private String destination;
    private LocalDate departureDate;

    public FlightLegRequestDto() {}

    public FlightLegRequestDto(String source, String destination, LocalDate departureDate) {
        this.source = source;
        this.destination = destination;
        this.departureDate = departureDate;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(LocalDate departureDate) {
        this.departureDate = departureDate;
    }
}
