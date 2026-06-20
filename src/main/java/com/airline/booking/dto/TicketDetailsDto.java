package com.airline.booking.dto;

import java.math.BigDecimal;

public class TicketDetailsDto {
    private String ticketNumber;
    private String passengerFirstName;
    private String passengerLastName;
    private String seatNumber;
    private String seatClass;
    private String checkInStatus;
    private BigDecimal baseFare;
    private BigDecimal seatPremium;
    private Long flightId;

    // Getters and Setters
    public String getTicketNumber() { return ticketNumber; }
    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }
    public String getPassengerFirstName() { return passengerFirstName; }
    public void setPassengerFirstName(String passengerFirstName) { this.passengerFirstName = passengerFirstName; }
    public String getPassengerLastName() { return passengerLastName; }
    public void setPassengerLastName(String passengerLastName) { this.passengerLastName = passengerLastName; }
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public String getSeatClass() { return seatClass; }
    public void setSeatClass(String seatClass) { this.seatClass = seatClass; }
    public String getCheckInStatus() { return checkInStatus; }
    public void setCheckInStatus(String checkInStatus) { this.checkInStatus = checkInStatus; }
    public BigDecimal getBaseFare() { return baseFare; }
    public void setBaseFare(BigDecimal baseFare) { this.baseFare = baseFare; }
    public BigDecimal getSeatPremium() { return seatPremium; }
    public void setSeatPremium(BigDecimal seatPremium) { this.seatPremium = seatPremium; }
    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }
}
