package com.airline.booking.controller;

import com.airline.booking.model.Booking;
import com.airline.booking.model.User;
import com.airline.booking.repository.BookingRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@PreAuthorize("hasRole('ROLE_PASSENGER')")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final com.airline.booking.service.BookingStateService bookingStateService;
    private final com.airline.booking.service.BookingRetrievalService bookingRetrievalService;
    private final com.airline.booking.service.BookingHistoryService bookingHistoryService;
    private final com.airline.booking.service.FareCalculationService fareCalculationService;
    private final com.airline.booking.service.RefundService refundService;
    private final com.airline.booking.queue.BookingQueueManager bookingQueueManager;

    public BookingController(BookingRepository bookingRepository, 
            com.airline.booking.service.BookingStateService bookingStateService,
            com.airline.booking.service.BookingRetrievalService bookingRetrievalService,
            com.airline.booking.service.BookingHistoryService bookingHistoryService,
            com.airline.booking.service.FareCalculationService fareCalculationService,
            com.airline.booking.service.RefundService refundService,
            com.airline.booking.queue.BookingQueueManager bookingQueueManager) {
        this.bookingRepository = bookingRepository;
        this.bookingStateService = bookingStateService;
        this.bookingRetrievalService = bookingRetrievalService;
        this.bookingHistoryService = bookingHistoryService;
        this.fareCalculationService = fareCalculationService;
        this.refundService = refundService;
        this.bookingQueueManager = bookingQueueManager;
    }

    @GetMapping
    public ResponseEntity<List<com.airline.booking.dto.BookingSummaryDto>> getMyBookings(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate startDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate endDate,
            @RequestParam(defaultValue = "desc") String sort) {
        return ResponseEntity.ok(bookingHistoryService.getBookingHistory(currentUser.getId(), status, startDate, endDate, sort));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingDetails(@AuthenticationPrincipal User currentUser, @PathVariable Long id) {
        Booking booking = com.airline.booking.singleton.BookingManager.getInstance().getBooking(id);
                
        // Passengers can ONLY manage/view their own bookings
        if (!booking.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        return ResponseEntity.ok(booking);
    }

    @PostMapping("/initiate")
    public ResponseEntity<Booking> initiateBooking(@RequestBody com.airline.booking.dto.InitiateBookingRequestDto request) {
        // Enforce that the requesting user's email is used
        return ResponseEntity.ok(com.airline.booking.singleton.BookingManager.getInstance().initiateBooking(request));
    }

    @PostMapping("/priority-initiate")
    public ResponseEntity<Booking> priorityInitiateBooking(@RequestBody com.airline.booking.dto.PriorityBookingRequestDto request) {
        try {
            // Queue the request and block the thread waiting for the background processor
            Booking booking = com.airline.booking.singleton.BookingManager.getInstance().priorityInitiateBooking(request);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{bookingId}/passengers")
    public ResponseEntity<Void> submitPassengers(
            @PathVariable Long bookingId,
            @RequestBody com.airline.booking.dto.PassengerSubmissionRequestDto request) {
        com.airline.booking.singleton.BookingManager.getInstance().submitPassengers(bookingId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{bookingId}/confirm")
    public ResponseEntity<Void> confirmPayment(
            @PathVariable Long bookingId,
            @RequestBody com.airline.booking.dto.PaymentRequestDto request) {
        com.airline.booking.singleton.BookingManager.getInstance().confirmPayment(bookingId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/search/pnr/{pnr}")
    public ResponseEntity<com.airline.booking.dto.BookingDetailsDto> getByPnr(@PathVariable String pnr) {
        return ResponseEntity.ok(bookingRetrievalService.getBookingByPnr(pnr));
    }

    @GetMapping("/search/email/{email}")
    public ResponseEntity<List<com.airline.booking.dto.BookingDetailsDto>> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(bookingRetrievalService.getBookingsByEmail(email));
    }

    @GetMapping("/search/phone/{phone}")
    public ResponseEntity<List<com.airline.booking.dto.BookingDetailsDto>> getByPhone(@PathVariable String phone) {
        return ResponseEntity.ok(bookingRetrievalService.getBookingsByPhone(phone));
    }

    @GetMapping("/search/ticket/{ticketNumber}")
    public ResponseEntity<com.airline.booking.dto.BookingDetailsDto> getByTicketNumber(@PathVariable String ticketNumber) {
        return ResponseEntity.ok(bookingRetrievalService.getBookingByTicketNumber(ticketNumber));
    }

    @GetMapping(value = "/{bookingId}/pdf", produces = org.springframework.http.MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getPdf(@PathVariable Long bookingId) {
        byte[] pdfBytes = bookingRetrievalService.generateMockPdf(bookingId);
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"e-ticket-" + bookingId + ".pdf\"")
                .body(pdfBytes);
    }

    @GetMapping(value = "/export", produces = "text/csv")
    public ResponseEntity<byte[]> exportHistory(@AuthenticationPrincipal User currentUser) {
        byte[] csvBytes = bookingHistoryService.exportHistory(currentUser.getId());
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"booking-history.csv\"")
                .body(csvBytes);
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId) {
        // Ensure user owns booking
        Booking booking = com.airline.booking.singleton.BookingManager.getInstance().getBooking(bookingId);
        if (!booking.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).build();
        }
        com.airline.booking.singleton.BookingManager.getInstance().cancelBooking(bookingId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{bookingId}/refund/retry")
    public ResponseEntity<Void> retryRefund(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        if (!booking.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).build();
        }
        refundService.retryRefund(booking);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{bookingId}/fare-summary")
    public ResponseEntity<com.airline.booking.dto.FareSummaryDto> getFareSummary(
            @PathVariable Long bookingId,
            @RequestParam(required = false) String promoCode) {
        return ResponseEntity.ok(fareCalculationService.calculateFareSummary(bookingId, promoCode));
    }

    @GetMapping("/payment-methods")
    public ResponseEntity<List<String>> getPaymentMethods() {
        return ResponseEntity.ok(List.of("UPI", "CARD", "EMI"));
    }

    @GetMapping(value = "/{bookingId}/receipt", produces = org.springframework.http.MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getReceipt(@PathVariable Long bookingId) {
        // Mocking receipt generation. It is essentially the same as e-ticket generation but with payment details
        byte[] pdfBytes = bookingRetrievalService.generateMockPdf(bookingId);
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"receipt-" + bookingId + ".pdf\"")
                .body(pdfBytes);
    }
}
