package com.airline.booking.dto;

public class DemographicReportDto {
    private String category; // e.g. "Male", "Female" or Age Group
    private Long count;

    public DemographicReportDto(String category, Long count) {
        this.category = category;
        this.count = count;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Long getCount() { return count; }
    public void setCount(Long count) { this.count = count; }
}
