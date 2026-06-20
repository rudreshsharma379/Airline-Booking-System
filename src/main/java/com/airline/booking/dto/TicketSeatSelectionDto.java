package com.airline.booking.dto;

public class TicketSeatSelectionDto {
    private Long ticketId;
    private Long newFlightSeatId;

    public TicketSeatSelectionDto() {}

    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
    public Long getNewFlightSeatId() { return newFlightSeatId; }
    public void setNewFlightSeatId(Long newFlightSeatId) { this.newFlightSeatId = newFlightSeatId; }
}
