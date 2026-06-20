package com.airline.booking.notification;

import com.airline.booking.model.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Async;

@Component
public class SmsNotificationListener {

    private static final Logger logger = LoggerFactory.getLogger(SmsNotificationListener.class);

    @Async
    @EventListener
    public void handleBookingConfirmed(BookingConfirmedEvent event) {
        Booking booking = event.getBooking();
        logger.info("=================== SMS DISPATCH ===================");
        logger.info("To: {}", booking.getContactPhone());
        logger.info("Text: Booking Confirmed! PNR: {}. See email for details.", booking.getBookingReference());
        logger.info("====================================================");
    }

    @Async
    @EventListener
    public void handleFlightDelayed(FlightDelayedEvent event) {
        event.getAffectedBookings().forEach(booking -> {
            logger.info("=================== SMS DISPATCH ===================");
            logger.info("To: {}", booking.getContactPhone());
            logger.info("Text: Flight {} delayed {} mins. New dep: {}", 
                event.getFlight().getFlightNumber(), event.getFlight().getDelayMinutes(), event.getFlight().getDepartureTime().plusMinutes(event.getFlight().getDelayMinutes()));
            logger.info("====================================================");
        });
    }

    @Async
    @EventListener
    public void handleFlightGateChanged(FlightGateChangedEvent event) {
        event.getAffectedBookings().forEach(booking -> {
            logger.info("=================== SMS DISPATCH ===================");
            logger.info("To: {}", booking.getContactPhone());
            logger.info("Text: Flight {} gate changed to {}", event.getFlight().getFlightNumber(), event.getNewGate());
            logger.info("====================================================");
        });
    }

    @Async
    @EventListener
    public void handleFlightCancelled(FlightCancelledEvent event) {
        event.getAffectedBookings().forEach(booking -> {
            logger.info("=================== SMS DISPATCH ===================");
            logger.info("To: {}", booking.getContactPhone());
            logger.info("Text: URGENT: Flight {} cancelled. Check email for details.", event.getFlight().getFlightNumber());
            logger.info("====================================================");
        });
    }

    @Async
    @EventListener
    public void handleCheckInReminder(CheckInReminderEvent event) {
        event.getAffectedBookings().forEach(booking -> {
            logger.info("=================== SMS DISPATCH ===================");
            logger.info("To: {}", booking.getContactPhone());
            logger.info("Text: Flight {} check-in is now open! Departs in 24h.", event.getFlight().getFlightNumber());
            logger.info("====================================================");
        });
    }

    @Async
    @EventListener
    public void handleBoardingReminder(BoardingReminderEvent event) {
        event.getAffectedBookings().forEach(booking -> {
            logger.info("=================== SMS DISPATCH ===================");
            logger.info("To: {}", booking.getContactPhone());
            logger.info("Text: Flight {} departs in 3h. Gate: {}", event.getFlight().getFlightNumber(), event.getFlight().getGate());
            logger.info("====================================================");
        });
    }

    @Async
    @EventListener
    public void handleBookingModified(BookingModifiedEvent event) {
        Booking booking = event.getBooking();
        logger.info("=================== SMS DISPATCH ===================");
        logger.info("To: {}", booking.getContactPhone());
        logger.info("Text: Booking {} modified. Check email for updated e-ticket.", booking.getBookingReference());
        logger.info("====================================================");
    }

    @Async
    @EventListener
    public void handleBookingCancelled(BookingCancelledEvent event) {
        Booking booking = event.getBooking();
        logger.info("=================== SMS DISPATCH ===================");
        logger.info("To: {}", booking.getContactPhone());
        logger.info("Text: Booking {} cancelled successfully.", booking.getBookingReference());
        logger.info("====================================================");
    }

    @Async
    @EventListener
    public void handleRefundInitiated(RefundInitiatedEvent event) {
        Booking booking = event.getBooking();
        logger.info("=================== SMS DISPATCH ===================");
        logger.info("To: {}", booking.getContactPhone());
        logger.info("Text: Refund of ${} for booking {} has been initiated.", event.getRefundAmount(), booking.getBookingReference());
        logger.info("====================================================");
    }

    @Async
    @EventListener
    public void handleRefundCompleted(RefundCompletedEvent event) {
        Booking booking = event.getBooking();
        logger.info("=================== SMS DISPATCH ===================");
        logger.info("To: {}", booking.getContactPhone());
        logger.info("Text: Refund of ${} for booking {} has been completed.", event.getRefundAmount(), booking.getBookingReference());
        logger.info("====================================================");
    }
}
