package com.airline.booking.payment;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PaymentFactory {

    private final Map<String, PaymentStrategy> strategies = new ConcurrentHashMap<>();

    public PaymentFactory(UpiPaymentStrategy upiPaymentStrategy, 
                          CardPaymentStrategy cardPaymentStrategy, 
                          EmiPaymentStrategy emiPaymentStrategy) {
        strategies.put("UPI", upiPaymentStrategy);
        strategies.put("CARD", cardPaymentStrategy);
        strategies.put("EMI", emiPaymentStrategy);
    }

    public PaymentStrategy getStrategy(String paymentMethod) {
        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }
        
        PaymentStrategy strategy = strategies.get(paymentMethod.toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported payment method: " + paymentMethod);
        }
        
        return strategy;
    }
}
