package com.airline.booking.dto;

public class SeatChangeRequestDto {
    private Long newSeatId;
    private PaymentRequestDto paymentRequest;

    public SeatChangeRequestDto() {}

    public Long getNewSeatId() { return newSeatId; }
    public void setNewSeatId(Long newSeatId) { this.newSeatId = newSeatId; }
    public PaymentRequestDto getPaymentRequest() { return paymentRequest; }
    public void setPaymentRequest(PaymentRequestDto paymentRequest) { this.paymentRequest = paymentRequest; }
}
