package com.airline.booking.dto;

public class FlightOccupancyDto {
    private Long flightId;
    private String flightNumber;
    private int totalCapacity;
    private int bookedSeats;
    private double occupancyRate;

    public FlightOccupancyDto(Long flightId, String flightNumber, int totalCapacity, int bookedSeats, double occupancyRate) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.totalCapacity = totalCapacity;
        this.bookedSeats = bookedSeats;
        this.occupancyRate = occupancyRate;
    }

    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public int getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(int totalCapacity) { this.totalCapacity = totalCapacity; }
    public int getBookedSeats() { return bookedSeats; }
    public void setBookedSeats(int bookedSeats) { this.bookedSeats = bookedSeats; }
    public double getOccupancyRate() { return occupancyRate; }
    public void setOccupancyRate(double occupancyRate) { this.occupancyRate = occupancyRate; }
}
