package com.airline.booking.service;

import com.airline.booking.dto.PaymentRequestDto;
import com.airline.booking.dto.PaymentResultDto;
import com.airline.booking.dto.SeatChangeQuoteDto;
import com.airline.booking.dto.SeatChangeRequestDto;
import com.airline.booking.model.*;
import com.airline.booking.repository.*;
import com.airline.booking.payment.PaymentFactory;
import com.airline.booking.payment.PaymentStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SeatChangeService {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final FlightSeatRepository flightSeatRepository;
    private final FlightRepository flightRepository;
    private final PaymentFactory paymentFactory;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final RefundTransactionRepository refundTransactionRepository;
    private final NotificationService notificationService;

    public SeatChangeService(BookingRepository bookingRepository,
                             TicketRepository ticketRepository,
                             FlightSeatRepository flightSeatRepository,
                             FlightRepository flightRepository,
                             PaymentFactory paymentFactory,
                             PaymentTransactionRepository paymentTransactionRepository,
                             RefundTransactionRepository refundTransactionRepository,
                             NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
        this.flightSeatRepository = flightSeatRepository;
        this.flightRepository = flightRepository;
        this.paymentFactory = paymentFactory;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.refundTransactionRepository = refundTransactionRepository;
        this.notificationService = notificationService;
    }

    public List<FlightSeat> getAvailableSeats(Booking booking, Long ticketId) {
        Ticket ticket = getTicketFromBooking(booking, ticketId);
        Flight flight = ticket.getFlight();

        return flightSeatRepository.findAll().stream()
                .filter(s -> s.getFlight().getId().equals(flight.getId()))
                .filter(s -> s.getStatus() == SeatStatus.AVAILABLE)
                .collect(Collectors.toList());
    }

    public SeatChangeQuoteDto getQuote(Booking booking, Long ticketId, Long newSeatId) {
        Ticket ticket = getTicketFromBooking(booking, ticketId);
        FlightSeat newSeat = flightSeatRepository.findById(newSeatId)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        if (!newSeat.getFlight().getId().equals(ticket.getFlight().getId())) {
            throw new RuntimeException("Seat does not belong to the ticket's flight");
        }

        BigDecimal oldPremium = ticket.getSeatPremium() != null ? ticket.getSeatPremium() : BigDecimal.ZERO;
        BigDecimal newPremium = newSeat.getPremiumPrice() != null ? newSeat.getPremiumPrice() : BigDecimal.ZERO;

        BigDecimal difference = newPremium.subtract(oldPremium);

        SeatChangeQuoteDto quote = new SeatChangeQuoteDto();
        quote.setTicketId(ticketId);
        quote.setOldSeatId(ticket.getFlightSeat() != null ? ticket.getFlightSeat().getId() : null);
        quote.setNewSeatId(newSeatId);
        quote.setOldSeatPremium(oldPremium);
        quote.setNewSeatPremium(newPremium);
        quote.setFareDifference(difference);

        if (difference.compareTo(BigDecimal.ZERO) > 0) {
            quote.setNetPayable(difference.setScale(2, RoundingMode.HALF_UP));
            quote.setNetRefundable(BigDecimal.ZERO);
        } else {
            quote.setNetPayable(BigDecimal.ZERO);
            quote.setNetRefundable(difference.abs().setScale(2, RoundingMode.HALF_UP));
        }

        return quote;
    }

    @Transactional
    public void changeSeat(Booking booking, Long ticketId, SeatChangeRequestDto request) {
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("Only CONFIRMED bookings can modify seats");
        }

        Ticket ticket = getTicketFromBooking(booking, ticketId);
        Flight flight = ticket.getFlight();
        FlightSeat newSeat = flightSeatRepository.findById(request.getNewSeatId())
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        if (newSeat.getStatus() != SeatStatus.AVAILABLE) {
            throw new RuntimeException("Seat is no longer available");
        }
        if (!newSeat.getFlight().getId().equals(flight.getId())) {
            throw new RuntimeException("Seat does not belong to the ticket's flight");
        }

        BigDecimal oldPremium = ticket.getSeatPremium() != null ? ticket.getSeatPremium() : BigDecimal.ZERO;
        BigDecimal newPremium = newSeat.getPremiumPrice() != null ? newSeat.getPremiumPrice() : BigDecimal.ZERO;
        BigDecimal difference = newPremium.subtract(oldPremium);

        // Financial processing
        if (difference.compareTo(BigDecimal.ZERO) > 0) {
            if (request.getPaymentRequest() == null) {
                throw new RuntimeException("Payment details required for seat upgrade");
            }
            PaymentStrategy strategy = paymentFactory.getStrategy(request.getPaymentRequest().getPaymentMethod());
            PaymentResultDto paymentResult = strategy.process(request.getPaymentRequest(), difference, booking.getId());
            if (!paymentResult.isSuccess()) {
                throw new RuntimeException("Seat Upgrade Payment Failed: " + paymentResult.getMessage());
            }
        } else if (difference.compareTo(BigDecimal.ZERO) < 0) {
            BigDecimal amountToRefund = difference.abs();
            PaymentTransaction successfulPayment = paymentTransactionRepository.findByBookingId(booking.getId()).stream()
                    .filter(t -> "SUCCESS".equals(t.getStatus()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No original payment found to refund"));

            PaymentStrategy strategy = paymentFactory.getStrategy(successfulPayment.getPaymentMethod());
            PaymentResultDto refundResult = strategy.refund(successfulPayment.getTransactionId(), amountToRefund);

            RefundTransaction refundTxn = new RefundTransaction(
                    booking.getId(),
                    successfulPayment.getTransactionId(),
                    refundResult.getTransactionId(),
                    oldPremium,
                    BigDecimal.ZERO, // No penalty for seat changes
                    amountToRefund,
                    refundResult.isSuccess() ? "COMPLETED" : "FAILED"
            );
            refundTransactionRepository.save(refundTxn);
        }

        // Inventory swap
        FlightSeat oldSeat = ticket.getFlightSeat();
        if (oldSeat != null) {
            oldSeat.setStatus(SeatStatus.AVAILABLE);
            flightSeatRepository.save(oldSeat);
            adjustCabinAvailability(flight, oldSeat.getSeatClass(), 1);
        }

        newSeat.setStatus(SeatStatus.BOOKED);
        flightSeatRepository.save(newSeat);
        adjustCabinAvailability(flight, newSeat.getSeatClass(), -1);

        ticket.setFlightSeat(newSeat);
        ticket.setSeatPremium(newPremium);
        ticket.setTicketNumber(UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        ticketRepository.save(ticket);
        
        flightRepository.save(flight);

        booking.setTotalAmount(booking.getTotalAmount().add(difference));
        bookingRepository.save(booking);

        notificationService.sendBookingConfirmation(booking);
    }

    private Ticket getTicketFromBooking(Booking booking, Long ticketId) {
        return booking.getTickets().stream()
                .filter(t -> t.getId().equals(ticketId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Ticket not found in booking"));
    }

    private void adjustCabinAvailability(Flight flight, TravelClass travelClass, int delta) {
        switch (travelClass) {
            case ECONOMY: flight.setAvailableEconomySeats(flight.getAvailableEconomySeats() + delta); break;
            case PREMIUM_ECONOMY: flight.setAvailablePremiumEconomySeats(flight.getAvailablePremiumEconomySeats() + delta); break;
            case BUSINESS: flight.setAvailableBusinessSeats(flight.getAvailableBusinessSeats() + delta); break;
            case FIRST_CLASS: flight.setAvailableFirstClassSeats(flight.getAvailableFirstClassSeats() + delta); break;
        }
    }
}
