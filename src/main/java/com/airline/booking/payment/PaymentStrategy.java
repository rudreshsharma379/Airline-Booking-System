package com.airline.booking.payment;

import com.airline.booking.dto.PaymentRequestDto;
import com.airline.booking.dto.PaymentResultDto;

import java.math.BigDecimal;

public interface PaymentStrategy {
    boolean validate(PaymentRequestDto request);
    PaymentResultDto process(PaymentRequestDto request, BigDecimal amount, Long bookingId);
    PaymentResultDto refund(String transactionId, BigDecimal amount);
}
