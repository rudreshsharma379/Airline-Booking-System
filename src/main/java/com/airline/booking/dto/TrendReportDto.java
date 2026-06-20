package com.airline.booking.dto;

public class TrendReportDto {
    private String identifier; // Route or Airline
    private Long count;

    public TrendReportDto(String identifier, Long count) {
        this.identifier = identifier;
        this.count = count;
    }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public Long getCount() { return count; }
    public void setCount(Long count) { this.count = count; }
}
