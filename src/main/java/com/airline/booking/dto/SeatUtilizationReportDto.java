package com.airline.booking.dto;

public class SeatUtilizationReportDto {
    private Long flightId;
    private String travelClass; // ECONOMY, BUSINESS, etc.
    private Integer bookedSeats;
    private Integer totalCapacity;
    private Double utilizationRate; // percentage

    public SeatUtilizationReportDto(Long flightId, String travelClass, Integer bookedSeats, Integer totalCapacity) {
        this.flightId = flightId;
        this.travelClass = travelClass;
        this.bookedSeats = bookedSeats;
        this.totalCapacity = totalCapacity;
        this.utilizationRate = totalCapacity > 0 ? (double) bookedSeats / totalCapacity * 100 : 0.0;
    }

    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getTravelClass() { return travelClass; }
    public void setTravelClass(String travelClass) { this.travelClass = travelClass; }

    public Integer getBookedSeats() { return bookedSeats; }
    public void setBookedSeats(Integer bookedSeats) { this.bookedSeats = bookedSeats; }

    public Integer getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(Integer totalCapacity) { this.totalCapacity = totalCapacity; }

    public Double getUtilizationRate() { return utilizationRate; }
    public void setUtilizationRate(Double utilizationRate) { this.utilizationRate = utilizationRate; }
}
