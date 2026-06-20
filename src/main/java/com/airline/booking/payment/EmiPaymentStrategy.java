package com.airline.booking.payment;

import com.airline.booking.dto.PaymentRequestDto;
import com.airline.booking.dto.PaymentResultDto;
import com.airline.booking.repository.PaymentTransactionRepository;
import com.airline.booking.model.PaymentTransaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Component
public class EmiPaymentStrategy implements PaymentStrategy {

    private static final List<Integer> VALID_TENURES = List.of(3, 6, 9, 12, 18, 24);

    private final PaymentTransactionRepository paymentTransactionRepository;

    public EmiPaymentStrategy(PaymentTransactionRepository paymentTransactionRepository) {
        this.paymentTransactionRepository = paymentTransactionRepository;
    }

    @Override
    public boolean validate(PaymentRequestDto request) {
        if (request.getCardNumber() == null || request.getCardNumber().length() < 15 || !luhnCheck(request.getCardNumber())) return false;
        if (request.getEmiTenureMonths() == null || !VALID_TENURES.contains(request.getEmiTenureMonths())) return false;
        if (request.getExpiryMonth() == null || request.getExpiryMonth() < 1 || request.getExpiryMonth() > 12) return false;
        if (request.getExpiryYear() == null) return false;
        YearMonth expiry = YearMonth.of(request.getExpiryYear(), request.getExpiryMonth());
        if (expiry.isBefore(YearMonth.now())) return false;
        return true;
    }

    private boolean luhnCheck(String cardNumber) {
        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(cardNumber.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n = (n % 10) + 1;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        return (sum % 10 == 0);
    }

    @Override
    public PaymentResultDto process(PaymentRequestDto request, BigDecimal amount, Long bookingId) {
        if (!validate(request)) {
            logTransaction(bookingId, null, amount, "FAILED", request.getCardNumber());
            return new PaymentResultDto(false, null, "Invalid EMI Details or Tenure");
        }
        
        // Mock EMI calculation
        BigDecimal monthlyInstallment = amount.divide(new BigDecimal(request.getEmiTenureMonths()), 2, RoundingMode.HALF_UP);
        
        String txnId = "EMI-TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        logTransaction(bookingId, txnId, amount, "SUCCESS", request.getCardNumber());
        return new PaymentResultDto(true, txnId, "EMI Created. Monthly: " + monthlyInstallment + " for " + request.getEmiTenureMonths() + " months.");
    }

    private void logTransaction(Long bookingId, String txnId, BigDecimal amount, String status, String cardNumber) {
        String masked = "INVALID";
        if (cardNumber != null && cardNumber.length() >= 4) {
            masked = "************" + cardNumber.substring(cardNumber.length() - 4);
        }
        PaymentTransaction txn = new PaymentTransaction(bookingId, txnId, amount, "EMI", status, masked);
        paymentTransactionRepository.save(txn);
    }

    @Override
    public PaymentResultDto refund(String transactionId, BigDecimal amount) {
        String refundTxnId = "EMI-REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentResultDto(true, refundTxnId, "EMI Refund Successful");
    }
}
