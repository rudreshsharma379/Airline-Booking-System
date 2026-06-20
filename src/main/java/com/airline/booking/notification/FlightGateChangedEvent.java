package com.airline.booking.notification;

import com.airline.booking.model.Booking;
import com.airline.booking.model.Flight;
import org.springframework.context.ApplicationEvent;

import java.util.List;

public class FlightGateChangedEvent extends ApplicationEvent {

    private final Flight flight;
    private final String oldGate;
    private final String newGate;
    private final List<Booking> affectedBookings;

    public FlightGateChangedEvent(Object source, Flight flight, String oldGate, String newGate, List<Booking> affectedBookings) {
        super(source);
        this.flight = flight;
        this.oldGate = oldGate;
        this.newGate = newGate;
        this.affectedBookings = affectedBookings;
    }

    public Flight getFlight() {
        return flight;
    }

    public String getOldGate() {
        return oldGate;
    }

    public String getNewGate() {
        return newGate;
    }

    public List<Booking> getAffectedBookings() {
        return affectedBookings;
    }
}
