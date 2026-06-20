package com.airline.booking.state;

import com.airline.booking.model.BookingStatus;
import com.airline.booking.model.Ticket;
import java.util.List;

public class SeatsSelectedState implements BookingState {
    @Override
    public void processPassengerDetails(BookingContext context, List<Ticket> tickets) {
        throw new IllegalStateException("Cannot process passenger details after seats selected");
    }

    @Override
    public void processSeatSelection(BookingContext context) {
        // Can be called multiple times if changing seats, stay in same state
    }

    @Override
    public void processPayment(BookingContext context) {
        context.setState(new PaymentPendingState());
        context.setBookingStatus(BookingStatus.PAYMENT_PENDING);
    }
}
