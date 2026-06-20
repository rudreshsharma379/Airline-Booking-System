package com.airline.booking.state;

import com.airline.booking.model.Ticket;
import java.util.List;

public class ConfirmedState implements BookingState {
    @Override
    public void processPassengerDetails(BookingContext context, List<Ticket> tickets) {
        throw new IllegalStateException("Booking already confirmed");
    }

    @Override
    public void processSeatSelection(BookingContext context) {
        throw new IllegalStateException("Booking already confirmed");
    }

    @Override
    public void processPayment(BookingContext context) {
        throw new IllegalStateException("Booking already confirmed");
    }
}
