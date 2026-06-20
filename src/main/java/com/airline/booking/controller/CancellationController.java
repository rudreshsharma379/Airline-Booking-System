package com.airline.booking.controller;

import com.airline.booking.dto.CancellationQuoteDto;
import com.airline.booking.dto.PartialCancellationQuoteDto;
import com.airline.booking.dto.PartialCancellationRequestDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.User;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.service.BookingStateService;
import com.airline.booking.service.RefundService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@PreAuthorize("hasRole('ROLE_PASSENGER')")
public class CancellationController {

    private final BookingRepository bookingRepository;
    private final RefundService refundService;
    private final BookingStateService bookingStateService;

    public CancellationController(BookingRepository bookingRepository, RefundService refundService, BookingStateService bookingStateService) {
        this.bookingRepository = bookingRepository;
        this.refundService = refundService;
        this.bookingStateService = bookingStateService;
    }

    @GetMapping("/{bookingId}/cancellation-quote")
    public ResponseEntity<CancellationQuoteDto> getCancellationQuote(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
                
        if (!booking.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }

        return ResponseEntity.ok(refundService.getCancellationQuote(booking));
    }

    @PostMapping("/{bookingId}/partial-cancel/quote")
    public ResponseEntity<PartialCancellationQuoteDto> getPartialCancellationQuote(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId,
            @RequestBody PartialCancellationRequestDto request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
                
        if (!booking.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }

        return ResponseEntity.ok(refundService.getPartialCancellationQuote(booking, request.getTicketIds()));
    }

    @PostMapping("/{bookingId}/partial-cancel")
    public ResponseEntity<Void> partialCancelBooking(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId,
            @RequestBody PartialCancellationRequestDto request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
                
        if (!booking.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }

        bookingStateService.partialCancelBooking(bookingId, request.getTicketIds());
        return ResponseEntity.ok().build();
    }
}
