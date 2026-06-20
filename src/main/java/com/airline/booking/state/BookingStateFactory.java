package com.airline.booking.state;

import com.airline.booking.model.BookingStatus;

public class BookingStateFactory {
    public static BookingState getState(BookingStatus status) {
        switch (status) {
            case INITIATED:
                return new InitiatedState();
            case PASSENGER_DETAILS_SUBMITTED:
                return new PassengerDetailsState();
            case SEATS_SELECTED:
                return new SeatsSelectedState();
            case PAYMENT_PENDING:
                return new PaymentPendingState();
            case CONFIRMED:
                return new ConfirmedState();
            case CANCELLED:
                return new CancelledState();
            case EXPIRED:
                return new ExpiredState();
            default:
                throw new IllegalArgumentException("Unknown booking status");
        }
    }
}
