package com.airline.booking.scheduler;

import com.airline.booking.model.Booking;
import com.airline.booking.model.BookingStatus;
import com.airline.booking.model.FlightSeat;
import com.airline.booking.model.SeatStatus;
import com.airline.booking.model.Ticket;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.FlightSeatRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class BookingExpiryScheduler {

    private final BookingRepository bookingRepository;
    private final FlightSeatRepository flightSeatRepository;

    public BookingExpiryScheduler(BookingRepository bookingRepository, FlightSeatRepository flightSeatRepository) {
        this.bookingRepository = bookingRepository;
        this.flightSeatRepository = flightSeatRepository;
    }

    @Scheduled(fixedRate = 60000) // Run every 1 minute
    @Transactional
    public void expireBookings() {
        LocalDateTime now = LocalDateTime.now();
        List<Booking> expiredBookings = bookingRepository.findAll().stream()
                .filter(b -> b.getExpiryTime() != null)
                .filter(b -> b.getExpiryTime().isBefore(now))
                .filter(b -> b.getStatus() != BookingStatus.CONFIRMED && b.getStatus() != BookingStatus.CANCELLED && b.getStatus() != BookingStatus.EXPIRED)
                .toList();

        for (Booking booking : expiredBookings) {
            booking.setStatus(BookingStatus.EXPIRED);

            // Release seats
            for (Ticket ticket : booking.getTickets()) {
                FlightSeat seat = ticket.getFlightSeat();
                if (seat != null) {
                    seat.setStatus(SeatStatus.AVAILABLE);
                    flightSeatRepository.save(seat);
                }
            }
            bookingRepository.save(booking);
        }
    }
}
