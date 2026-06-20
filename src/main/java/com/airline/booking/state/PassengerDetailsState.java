package com.airline.booking.state;

import com.airline.booking.model.BookingStatus;
import com.airline.booking.model.Ticket;
import java.util.List;

public class PassengerDetailsState implements BookingState {
    @Override
    public void processPassengerDetails(BookingContext context, List<Ticket> tickets) {
        throw new IllegalStateException("Passenger details already submitted");
    }

    @Override
    public void processSeatSelection(BookingContext context) {
        context.setState(new SeatsSelectedState());
        context.setBookingStatus(BookingStatus.SEATS_SELECTED);
    }

    @Override
    public void processPayment(BookingContext context) {
        // Can skip seat selection and go straight to payment pending
        context.setState(new PaymentPendingState());
        context.setBookingStatus(BookingStatus.PAYMENT_PENDING);
    }
}
