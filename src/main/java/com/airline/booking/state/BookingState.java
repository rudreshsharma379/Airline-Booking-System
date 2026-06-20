package com.airline.booking.state;

import com.airline.booking.model.Ticket;
import java.util.List;

public interface BookingState {
    void processPassengerDetails(BookingContext context, List<Ticket> tickets);
    void processSeatSelection(BookingContext context);
    void processPayment(BookingContext context);
}
