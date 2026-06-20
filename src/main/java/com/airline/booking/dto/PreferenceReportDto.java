package com.airline.booking.dto;

public class PreferenceReportDto {
    private String preferenceType; // e.g., "Meal" or "Seat"
    private String value;          // e.g., "Vegetarian", "Window"
    private Long count;

    public PreferenceReportDto(String preferenceType, String value, Long count) {
        this.preferenceType = preferenceType;
        this.value = value;
        this.count = count;
    }

    public String getPreferenceType() { return preferenceType; }
    public void setPreferenceType(String preferenceType) { this.preferenceType = preferenceType; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public Long getCount() { return count; }
    public void setCount(Long count) { this.count = count; }
}
