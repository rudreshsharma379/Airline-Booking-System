package com.airline.booking.service;

import com.airline.booking.dto.*;
import com.airline.booking.model.*;
import com.airline.booking.repository.*;
import com.airline.booking.payment.PaymentFactory;
import com.airline.booking.payment.PaymentStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ModificationService {

    private static final BigDecimal MODIFICATION_FEE = new BigDecimal("50.00");

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;
    private final FlightSeatRepository flightSeatRepository;
    private final PaymentFactory paymentFactory;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final RefundTransactionRepository refundTransactionRepository;
    private final NotificationService notificationService;

    public ModificationService(BookingRepository bookingRepository,
                               FlightRepository flightRepository,
                               TicketRepository ticketRepository,
                               FlightSeatRepository flightSeatRepository,
                               PaymentFactory paymentFactory,
                               PaymentTransactionRepository paymentTransactionRepository,
                               RefundTransactionRepository refundTransactionRepository,
                               NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.ticketRepository = ticketRepository;
        this.flightSeatRepository = flightSeatRepository;
        this.paymentFactory = paymentFactory;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.refundTransactionRepository = refundTransactionRepository;
        this.notificationService = notificationService;
    }

    public List<Flight> getAlternatives(Booking booking, Long oldFlightId) {
        Flight oldFlight = flightRepository.findById(oldFlightId)
                .orElseThrow(() -> new RuntimeException("Old flight not found"));
                
        if (!booking.getFlights().contains(oldFlight)) {
            throw new RuntimeException("Booking does not contain the specified old flight");
        }

        return flightRepository.findAll().stream()
                .filter(f -> f.getDepartureAirport().getId().equals(oldFlight.getDepartureAirport().getId()))
                .filter(f -> f.getArrivalAirport().getId().equals(oldFlight.getArrivalAirport().getId()))
                .filter(f -> f.getDepartureTime().isAfter(LocalDateTime.now()))
                .filter(f -> !f.getId().equals(oldFlightId))
                .collect(Collectors.toList());
    }

    public ModificationQuoteDto getQuote(Booking booking, Long oldFlightId, Long newFlightId) {
        Flight oldFlight = flightRepository.findById(oldFlightId).orElseThrow();
        Flight newFlight = flightRepository.findById(newFlightId).orElseThrow();

        List<Ticket> affectedTickets = booking.getTickets().stream()
                .filter(t -> t.getFlight().getId().equals(oldFlightId))
                .collect(Collectors.toList());

        BigDecimal oldTotalFare = BigDecimal.ZERO;
        for (Ticket t : affectedTickets) {
            oldTotalFare = oldTotalFare.add(t.getBaseFare()).add(t.getSeatPremium());
        }

        // We only estimate the new fare based on base price, assuming they haven't picked new seats yet.
        // Actually, they will pick new seats before confirming, so the quote just shows the base fare difference.
        // Wait, if they pick seats before confirm, maybe the front-end handles adding seat premiums?
        // Let's just compare base fares + modification fee.
        BigDecimal newBaseTotalFare = newFlight.getBasePrice().multiply(new BigDecimal(affectedTickets.size()));

        BigDecimal fareDifference = newBaseTotalFare.subtract(oldTotalFare);
        BigDecimal netDifference = fareDifference.add(MODIFICATION_FEE);

        ModificationQuoteDto quote = new ModificationQuoteDto();
        quote.setOldFlightId(oldFlightId);
        quote.setNewFlightId(newFlightId);
        quote.setOldTotalFare(oldTotalFare);
        quote.setNewTotalFare(newBaseTotalFare);
        quote.setModificationFee(MODIFICATION_FEE);
        quote.setFareDifference(fareDifference);

        if (netDifference.compareTo(BigDecimal.ZERO) > 0) {
            quote.setNetPayable(netDifference.setScale(2, RoundingMode.HALF_UP));
            quote.setNetRefundable(BigDecimal.ZERO);
        } else {
            quote.setNetPayable(BigDecimal.ZERO);
            quote.setNetRefundable(netDifference.abs().setScale(2, RoundingMode.HALF_UP));
        }

        return quote;
    }

    @Transactional
    public void confirmModification(Booking booking, ModificationConfirmationRequestDto request) {
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("Only CONFIRMED bookings can be modified");
        }

        Flight oldFlight = flightRepository.findById(request.getOldFlightId()).orElseThrow();
        Flight newFlight = flightRepository.findById(request.getNewFlightId()).orElseThrow();

        List<Ticket> affectedTickets = booking.getTickets().stream()
                .filter(t -> t.getFlight().getId().equals(request.getOldFlightId()))
                .collect(Collectors.toList());

        BigDecimal oldTotalFare = BigDecimal.ZERO;
        for (Ticket t : affectedTickets) {
            oldTotalFare = oldTotalFare.add(t.getBaseFare()).add(t.getSeatPremium());
        }

        BigDecimal newTotalFare = BigDecimal.ZERO;

        // Process new seats
        for (Ticket ticket : affectedTickets) {
            TicketSeatSelectionDto selection = request.getNewSeatSelections().stream()
                    .filter(s -> s.getTicketId().equals(ticket.getId()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Missing seat selection for ticket " + ticket.getId()));

            FlightSeat newSeat = flightSeatRepository.findById(selection.getNewFlightSeatId()).orElseThrow();
            
            if (newSeat.getStatus() != SeatStatus.AVAILABLE) {
                throw new RuntimeException("Selected seat is no longer available");
            }
            if (!newSeat.getFlight().getId().equals(newFlight.getId())) {
                throw new RuntimeException("Selected seat does not belong to the new flight");
            }

            newTotalFare = newTotalFare.add(newFlight.getBasePrice()).add(newSeat.getPremiumPrice());
        }

        BigDecimal fareDifference = newTotalFare.subtract(oldTotalFare);
        BigDecimal netDifference = fareDifference.add(MODIFICATION_FEE);

        // Process Payments / Refunds
        if (netDifference.compareTo(BigDecimal.ZERO) > 0) {
            if (request.getPaymentRequest() == null) {
                throw new RuntimeException("Payment details required for upgrade");
            }
            PaymentStrategy strategy = paymentFactory.getStrategy(request.getPaymentRequest().getPaymentMethod());
            PaymentResultDto paymentResult = strategy.process(request.getPaymentRequest(), netDifference, booking.getId());
            if (!paymentResult.isSuccess()) {
                throw new RuntimeException("Modification Payment Failed: " + paymentResult.getMessage());
            }
        } else if (netDifference.compareTo(BigDecimal.ZERO) < 0) {
            BigDecimal amountToRefund = netDifference.abs();
            // Find original payment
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
                    oldTotalFare,
                    MODIFICATION_FEE,
                    amountToRefund,
                    refundResult.isSuccess() ? "COMPLETED" : "FAILED"
            );
            refundTransactionRepository.save(refundTxn);
        }

        // Apply changes
        for (Ticket ticket : affectedTickets) {
            // Release old seat
            if (ticket.getFlightSeat() != null) {
                FlightSeat oldSeat = ticket.getFlightSeat();
                oldSeat.setStatus(SeatStatus.AVAILABLE);
                flightSeatRepository.save(oldSeat);
                
                switch (oldSeat.getSeatClass()) {
                    case ECONOMY: oldFlight.setAvailableEconomySeats(oldFlight.getAvailableEconomySeats() + 1); break;
                    case PREMIUM_ECONOMY: oldFlight.setAvailablePremiumEconomySeats(oldFlight.getAvailablePremiumEconomySeats() + 1); break;
                    case BUSINESS: oldFlight.setAvailableBusinessSeats(oldFlight.getAvailableBusinessSeats() + 1); break;
                    case FIRST_CLASS: oldFlight.setAvailableFirstClassSeats(oldFlight.getAvailableFirstClassSeats() + 1); break;
                }
            }

            TicketSeatSelectionDto selection = request.getNewSeatSelections().stream()
                    .filter(s -> s.getTicketId().equals(ticket.getId()))
                    .findFirst().get();

            FlightSeat newSeat = flightSeatRepository.findById(selection.getNewFlightSeatId()).get();
            newSeat.setStatus(SeatStatus.BOOKED);
            flightSeatRepository.save(newSeat);

            switch (newSeat.getSeatClass()) {
                case ECONOMY: newFlight.setAvailableEconomySeats(newFlight.getAvailableEconomySeats() - 1); break;
                case PREMIUM_ECONOMY: newFlight.setAvailablePremiumEconomySeats(newFlight.getAvailablePremiumEconomySeats() - 1); break;
                case BUSINESS: newFlight.setAvailableBusinessSeats(newFlight.getAvailableBusinessSeats() - 1); break;
                case FIRST_CLASS: newFlight.setAvailableFirstClassSeats(newFlight.getAvailableFirstClassSeats() - 1); break;
            }

            ticket.setFlight(newFlight);
            ticket.setFlightSeat(newSeat);
            ticket.setBaseFare(newFlight.getBasePrice());
            ticket.setSeatPremium(newSeat.getPremiumPrice());
            ticket.setTicketNumber(UUID.randomUUID().toString().substring(0, 10).toUpperCase());
            ticketRepository.save(ticket);
        }

        flightRepository.save(oldFlight);
        flightRepository.save(newFlight);

        // Update booking flights collection
        List<Flight> currentFlights = booking.getFlights();
        currentFlights.remove(oldFlight);
        currentFlights.add(newFlight);
        booking.setFlights(currentFlights);
        
        // Update booking total amount
        booking.setTotalAmount(booking.getTotalAmount().add(netDifference)); // adjust total
        bookingRepository.save(booking);

        notificationService.sendModificationConfirmation(booking);
    }
}
