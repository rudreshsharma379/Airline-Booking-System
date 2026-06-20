package com.airline.booking.service;

import com.airline.booking.dto.TicketDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.BookingStatus;
import com.airline.booking.model.Ticket;
import com.airline.booking.model.User;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.UserRepository;
import com.airline.booking.state.BookingContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import com.airline.booking.model.Flight;
import com.airline.booking.model.FlightSeat;
import com.airline.booking.model.PassengerProfile;
import com.airline.booking.model.SeatStatus;
import com.airline.booking.dto.PaymentRequestDto;

@Service
public class BookingStateService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final com.airline.booking.repository.FlightRepository flightRepository;
    private final com.airline.booking.repository.PassengerProfileRepository passengerProfileRepository;
    private final com.airline.booking.repository.TicketRepository ticketRepository;
    private final com.airline.booking.repository.FlightSeatRepository flightSeatRepository;
    private final NotificationService notificationService;
    private final com.airline.booking.payment.PaymentFactory paymentFactory;
    private final com.airline.booking.service.FareCalculationService fareCalculationService;
    private final com.airline.booking.service.RefundService refundService;

    public BookingStateService(BookingRepository bookingRepository, UserRepository userRepository, 
            com.airline.booking.repository.FlightRepository flightRepository,
            com.airline.booking.repository.PassengerProfileRepository passengerProfileRepository,
            com.airline.booking.repository.TicketRepository ticketRepository,
            com.airline.booking.repository.FlightSeatRepository flightSeatRepository,
            NotificationService notificationService,
            com.airline.booking.payment.PaymentFactory paymentFactory,
            com.airline.booking.service.FareCalculationService fareCalculationService,
            com.airline.booking.service.RefundService refundService) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.flightRepository = flightRepository;
        this.passengerProfileRepository = passengerProfileRepository;
        this.ticketRepository = ticketRepository;
        this.flightSeatRepository = flightSeatRepository;
        this.notificationService = notificationService;
        this.paymentFactory = paymentFactory;
        this.fareCalculationService = fareCalculationService;
        this.refundService = refundService;
    }

    @Transactional
    public Booking initiateBooking(com.airline.booking.dto.InitiateBookingRequestDto request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Flight> flights = flightRepository.findAllById(request.getFlightIds());
        if (flights.isEmpty() || flights.size() != request.getFlightIds().size()) {
            throw new RuntimeException("One or more flights not found");
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setFlights(flights);
        booking.setBookingReference(generatePNR());
        booking.setBookingDate(LocalDateTime.now());
        booking.setExpiryTime(LocalDateTime.now().plusMinutes(30));
        booking.setStatus(BookingStatus.INITIATED);
        booking.setTotalAmount(BigDecimal.ZERO);

        return bookingRepository.save(booking);
    }

    @Transactional
    public void submitPassengers(Long bookingId, com.airline.booking.dto.PassengerSubmissionRequestDto request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        // Validate mandatory contact
        if (request.getContact() == null || request.getContact().getEmail() == null || request.getContact().getPhone() == null) {
            throw new RuntimeException("Contact information is mandatory");
        }
        
        booking.setContactEmail(request.getContact().getEmail());
        booking.setContactPhone(request.getContact().getPhone());

        List<Ticket> generatedTickets = new java.util.ArrayList<>();

        for (com.airline.booking.dto.PassengerRequestDto pDto : request.getPassengers()) {
            if (pDto.getFirstName() == null || pDto.getLastName() == null || pDto.getDateOfBirth() == null || pDto.getGender() == null) {
                throw new RuntimeException("Passenger name, DOB, and gender are mandatory");
            }

            PassengerProfile profile;
            if (pDto.getExistingProfileId() != null) {
                profile = passengerProfileRepository.findById(pDto.getExistingProfileId())
                        .orElseThrow(() -> new RuntimeException("Passenger profile not found"));
                
                // Validate name match
                if (!profile.getFirstName().equalsIgnoreCase(pDto.getFirstName()) || !profile.getLastName().equalsIgnoreCase(pDto.getLastName())) {
                    throw new RuntimeException("Passenger name does not match existing ID document/profile");
                }
            } else {
                profile = new PassengerProfile();
                profile.setUser(booking.getUser());
                profile.setFirstName(pDto.getFirstName());
                profile.setLastName(pDto.getLastName());
                profile.setDateOfBirth(pDto.getDateOfBirth());
                profile.setGender(pDto.getGender());
                profile.setDocumentNumber(pDto.getDocumentNumber());
                profile.setFrequentFlyerNumber(pDto.getFrequentFlyerNumber());
                profile.setMealPreference(pDto.getMealPreference());
                profile.setSeatPreference(pDto.getSeatPreference());
                profile.setSpecialAssistance(pDto.getSpecialAssistance());
                
                // Calculate isAdult
                long age = java.time.temporal.ChronoUnit.YEARS.between(pDto.getDateOfBirth(), LocalDate.now());
                profile.setIsAdult(age >= 18);
                
                profile = passengerProfileRepository.save(profile);
            }

            // Create tickets for each flight leg
            for (Flight flight : booking.getFlights()) {
                Ticket ticket = new Ticket();
                ticket.setBooking(booking);
                ticket.setFlight(flight);
                ticket.setPassengerProfile(profile);
                ticket.setTicketNumber(java.util.UUID.randomUUID().toString().substring(0, 10).toUpperCase());
                // base fare can be derived from flight here
                ticket.setBaseFare(flight.getBasePrice()); 
                ticketRepository.save(ticket);
                generatedTickets.add(ticket);
                
                booking.setTotalAmount(booking.getTotalAmount().add(ticket.getBaseFare()));
            }
        }

        BookingContext context = new BookingContext(booking, bookingRepository);
        context.processPassengerDetails(generatedTickets);
    }

    @Transactional
    public void proceedToPayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        BookingContext context = new BookingContext(booking, bookingRepository);
        context.processPayment();
    }
    
    @Transactional
    public void confirmPayment(Long bookingId, PaymentRequestDto request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() != com.airline.booking.model.BookingStatus.PAYMENT_PENDING) {
            throw new RuntimeException("Booking is not in PAYMENT_PENDING state. Current state: " + booking.getStatus());
        }

        // Recalculate amount dynamically
        com.airline.booking.dto.FareSummaryDto fareSummary = fareCalculationService.calculateFareSummary(bookingId, request.getPromoCode());
        BigDecimal amountToCharge = fareSummary.getFinalPayableAmount();

        // Process actual payment via thread-safe PaymentManager
        com.airline.booking.dto.PaymentResultDto result = com.airline.booking.singleton.PaymentManager.getInstance().processPayment(request, amountToCharge, bookingId);
        
        if (!result.isSuccess()) {
            throw new RuntimeException("Payment Failed: " + result.getMessage());
        }

        // Update the booking amount to the dynamically charged amount
        booking.setTotalAmount(amountToCharge);

        BookingContext context = new BookingContext(booking, bookingRepository);
        context.processPayment(); // this transitions to CONFIRMED

        // Permanent seat assignment and inventory decrement
        for (Ticket ticket : booking.getTickets()) {
            FlightSeat seat = ticket.getFlightSeat();
            Flight flight = ticket.getFlight();
            if (seat != null) {
                seat.setStatus(SeatStatus.BOOKED);
                flightSeatRepository.save(seat);
                
                // Decrement inventory via thread-safe FlightManager
                com.airline.booking.singleton.FlightManager.getInstance().allocateSeat(flight.getId(), seat.getSeatClass());
            }
        }
        
        bookingRepository.save(booking);
        
        notificationService.sendBookingConfirmation(booking);
    }

    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        LocalDateTime earliestDeparture = booking.getFlights().stream()
                .map(Flight::getDepartureTime)
                .min(LocalDateTime::compareTo)
                .orElse(LocalDateTime.MAX);

        if (LocalDateTime.now().plusHours(2).isAfter(earliestDeparture)) {
            throw new RuntimeException("Cancellations are not permitted within 2 hours of departure.");
        }

        boolean wasConfirmed = booking.getStatus() == com.airline.booking.model.BookingStatus.CONFIRMED;

        // Release seats and increment inventory
        if (booking.getStatus() == com.airline.booking.model.BookingStatus.CONFIRMED ||
            booking.getStatus() == com.airline.booking.model.BookingStatus.PAYMENT_PENDING) {
            
            for (Ticket ticket : booking.getTickets()) {
                FlightSeat seat = ticket.getFlightSeat();
                Flight flight = ticket.getFlight();
                if (seat != null) {
                    seat.setStatus(com.airline.booking.model.SeatStatus.AVAILABLE);
                    flightSeatRepository.save(seat);
                    
                    if (booking.getStatus() == com.airline.booking.model.BookingStatus.CONFIRMED) {
                        // Increment inventory via thread-safe FlightManager
                        com.airline.booking.singleton.FlightManager.getInstance().releaseSeat(flight.getId(), seat.getSeatClass());
                    }
                }
            }
        }
        
        if (wasConfirmed) {
            com.airline.booking.singleton.PaymentManager.getInstance().processRefund(booking);
            booking.setStatus(com.airline.booking.model.BookingStatus.REFUNDED);
        } else {
            booking.setStatus(com.airline.booking.model.BookingStatus.CANCELLED);
        }
        
        bookingRepository.save(booking);

        if (wasConfirmed) {
            notificationService.sendCancellationConfirmation(booking);
        }
    }

    @Transactional
    public void partialCancelBooking(Long bookingId, List<Long> ticketIds) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() != com.airline.booking.model.BookingStatus.CONFIRMED) {
            throw new RuntimeException("Only CONFIRMED bookings can be partially cancelled.");
        }

        List<Ticket> activeTickets = booking.getTickets().stream()
                .filter(t -> "ACTIVE".equals(t.getStatus()))
                .collect(java.util.stream.Collectors.toList());

        List<Ticket> ticketsToCancel = activeTickets.stream()
                .filter(t -> ticketIds.contains(t.getId()))
                .collect(java.util.stream.Collectors.toList());

        if (ticketsToCancel.isEmpty()) {
            throw new RuntimeException("No active tickets found for provided IDs.");
        }

        if (ticketsToCancel.size() == activeTickets.size()) {
            throw new RuntimeException("Cannot partially cancel all tickets. Use full cancellation instead.");
        }

        LocalDateTime earliestDeparture = ticketsToCancel.stream()
                .map(t -> t.getFlight().getDepartureTime())
                .min(LocalDateTime::compareTo)
                .orElse(LocalDateTime.MAX);

        if (LocalDateTime.now().plusHours(2).isAfter(earliestDeparture)) {
            throw new RuntimeException("Cancellations are not permitted within 2 hours of departure.");
        }

        BigDecimal totalFareToCancel = BigDecimal.ZERO;

        for (Ticket ticket : ticketsToCancel) {
            ticket.setStatus("CANCELLED");
            ticketRepository.save(ticket);

            FlightSeat seat = ticket.getFlightSeat();
            Flight flight = ticket.getFlight();
            if (seat != null) {
                seat.setStatus(SeatStatus.AVAILABLE);
                flightSeatRepository.save(seat);

                // Increment inventory via thread-safe FlightManager
                com.airline.booking.singleton.FlightManager.getInstance().releaseSeat(flight.getId(), seat.getSeatClass());
            }

            BigDecimal seatTotal = ticket.getBaseFare().add(ticket.getSeatPremium() != null ? ticket.getSeatPremium() : BigDecimal.ZERO);
            totalFareToCancel = totalFareToCancel.add(seatTotal);
        }

        booking.setTotalAmount(booking.getTotalAmount().subtract(totalFareToCancel));
        bookingRepository.save(booking);

        com.airline.booking.singleton.PaymentManager.getInstance().processPartialRefund(booking, ticketsToCancel);
        notificationService.sendPartialCancellationConfirmation(booking);
    }

    private String generatePNR() {
        return UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
