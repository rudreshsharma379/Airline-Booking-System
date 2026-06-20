package com.airline.booking.service;

import com.airline.booking.dto.ContactModificationRequestDto;
import com.airline.booking.dto.PassengerModificationRequestDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.PassengerProfile;
import com.airline.booking.model.Ticket;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.PassengerProfileRepository;
import com.airline.booking.repository.TicketRepository;
import com.airline.booking.payment.PaymentFactory;
import com.airline.booking.payment.PaymentStrategy;
import com.airline.booking.dto.PaymentResultDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PassengerModificationService {

    private static final BigDecimal NAME_CHANGE_FEE = new BigDecimal("15.00");

    private final BookingRepository bookingRepository;
    private final PassengerProfileRepository passengerProfileRepository;
    private final TicketRepository ticketRepository;
    private final PaymentFactory paymentFactory;
    private final NotificationService notificationService;

    public PassengerModificationService(BookingRepository bookingRepository,
                                        PassengerProfileRepository passengerProfileRepository,
                                        TicketRepository ticketRepository,
                                        PaymentFactory paymentFactory,
                                        NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.passengerProfileRepository = passengerProfileRepository;
        this.ticketRepository = ticketRepository;
        this.paymentFactory = paymentFactory;
        this.notificationService = notificationService;
    }

    @Transactional
    public void updateContactInfo(Booking booking, ContactModificationRequestDto request) {
        if (request.getContactEmail() != null && !request.getContactEmail().isEmpty()) {
            booking.setContactEmail(request.getContactEmail());
        }
        if (request.getContactPhone() != null && !request.getContactPhone().isEmpty()) {
            booking.setContactPhone(request.getContactPhone());
        }
        bookingRepository.save(booking);
    }

    @Transactional
    public void updatePassengerDetails(Booking booking, Long ticketId, PassengerModificationRequestDto request) {
        Ticket ticket = booking.getTickets().stream()
                .filter(t -> t.getId().equals(ticketId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Ticket not found in booking"));

        PassengerProfile profile = ticket.getPassengerProfile();
        boolean nameChanged = false;

        if (request.getFirstName() != null && !request.getFirstName().equalsIgnoreCase(profile.getFirstName())) {
            nameChanged = true;
        }
        if (request.getLastName() != null && !request.getLastName().equalsIgnoreCase(profile.getLastName())) {
            nameChanged = true;
        }

        if (nameChanged) {
            if (request.getDocumentNumber() == null || request.getDocumentNumber().isEmpty()) {
                throw new RuntimeException("Document number is required for name changes");
            }
            if (request.getPaymentRequest() == null) {
                throw new RuntimeException("Payment details required for name change fee");
            }

            PaymentStrategy strategy = paymentFactory.getStrategy(request.getPaymentRequest().getPaymentMethod());
            PaymentResultDto result = strategy.process(request.getPaymentRequest(), NAME_CHANGE_FEE, booking.getId());

            if (!result.isSuccess()) {
                throw new RuntimeException("Name change payment failed: " + result.getMessage());
            }

            profile.setFirstName(request.getFirstName());
            profile.setLastName(request.getLastName());
            profile.setDocumentNumber(request.getDocumentNumber());
            
            // Mint new ticket number
            ticket.setTicketNumber(UUID.randomUUID().toString().substring(0, 10).toUpperCase());
            ticketRepository.save(ticket);

            // Update booking total
            booking.setTotalAmount(booking.getTotalAmount().add(NAME_CHANGE_FEE));
            bookingRepository.save(booking);
        }

        if (request.getMealPreference() != null) {
            profile.setMealPreference(request.getMealPreference());
        }
        if (request.getSpecialAssistance() != null) {
            profile.setSpecialAssistance(request.getSpecialAssistance());
        }
        
        passengerProfileRepository.save(profile);

        if (nameChanged) {
            notificationService.sendBookingConfirmation(booking); // sending updated ticket
        }
    }
}
