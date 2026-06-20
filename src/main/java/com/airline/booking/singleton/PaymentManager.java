package com.airline.booking.singleton;

import com.airline.booking.dto.PaymentRequestDto;
import com.airline.booking.dto.PaymentResultDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.Ticket;
import com.airline.booking.payment.PaymentFactory;
import com.airline.booking.payment.PaymentStrategy;
import com.airline.booking.service.RefundService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

public class PaymentManager {

    private static final Logger logger = LoggerFactory.getLogger(PaymentManager.class);
    private static volatile PaymentManager instance;

    // Dependencies to be injected by Spring
    private PaymentFactory paymentFactory;
    private RefundService refundService;
    private boolean initialized = false;

    private PaymentManager() {}

    public static PaymentManager getInstance() {
        if (instance == null) {
            synchronized (PaymentManager.class) {
                if (instance == null) {
                    instance = new PaymentManager();
                }
            }
        }
        return instance;
    }

    public void initialize(PaymentFactory paymentFactory, RefundService refundService) {
        this.paymentFactory = paymentFactory;
        this.refundService = refundService;
        this.initialized = true;
    }

    private void checkInitialization() {
        if (!initialized) {
            throw new IllegalStateException("PaymentManager is not initialized with Spring dependencies.");
        }
    }

    // --- Core Operations ---

    public PaymentResultDto processPayment(PaymentRequestDto request, BigDecimal amountToCharge, Long bookingId) {
        checkInitialization();
        PaymentStrategy strategy = paymentFactory.getStrategy(request.getPaymentMethod());
        logger.info("Routing payment for booking {} to {} gateway", bookingId, request.getPaymentMethod());
        return strategy.process(request, amountToCharge, bookingId);
    }

    public void processRefund(Booking booking) {
        checkInitialization();
        logger.info("Coordinating full refund for booking {}", booking.getBookingReference());
        refundService.processRefund(booking);
    }

    public void processPartialRefund(Booking booking, List<Ticket> tickets) {
        checkInitialization();
        logger.info("Coordinating partial refund for booking {}", booking.getBookingReference());
        refundService.processPartialRefund(booking, tickets);
    }

    // --- Webhook Handling ---

    public void handleWebhook(String provider, String payload) {
        checkInitialization();
        // In a full implementation, this would parse the provider-specific payload,
        // verify the signature, and asynchronously update the PaymentTransaction and Booking status.
        logger.info("Received payment webhook from provider: {}. Payload: {}", provider, payload);
    }
}
