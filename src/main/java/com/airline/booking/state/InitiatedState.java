package com.airline.booking.state;

import com.airline.booking.model.BookingStatus;
import com.airline.booking.model.Ticket;
import java.util.List;

public class InitiatedState implements BookingState {
    @Override
    public void processPassengerDetails(BookingContext context, List<Ticket> tickets) {
        if (tickets == null || tickets.isEmpty()) {
            throw new IllegalStateException("Cannot transition state without passenger tickets");
        }
        context.getBooking().getTickets().addAll(tickets);
        context.setState(new PassengerDetailsState());
        context.setBookingStatus(BookingStatus.PASSENGER_DETAILS_SUBMITTED);
    }

    @Override
    public void processSeatSelection(BookingContext context) {
        throw new IllegalStateException("Must submit passenger details before selecting seats");
    }

    @Override
    public void processPayment(BookingContext context) {
        throw new IllegalStateException("Must complete passenger details and seat selection before payment");
    }
}
