package com.airline.booking.dto;

import java.util.List;

public class ModificationConfirmationRequestDto {
    private Long oldFlightId;
    private Long newFlightId;
    private List<TicketSeatSelectionDto> newSeatSelections;
    private PaymentRequestDto paymentRequest;

    public ModificationConfirmationRequestDto() {}

    public Long getOldFlightId() { return oldFlightId; }
    public void setOldFlightId(Long oldFlightId) { this.oldFlightId = oldFlightId; }
    public Long getNewFlightId() { return newFlightId; }
    public void setNewFlightId(Long newFlightId) { this.newFlightId = newFlightId; }
    public List<TicketSeatSelectionDto> getNewSeatSelections() { return newSeatSelections; }
    public void setNewSeatSelections(List<TicketSeatSelectionDto> newSeatSelections) { this.newSeatSelections = newSeatSelections; }
    public PaymentRequestDto getPaymentRequest() { return paymentRequest; }
    public void setPaymentRequest(PaymentRequestDto paymentRequest) { this.paymentRequest = paymentRequest; }
}
