package com.airline.booking.dto;

import java.math.BigDecimal;

public class FlightRevenueReportDto {
    private Long flightId;
    private String flightNumber;
    private BigDecimal totalRevenue;

    public FlightRevenueReportDto(Long flightId, String flightNumber, BigDecimal totalRevenue) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.totalRevenue = totalRevenue;
    }

    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
}
