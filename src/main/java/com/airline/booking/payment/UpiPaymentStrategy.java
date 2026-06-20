package com.airline.booking.payment;

import com.airline.booking.dto.PaymentRequestDto;
import com.airline.booking.dto.PaymentResultDto;
import com.airline.booking.repository.PaymentTransactionRepository;
import com.airline.booking.model.PaymentTransaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class UpiPaymentStrategy implements PaymentStrategy {

    private static final Pattern UPI_PATTERN = Pattern.compile("^[a-zA-Z0-9.\\-_]{2,256}@[a-zA-Z]{2,64}$");

    private final PaymentTransactionRepository paymentTransactionRepository;

    public UpiPaymentStrategy(PaymentTransactionRepository paymentTransactionRepository) {
        this.paymentTransactionRepository = paymentTransactionRepository;
    }

    @Override
    public boolean validate(PaymentRequestDto request) {
        String upiId = request.getUpiId();
        return upiId != null && UPI_PATTERN.matcher(upiId).matches();
    }

    @Override
    public PaymentResultDto process(PaymentRequestDto request, BigDecimal amount, Long bookingId) {
        if (!validate(request)) {
            logTransaction(bookingId, null, amount, "FAILED", request.getUpiId());
            return new PaymentResultDto(false, null, "Invalid UPI ID");
        }
        
        String txnId = "UPI-TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        logTransaction(bookingId, txnId, amount, "SUCCESS", request.getUpiId());
        return new PaymentResultDto(true, txnId, "UPI Payment Successful via " + request.getUpiId());
    }

    private void logTransaction(Long bookingId, String txnId, BigDecimal amount, String status, String upiId) {
        String masked = upiId;
        if (upiId != null && upiId.contains("@")) {
            String[] parts = upiId.split("@");
            if (parts[0].length() > 2) {
                masked = parts[0].substring(0, 2) + "****@" + parts[1];
            } else {
                masked = "****@" + parts[1];
            }
        }
        PaymentTransaction txn = new PaymentTransaction(bookingId, txnId, amount, "UPI", status, masked);
        paymentTransactionRepository.save(txn);
    }

    @Override
    public PaymentResultDto refund(String transactionId, BigDecimal amount) {
        // Logic to mock refunding a UPI transaction
        String refundTxnId = "UPI-REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentResultDto(true, refundTxnId, "UPI Refund Successful");
    }
}
