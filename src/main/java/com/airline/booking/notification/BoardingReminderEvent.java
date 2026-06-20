package com.airline.booking.notification;

import com.airline.booking.model.Booking;
import com.airline.booking.model.Flight;
import org.springframework.context.ApplicationEvent;

import java.util.List;

public class BoardingReminderEvent extends ApplicationEvent {

    private final Flight flight;
    private final List<Booking> affectedBookings;

    public BoardingReminderEvent(Object source, Flight flight, List<Booking> affectedBookings) {
        super(source);
        this.flight = flight;
        this.affectedBookings = affectedBookings;
    }

    public Flight getFlight() {
        return flight;
    }

    public List<Booking> getAffectedBookings() {
        return affectedBookings;
    }
}
