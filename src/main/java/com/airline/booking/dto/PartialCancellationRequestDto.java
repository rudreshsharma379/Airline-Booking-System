package com.airline.booking.dto;

import java.util.List;

public class PartialCancellationRequestDto {
    private List<Long> ticketIds;

    public PartialCancellationRequestDto() {}

    public List<Long> getTicketIds() { return ticketIds; }
    public void setTicketIds(List<Long> ticketIds) { this.ticketIds = ticketIds; }
}
