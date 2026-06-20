package com.airline.booking.state;

import com.airline.booking.model.BookingStatus;
import com.airline.booking.model.Ticket;
import java.util.List;

public class PaymentPendingState implements BookingState {
    @Override
    public void processPassengerDetails(BookingContext context, List<Ticket> tickets) {
        throw new IllegalStateException("Cannot change passenger details while payment is pending");
    }

    @Override
    public void processSeatSelection(BookingContext context) {
        throw new IllegalStateException("Cannot change seats while payment is pending");
    }

    @Override
    public void processPayment(BookingContext context) {
        context.setState(new ConfirmedState());
        context.setBookingStatus(BookingStatus.CONFIRMED);
    }
}
