package com.airline.booking.notification;

import com.airline.booking.model.Booking;
import org.springframework.context.ApplicationEvent;

public class BookingModifiedEvent extends ApplicationEvent {
    private final Booking booking;

    public BookingModifiedEvent(Object source, Booking booking) {
        super(source);
        this.booking = booking;
    }

    public Booking getBooking() {
        return booking;
    }
}
