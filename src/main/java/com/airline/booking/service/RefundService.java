package com.airline.booking.service;

import com.airline.booking.dto.PaymentResultDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.PaymentTransaction;
import com.airline.booking.model.RefundTransaction;
import com.airline.booking.payment.PaymentFactory;
import com.airline.booking.payment.PaymentStrategy;
import com.airline.booking.repository.PaymentTransactionRepository;
import com.airline.booking.repository.RefundTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import com.airline.booking.dto.CancellationQuoteDto;
import com.airline.booking.dto.PartialCancellationQuoteDto;
import com.airline.booking.model.Ticket;

@Service
public class RefundService {

    private final RefundTransactionRepository refundTransactionRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final PaymentFactory paymentFactory;
    private final NotificationService notificationService;
    private final CancellationPolicyEngine cancellationPolicyEngine;

    public RefundService(RefundTransactionRepository refundTransactionRepository,
                         PaymentTransactionRepository paymentTransactionRepository,
                         PaymentFactory paymentFactory,
                         NotificationService notificationService,
                         CancellationPolicyEngine cancellationPolicyEngine) {
        this.refundTransactionRepository = refundTransactionRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.paymentFactory = paymentFactory;
        this.notificationService = notificationService;
        this.cancellationPolicyEngine = cancellationPolicyEngine;
    }

    public CancellationQuoteDto getCancellationQuote(Booking booking) {
        CancellationQuoteDto quote = new CancellationQuoteDto();
        quote.setBookingId(booking.getId());

        LocalDateTime earliestDeparture = booking.getFlights().stream()
                .map(com.airline.booking.model.Flight::getDepartureTime)
                .min(LocalDateTime::compareTo)
                .orElse(LocalDateTime.MAX);

        if (LocalDateTime.now().plusHours(2).isAfter(earliestDeparture)) {
            quote.setEligible(false);
            quote.setIneligibilityReason("Cancellations are not permitted within 2 hours of departure.");
        } else {
            quote.setEligible(true);
        }

        BigDecimal totalFare = BigDecimal.ZERO;
        BigDecimal totalPenalty = BigDecimal.ZERO;

        for (Ticket ticket : booking.getTickets()) {
            if ("ACTIVE".equals(ticket.getStatus())) {
                BigDecimal ticketValue = ticket.getBaseFare().add(ticket.getSeatPremium() != null ? ticket.getSeatPremium() : BigDecimal.ZERO);
                totalFare = totalFare.add(ticketValue);
                totalPenalty = totalPenalty.add(cancellationPolicyEngine.calculatePenalty(ticket));
            }
        }

        BigDecimal netRefundAmount = totalFare.subtract(totalPenalty);

        quote.setTotalFare(totalFare);
        quote.setCancellationFee(totalPenalty);
        quote.setNetRefundAmount(netRefundAmount);

        return quote;
    }

    public PartialCancellationQuoteDto getPartialCancellationQuote(Booking booking, List<Long> ticketIds) {
        PartialCancellationQuoteDto quote = new PartialCancellationQuoteDto();
        quote.setTicketIds(ticketIds);

        List<Ticket> ticketsToCancel = booking.getTickets().stream()
                .filter(t -> ticketIds.contains(t.getId()))
                .filter(t -> "ACTIVE".equals(t.getStatus()))
                .collect(Collectors.toList());

        if (ticketsToCancel.isEmpty()) {
            quote.setEligible(false);
            quote.setIneligibilityReason("No active tickets found for provided IDs.");
            return quote;
        }

        LocalDateTime earliestDeparture = ticketsToCancel.stream()
                .map(t -> t.getFlight().getDepartureTime())
                .min(LocalDateTime::compareTo)
                .orElse(LocalDateTime.MAX);

        if (LocalDateTime.now().plusHours(2).isAfter(earliestDeparture)) {
            quote.setEligible(false);
            quote.setIneligibilityReason("Cancellations are not permitted within 2 hours of departure.");
        } else {
            quote.setEligible(true);
        }

        BigDecimal totalFareToCancel = BigDecimal.ZERO;
        BigDecimal totalPenalty = BigDecimal.ZERO;

        for (Ticket ticket : ticketsToCancel) {
            BigDecimal ticketValue = ticket.getBaseFare().add(ticket.getSeatPremium() != null ? ticket.getSeatPremium() : BigDecimal.ZERO);
            totalFareToCancel = totalFareToCancel.add(ticketValue);
            totalPenalty = totalPenalty.add(cancellationPolicyEngine.calculatePenalty(ticket));
        }

        BigDecimal netRefundAmount = totalFareToCancel.subtract(totalPenalty);

        quote.setTotalFareToCancel(totalFareToCancel);
        quote.setCancellationFee(totalPenalty);
        quote.setNetRefundAmount(netRefundAmount);

        return quote;
    }

