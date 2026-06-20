package com.airline.booking.dto;

import java.math.BigDecimal;

public class AirlinePerformanceReportDto {
    private String airlineName;
    private Long totalFlights;
    private BigDecimal totalRevenue;

    public AirlinePerformanceReportDto(String airlineName, Long totalFlights, BigDecimal totalRevenue) {
        this.airlineName = airlineName;
        this.totalFlights = totalFlights;
        this.totalRevenue = totalRevenue;
    }

    public String getAirlineName() { return airlineName; }
    public void setAirlineName(String airlineName) { this.airlineName = airlineName; }

    public Long getTotalFlights() { return totalFlights; }
    public void setTotalFlights(Long totalFlights) { this.totalFlights = totalFlights; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
}
