package com.airline.booking.state;

import com.airline.booking.model.Booking;
import com.airline.booking.model.BookingStatus;
import com.airline.booking.model.Ticket;
import com.airline.booking.repository.BookingRepository;
import java.util.List;

public class BookingContext {
    private BookingState state;
    private Booking booking;
    private final BookingRepository bookingRepository;

    public BookingContext(Booking booking, BookingRepository bookingRepository) {
        this.booking = booking;
        this.bookingRepository = bookingRepository;
        this.state = BookingStateFactory.getState(booking.getStatus());
    }

    public void setState(BookingState state) {
        this.state = state;
    }

    public void setBookingStatus(BookingStatus status) {
        this.booking.setStatus(status);
        this.bookingRepository.save(this.booking);
    }

    public Booking getBooking() {
        return booking;
    }

    public void processPassengerDetails(List<Ticket> tickets) {
        state.processPassengerDetails(this, tickets);
    }

    public void processSeatSelection() {
        state.processSeatSelection(this);
    }

    public void processPayment() {
        state.processPayment(this);
    }
}
