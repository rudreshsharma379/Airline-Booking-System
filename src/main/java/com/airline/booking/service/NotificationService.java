package com.airline.booking.service;

import com.airline.booking.model.Booking;
import com.airline.booking.model.Flight;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    public NotificationService(org.springframework.context.ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void sendBookingConfirmation(Booking booking) {
        eventPublisher.publishEvent(new com.airline.booking.notification.BookingConfirmedEvent(this, booking));
    }

    public void sendPaymentReceipt(Booking booking, java.math.BigDecimal amount) {
        eventPublisher.publishEvent(new com.airline.booking.notification.PaymentCompletedEvent(this, booking, amount));
    }

    public void sendRefundInitiation(Booking booking, java.math.BigDecimal refundAmount) {
        eventPublisher.publishEvent(new com.airline.booking.notification.RefundInitiatedEvent(this, booking, refundAmount));
    }

    public void sendRefundCompletion(Booking booking, java.math.BigDecimal refundAmount) {
        eventPublisher.publishEvent(new com.airline.booking.notification.RefundCompletedEvent(this, booking, refundAmount));
    }

    public void sendModificationConfirmation(Booking booking) {
        eventPublisher.publishEvent(new com.airline.booking.notification.BookingModifiedEvent(this, booking));
    }

    public void sendCancellationConfirmation(Booking booking) {
        eventPublisher.publishEvent(new com.airline.booking.notification.BookingCancelledEvent(this, booking));
    }

    public void sendPartialCancellationConfirmation(Booking booking) {
        eventPublisher.publishEvent(new com.airline.booking.notification.BookingCancelledEvent(this, booking));
    }

    public void sendFlightDelayNotification(com.airline.booking.model.Flight flight, java.util.List<Booking> affectedBookings) {
        eventPublisher.publishEvent(new com.airline.booking.notification.FlightDelayedEvent(this, flight, affectedBookings));
    }

    public void sendGateChangeNotification(com.airline.booking.model.Flight flight, String oldGate, String newGate, java.util.List<Booking> affectedBookings) {
        eventPublisher.publishEvent(new com.airline.booking.notification.FlightGateChangedEvent(this, flight, oldGate, newGate, affectedBookings));
    }

    public void sendFlightCancellationNotification(com.airline.booking.model.Flight flight, java.util.List<Booking> affectedBookings) {
        eventPublisher.publishEvent(new com.airline.booking.notification.FlightCancelledEvent(this, flight, affectedBookings));
    }
}
