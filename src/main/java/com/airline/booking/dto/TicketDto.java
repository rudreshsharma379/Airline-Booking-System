package com.airline.booking.dto;

import java.math.BigDecimal;

public class TicketDto {
    private Long id;
    private Long bookingId;
    private Long flightId;
    private Long passengerProfileId;
    private String passengerName;
    private Long flightSeatId;
    private String seatNumber;
    private String ticketNumber;
    private BigDecimal baseFare;
    private BigDecimal seatPremium;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }
    public Long getPassengerProfileId() { return passengerProfileId; }
    public void setPassengerProfileId(Long passengerProfileId) { this.passengerProfileId = passengerProfileId; }
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    public Long getFlightSeatId() { return flightSeatId; }
    public void setFlightSeatId(Long flightSeatId) { this.flightSeatId = flightSeatId; }
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public String getTicketNumber() { return ticketNumber; }
    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }
    public BigDecimal getBaseFare() { return baseFare; }
    public void setBaseFare(BigDecimal baseFare) { this.baseFare = baseFare; }
    public BigDecimal getSeatPremium() { return seatPremium; }
    public void setSeatPremium(BigDecimal seatPremium) { this.seatPremium = seatPremium; }
}
