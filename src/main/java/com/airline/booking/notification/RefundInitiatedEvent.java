package com.airline.booking.notification;

import com.airline.booking.model.Booking;
import org.springframework.context.ApplicationEvent;
import java.math.BigDecimal;

public class RefundInitiatedEvent extends ApplicationEvent {
    private final Booking booking;
    private final BigDecimal refundAmount;

    public RefundInitiatedEvent(Object source, Booking booking, BigDecimal refundAmount) {
        super(source);
        this.booking = booking;
        this.refundAmount = refundAmount;
    }

    public Booking getBooking() {
        return booking;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }
}