    @Transactional
    public void processRefund(Booking booking) {
        // Find successful payment transaction
        List<PaymentTransaction> txns = paymentTransactionRepository.findByBookingId(booking.getId());
        PaymentTransaction successfulPayment = txns.stream()
                .filter(t -> "SUCCESS".equals(t.getStatus()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No successful payment found for booking to refund."));

        BigDecimal totalFare = BigDecimal.ZERO;
        BigDecimal totalPenalty = BigDecimal.ZERO;

        for (Ticket ticket : booking.getTickets()) {
            if ("ACTIVE".equals(ticket.getStatus()) || "CANCELLED".equals(ticket.getStatus())) {
                // If it's already cancelled, we are probably running processRefund during full cancellation.
                // Note: The cancelBooking method sets status to REFUNDED. Wait, Tickets don't get their status changed to CANCELLED in full cancellation right now, only in partial.
                // Let's just calculate based on all tickets for full refund, as we assume full refund is all tickets.
                BigDecimal ticketValue = ticket.getBaseFare().add(ticket.getSeatPremium() != null ? ticket.getSeatPremium() : BigDecimal.ZERO);
                totalFare = totalFare.add(ticketValue);
                totalPenalty = totalPenalty.add(cancellationPolicyEngine.calculatePenalty(ticket));
            }
        }

        BigDecimal netRefundAmount = totalFare.subtract(totalPenalty);

        PaymentStrategy strategy = paymentFactory.getStrategy(successfulPayment.getPaymentMethod());
        PaymentResultDto result = strategy.refund(successfulPayment.getTransactionId(), netRefundAmount);

        RefundTransaction refundTxn = new RefundTransaction(
                booking.getId(),
                successfulPayment.getTransactionId(),
                result.getTransactionId(),
                totalFare,
                totalPenalty,
                netRefundAmount,
                result.isSuccess() ? "COMPLETED" : "FAILED"
        );

        refundTransactionRepository.save(refundTxn);

        if (result.isSuccess()) {
            notificationService.sendRefundInitiation(booking, netRefundAmount);
            notificationService.sendRefundCompletion(booking, netRefundAmount);
        } else {
            throw new RuntimeException("Refund Processing Failed: " + result.getMessage());
        }
    }

    @Transactional
    public void processPartialRefund(Booking booking, List<Ticket> cancelledTickets) {
        if (cancelledTickets.isEmpty()) return;

        List<PaymentTransaction> txns = paymentTransactionRepository.findByBookingId(booking.getId());
        PaymentTransaction successfulPayment = txns.stream()
                .filter(t -> "SUCCESS".equals(t.getStatus()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No successful payment found for booking to refund."));

        BigDecimal totalFareToCancel = BigDecimal.ZERO;
        BigDecimal totalPenalty = BigDecimal.ZERO;

        for (Ticket ticket : cancelledTickets) {
            BigDecimal ticketValue = ticket.getBaseFare().add(ticket.getSeatPremium() != null ? ticket.getSeatPremium() : BigDecimal.ZERO);
            totalFareToCancel = totalFareToCancel.add(ticketValue);
            totalPenalty = totalPenalty.add(cancellationPolicyEngine.calculatePenalty(ticket));
        }

        BigDecimal netRefundAmount = totalFareToCancel.subtract(totalPenalty);

        PaymentStrategy strategy = paymentFactory.getStrategy(successfulPayment.getPaymentMethod());
        PaymentResultDto result = strategy.refund(successfulPayment.getTransactionId(), netRefundAmount);

        RefundTransaction refundTxn = new RefundTransaction(
                booking.getId(),
                successfulPayment.getTransactionId(),
                result.getTransactionId(),
                totalFareToCancel,
                totalPenalty,
                netRefundAmount,
                result.isSuccess() ? "COMPLETED" : "FAILED"
        );

        refundTransactionRepository.save(refundTxn);

        if (!result.isSuccess()) {
            throw new RuntimeException("Partial Refund Processing Failed: " + result.getMessage());
        } else {
            notificationService.sendRefundInitiation(booking, netRefundAmount);
            notificationService.sendRefundCompletion(booking, netRefundAmount);
        }
    }

    @Transactional
    public void retryRefund(Booking booking) {
        RefundTransaction refundTxn = refundTransactionRepository.findByBookingId(booking.getId())
                .orElseThrow(() -> new RuntimeException("No refund transaction found to retry."));
        
        if ("COMPLETED".equals(refundTxn.getStatus())) {
            throw new RuntimeException("Refund already completed.");
        }

        // Find successful payment transaction
        List<PaymentTransaction> txns = paymentTransactionRepository.findByBookingId(booking.getId());
        PaymentTransaction successfulPayment = txns.stream()
                .filter(t -> "SUCCESS".equals(t.getStatus()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No successful payment found for booking to refund."));

        PaymentStrategy strategy = paymentFactory.getStrategy(successfulPayment.getPaymentMethod());
        PaymentResultDto result = strategy.refund(successfulPayment.getTransactionId(), refundTxn.getNetRefundAmount());

        refundTxn.setRefundGatewayTxnId(result.getTransactionId());
        refundTxn.setStatus(result.isSuccess() ? "COMPLETED" : "FAILED");
        refundTransactionRepository.save(refundTxn);

        if (result.isSuccess()) {
            notificationService.sendRefundInitiation(booking, refundTxn.getNetRefundAmount());
            notificationService.sendRefundCompletion(booking, refundTxn.getNetRefundAmount());
        } else {
            throw new RuntimeException("Refund Retry Failed: " + result.getMessage());
        }
    }
}
