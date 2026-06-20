package com.airline.booking.notification;

import com.airline.booking.model.Booking;
import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;

public class PaymentCompletedEvent extends ApplicationEvent {

    private final Booking booking;
    private final BigDecimal amount;

    public PaymentCompletedEvent(Object source, Booking booking, BigDecimal amount) {
        super(source);
        this.booking = booking;
        this.amount = amount;
    }

    public Booking getBooking() {
        return booking;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
