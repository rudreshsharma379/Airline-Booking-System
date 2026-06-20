package com.airline.booking.controller;

import com.airline.booking.dto.ModificationConfirmationRequestDto;
import com.airline.booking.dto.ModificationQuoteDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.Flight;
import com.airline.booking.model.User;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.service.ModificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@PreAuthorize("hasRole('ROLE_PASSENGER')")
public class ModificationController {

    private final BookingRepository bookingRepository;
    private final ModificationService modificationService;
    private final com.airline.booking.service.PassengerModificationService passengerModificationService;
    private final com.airline.booking.service.SeatChangeService seatChangeService;

    public ModificationController(BookingRepository bookingRepository, 
                                  ModificationService modificationService,
                                  com.airline.booking.service.PassengerModificationService passengerModificationService,
                                  com.airline.booking.service.SeatChangeService seatChangeService) {
        this.bookingRepository = bookingRepository;
        this.modificationService = modificationService;
        this.passengerModificationService = passengerModificationService;
        this.seatChangeService = seatChangeService;
    }

    @GetMapping("/{bookingId}/modifications/alternatives")
    public ResponseEntity<List<Flight>> getAlternatives(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId,
            @RequestParam Long oldFlightId) {
        Booking booking = getBooking(bookingId, currentUser.getId());
        return ResponseEntity.ok(modificationService.getAlternatives(booking, oldFlightId));
    }

    @GetMapping("/{bookingId}/modifications/quote")
    public ResponseEntity<ModificationQuoteDto> getQuote(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId,
            @RequestParam Long oldFlightId,
            @RequestParam Long newFlightId) {
        Booking booking = getBooking(bookingId, currentUser.getId());
        return ResponseEntity.ok(modificationService.getQuote(booking, oldFlightId, newFlightId));
    }

    @PostMapping("/{bookingId}/modifications/confirm")
    public ResponseEntity<Void> confirmModification(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId,
            @RequestBody ModificationConfirmationRequestDto request) {
        Booking booking = getBooking(bookingId, currentUser.getId());
        modificationService.confirmModification(booking, request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{bookingId}/contact")
    public ResponseEntity<Void> updateContactInfo(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId,
            @RequestBody com.airline.booking.dto.ContactModificationRequestDto request) {
        Booking booking = getBooking(bookingId, currentUser.getId());
        passengerModificationService.updateContactInfo(booking, request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{bookingId}/tickets/{ticketId}/passenger")
    public ResponseEntity<Void> updatePassengerDetails(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId,
            @PathVariable Long ticketId,
            @RequestBody com.airline.booking.dto.PassengerModificationRequestDto request) {
        Booking booking = getBooking(bookingId, currentUser.getId());
        passengerModificationService.updatePassengerDetails(booking, ticketId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{bookingId}/tickets/{ticketId}/seat-options")
    public ResponseEntity<List<com.airline.booking.model.FlightSeat>> getAvailableSeats(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId,
            @PathVariable Long ticketId) {
        Booking booking = getBooking(bookingId, currentUser.getId());
        return ResponseEntity.ok(seatChangeService.getAvailableSeats(booking, ticketId));
    }

    @GetMapping("/{bookingId}/tickets/{ticketId}/seat-quote")
    public ResponseEntity<com.airline.booking.dto.SeatChangeQuoteDto> getSeatQuote(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId,
            @PathVariable Long ticketId,
            @RequestParam Long newSeatId) {
        Booking booking = getBooking(bookingId, currentUser.getId());
        return ResponseEntity.ok(seatChangeService.getQuote(booking, ticketId, newSeatId));
    }

    @PostMapping("/{bookingId}/tickets/{ticketId}/seat-change")
    public ResponseEntity<Void> changeSeat(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId,
            @PathVariable Long ticketId,
            @RequestBody com.airline.booking.dto.SeatChangeRequestDto request) {
        Booking booking = getBooking(bookingId, currentUser.getId());
        seatChangeService.changeSeat(booking, ticketId, request);
        return ResponseEntity.ok().build();
    }

    private Booking getBooking(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        return booking;
    }
}
