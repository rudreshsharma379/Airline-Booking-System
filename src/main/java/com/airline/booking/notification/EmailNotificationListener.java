package com.airline.booking.notification;

import com.airline.booking.model.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Async;

@Component
public class EmailNotificationListener {

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationListener.class);

    @Async
    @EventListener
    public void handleBookingConfirmed(BookingConfirmedEvent event) {
        Booking booking = event.getBooking();
        logger.info("================== EMAIL DISPATCH ==================");
        logger.info("To: {}", booking.getContactEmail());
        logger.info("Subject: E-Ticket - Booking Confirmation [{}]", booking.getBookingReference());
        logger.info("Body: Dear Customer, your booking is confirmed. Your E-Ticket is attached.");
        logger.info("Travel Details:");
        booking.getFlights().forEach(flight -> {
            logger.info(" - Flight {} from {} to {}. Departure: {}", 
                    flight.getFlightNumber(), 
                    flight.getDepartureAirport().getCode(), 
                    flight.getArrivalAirport().getCode(), 
                    flight.getDepartureTime());
        });
        logger.info("====================================================");
    }

    @Async
    @EventListener
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        Booking booking = event.getBooking();
        logger.info("================== EMAIL DISPATCH ==================");
        logger.info("To: {}", booking.getContactEmail());
        logger.info("Subject: Payment Receipt - [{}]", booking.getBookingReference());
        logger.info("Body: Payment of ${} successfully processed.", event.getAmount());
        logger.info("====================================================");
    }

    @Async
    @EventListener
    public void handleFlightDelayed(FlightDelayedEvent event) {
        event.getAffectedBookings().forEach(booking -> {
            logger.info("================== EMAIL DISPATCH ==================");
            logger.info("To: {}", booking.getContactEmail());
            logger.info("Subject: URGENT: Flight {} Delayed", event.getFlight().getFlightNumber());
            logger.info("Body: Your flight is delayed by {} minutes. New departure time: {}", 
                event.getFlight().getDelayMinutes(), 
                event.getFlight().getDepartureTime().plusMinutes(event.getFlight().getDelayMinutes()));
            logger.info("====================================================");
        });
    }

    @Async
    @EventListener
    public void handleFlightGateChanged(FlightGateChangedEvent event) {
        event.getAffectedBookings().forEach(booking -> {
            logger.info("================== EMAIL DISPATCH ==================");
            logger.info("To: {}", booking.getContactEmail());
            logger.info("Subject: UPDATE: Flight {} Gate Change", event.getFlight().getFlightNumber());
            logger.info("Body: Your gate has changed from {} to {}.", event.getOldGate(), event.getNewGate());
            logger.info("====================================================");
        });
    }

    @Async
    @EventListener
    public void handleFlightCancelled(FlightCancelledEvent event) {
        event.getAffectedBookings().forEach(booking -> {
            logger.info("================== EMAIL DISPATCH ==================");
            logger.info("To: {}", booking.getContactEmail());
            logger.info("Subject: URGENT: Flight {} Cancelled", event.getFlight().getFlightNumber());
            logger.info("Body: We regret to inform you that your flight has been cancelled. Please contact support for rebooking or refunds.");
            logger.info("====================================================");
        });
    }

    @Async
    @EventListener
    public void handleCheckInReminder(CheckInReminderEvent event) {
        event.getAffectedBookings().forEach(booking -> {
            logger.info("================== EMAIL DISPATCH ==================");
            logger.info("To: {}", booking.getContactEmail());
            logger.info("Subject: Check-in Open: Flight {}", event.getFlight().getFlightNumber());
            logger.info("Body: Your flight departs in 24 hours. Online check-in is now open!");
            logger.info("====================================================");
        });
    }

    @Async
    @EventListener
    public void handleBoardingReminder(BoardingReminderEvent event) {
        event.getAffectedBookings().forEach(booking -> {
            logger.info("================== EMAIL DISPATCH ==================");
            logger.info("To: {}", booking.getContactEmail());
            logger.info("Subject: Boarding Soon: Flight {}", event.getFlight().getFlightNumber());
            logger.info("Body: Your flight departs in 3 hours. Please proceed to gate {}.", event.getFlight().getGate());
            logger.info("====================================================");
        });
    }

    @Async
    @EventListener
    public void handleBookingModified(BookingModifiedEvent event) {
        Booking booking = event.getBooking();
        logger.info("================== EMAIL DISPATCH ==================");
        logger.info("To: {}", booking.getContactEmail());
        logger.info("Subject: Booking Modification Confirmed - [{}]", booking.getBookingReference());
        logger.info("Body: Your flight modification has been successfully processed. An updated e-ticket is attached.");
        logger.info("====================================================");
    }

    @Async
    @EventListener
    public void handleBookingCancelled(BookingCancelledEvent event) {
        Booking booking = event.getBooking();
        logger.info("================== EMAIL DISPATCH ==================");
        logger.info("To: {}", booking.getContactEmail());
        logger.info("Subject: Booking Cancellation Confirmed - [{}]", booking.getBookingReference());
        logger.info("Body: Your booking has been successfully cancelled. If a refund is due, it will be processed shortly.");
        logger.info("====================================================");
    }

    @Async
    @EventListener
    public void handleRefundInitiated(RefundInitiatedEvent event) {
        Booking booking = event.getBooking();
        logger.info("================== EMAIL DISPATCH ==================");
        logger.info("To: {}", booking.getContactEmail());
        logger.info("Subject: Refund Initiated - [{}]", booking.getBookingReference());
        logger.info("Body: A refund of ${} has been initiated to your original payment method.", event.getRefundAmount());
        logger.info("====================================================");
    }

    @Async
    @EventListener
    public void handleRefundCompleted(RefundCompletedEvent event) {
        Booking booking = event.getBooking();
        logger.info("================== EMAIL DISPATCH ==================");
        logger.info("To: {}", booking.getContactEmail());
        logger.info("Subject: Refund Completed - [{}]", booking.getBookingReference());
        logger.info("Body: Your refund of ${} has been successfully completed.", event.getRefundAmount());
        logger.info("====================================================");
    }
}
