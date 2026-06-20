package com.airline.booking.notification;

import com.airline.booking.model.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Async;

@Component
public class WhatsAppNotificationListener {

    private static final Logger logger = LoggerFactory.getLogger(WhatsAppNotificationListener.class);

    @Async
    @EventListener
    public void handleBookingConfirmed(BookingConfirmedEvent event) {
        Booking booking = event.getBooking();
        logger.info("================ WHATSAPP DISPATCH =================");
        logger.info("To: {}", booking.getContactPhone());
        logger.info("Message: ✈️ *Booking Confirmed!*");
        logger.info("PNR: *{}*", booking.getBookingReference());
        logger.info("Status: ✅ CONFIRMED");
        logger.info("Have a safe flight!");
        logger.info("====================================================");
    }
}
