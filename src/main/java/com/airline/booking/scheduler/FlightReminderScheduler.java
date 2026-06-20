package com.airline.booking.scheduler;

import com.airline.booking.model.Booking;
import com.airline.booking.model.Flight;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.FlightRepository;
import com.airline.booking.notification.CheckInReminderEvent;
import com.airline.booking.notification.BoardingReminderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class FlightReminderScheduler {

    private static final Logger logger = LoggerFactory.getLogger(FlightReminderScheduler.class);

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;
    private final ApplicationEventPublisher eventPublisher;

    public FlightReminderScheduler(FlightRepository flightRepository, BookingRepository bookingRepository, ApplicationEventPublisher eventPublisher) {
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
        this.eventPublisher = eventPublisher;
    }

    // Runs every hour
    @Scheduled(cron = "0 0 * * * *")
    public void processReminders() {
        logger.info("Running Flight Reminder Scheduler...");
        LocalDateTime now = LocalDateTime.now();
        
        // 1. Check-in reminders (24 hours from now)
        LocalDateTime checkInTimeStart = now.plusHours(24).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime checkInTimeEnd = checkInTimeStart.plusHours(1);
        
        List<Flight> checkInFlights = flightRepository.findByDepartureTimeBetween(checkInTimeStart, checkInTimeEnd);
        for (Flight flight : checkInFlights) {
            List<Booking> bookings = bookingRepository.findByFlightId(flight.getId());
            if (!bookings.isEmpty()) {
                eventPublisher.publishEvent(new CheckInReminderEvent(this, flight, bookings));
            }
        }
        
        // 2. Boarding reminders (3 hours from now)
        LocalDateTime boardingTimeStart = now.plusHours(3).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime boardingTimeEnd = boardingTimeStart.plusHours(1);
        
        List<Flight> boardingFlights = flightRepository.findByDepartureTimeBetween(boardingTimeStart, boardingTimeEnd);
        for (Flight flight : boardingFlights) {
            List<Booking> bookings = bookingRepository.findByFlightId(flight.getId());
            if (!bookings.isEmpty()) {
                eventPublisher.publishEvent(new BoardingReminderEvent(this, flight, bookings));
            }
        }
    }
}
