package com.airline.booking.singleton;

import com.airline.booking.payment.PaymentFactory;
import com.airline.booking.service.RefundService;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class PaymentManagerInitializer {

    private final PaymentFactory paymentFactory;
    private final RefundService refundService;

    public PaymentManagerInitializer(PaymentFactory paymentFactory, RefundService refundService) {
        this.paymentFactory = paymentFactory;
        this.refundService = refundService;
    }

    @PostConstruct
    public void init() {
        PaymentManager.getInstance().initialize(paymentFactory, refundService);
    }
}
