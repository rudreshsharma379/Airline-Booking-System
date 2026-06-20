package com.airline.booking.dto;

public class FlightOccupancyReportDto {
    private Long flightId;
    private String flightNumber;
    private Double occupancyRate; // percentage
    private Integer totalCapacity;
    private Integer bookedSeats;

    public FlightOccupancyReportDto(Long flightId, String flightNumber, Integer bookedSeats, Integer totalCapacity) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.bookedSeats = bookedSeats;
        this.totalCapacity = totalCapacity;
        this.occupancyRate = totalCapacity > 0 ? (double) bookedSeats / totalCapacity * 100 : 0.0;
    }

    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public Double getOccupancyRate() { return occupancyRate; }
    public void setOccupancyRate(Double occupancyRate) { this.occupancyRate = occupancyRate; }

    public Integer getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(Integer totalCapacity) { this.totalCapacity = totalCapacity; }

    public Integer getBookedSeats() { return bookedSeats; }
    public void setBookedSeats(Integer bookedSeats) { this.bookedSeats = bookedSeats; }
}
