package com.airline.booking.dto;

import java.util.List;

public class FlightReportDto {
    private int totalFlights;
    private double averageOccupancyRate;
    private List<FlightOccupancyDto> flightDetails;

    public FlightReportDto(int totalFlights, double averageOccupancyRate, List<FlightOccupancyDto> flightDetails) {
        this.totalFlights = totalFlights;
        this.averageOccupancyRate = averageOccupancyRate;
        this.flightDetails = flightDetails;
    }

    public int getTotalFlights() { return totalFlights; }
    public void setTotalFlights(int totalFlights) { this.totalFlights = totalFlights; }
    public double getAverageOccupancyRate() { return averageOccupancyRate; }
    public void setAverageOccupancyRate(double averageOccupancyRate) { this.averageOccupancyRate = averageOccupancyRate; }
    public List<FlightOccupancyDto> getFlightDetails() { return flightDetails; }
    public void setFlightDetails(List<FlightOccupancyDto> flightDetails) { this.flightDetails = flightDetails; }
}
