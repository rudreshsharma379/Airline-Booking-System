package com.airline.booking.dto;

import com.airline.booking.model.Flight;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;

public class ItineraryDto {
    private List<FlightDto> legs;
    private FareBreakdownDto fareBreakdown;
    private int stops;
    private long totalDurationMinutes;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private List<LayoverDto> layovers;

    public ItineraryDto() {}

    public ItineraryDto(List<FlightDto> legs, FareBreakdownDto fareBreakdown, int stops, long totalDurationMinutes, LocalDateTime departureTime, LocalDateTime arrivalTime, List<LayoverDto> layovers) {
        this.legs = legs;
        this.fareBreakdown = fareBreakdown;
        this.stops = stops;
        this.totalDurationMinutes = totalDurationMinutes;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.layovers = layovers;
    }

    public List<FlightDto> getLegs() { return legs; }
    public void setLegs(List<FlightDto> legs) { this.legs = legs; }
    public FareBreakdownDto getFareBreakdown() { return fareBreakdown; }
    public void setFareBreakdown(FareBreakdownDto fareBreakdown) { this.fareBreakdown = fareBreakdown; }
    
    // For backward compatibility during migration/tests, optionally keep getTotalPrice
    public BigDecimal getTotalPrice() { return fareBreakdown != null ? fareBreakdown.getTotalFare() : null; }
    public int getStops() { return stops; }
    public void setStops(int stops) { this.stops = stops; }
    public long getTotalDurationMinutes() { return totalDurationMinutes; }
    public void setTotalDurationMinutes(long totalDurationMinutes) { this.totalDurationMinutes = totalDurationMinutes; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }
    public List<LayoverDto> getLayovers() { return layovers; }
    public void setLayovers(List<LayoverDto> layovers) { this.layovers = layovers; }
}
