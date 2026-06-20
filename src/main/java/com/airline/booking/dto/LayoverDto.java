package com.airline.booking.dto;

public class LayoverDto {
    private String airportCode;
    private String airportCity;
    private long durationMinutes;

    public LayoverDto() {}

    public LayoverDto(String airportCode, String airportCity, long durationMinutes) {
        this.airportCode = airportCode;
        this.airportCity = airportCity;
        this.durationMinutes = durationMinutes;
    }

    public String getAirportCode() { return airportCode; }
    public void setAirportCode(String airportCode) { this.airportCode = airportCode; }
    public String getAirportCity() { return airportCity; }
    public void setAirportCity(String airportCity) { this.airportCity = airportCity; }
    public long getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(long durationMinutes) { this.durationMinutes = durationMinutes; }
}
