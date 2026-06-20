package com.airline.booking.controller;

import com.airline.booking.dto.SeatSelectionRequestDto;
import com.airline.booking.dto.TicketDto;
import com.airline.booking.service.SeatSelectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings/{bookingId}/seats")
public class SeatSelectionController {

    private final SeatSelectionService seatSelectionService;

    public SeatSelectionController(SeatSelectionService seatSelectionService) {
        this.seatSelectionService = seatSelectionService;
    }

    @PostMapping("/select")
    public ResponseEntity<TicketDto> selectSeat(
            @PathVariable Long bookingId,
            @RequestBody SeatSelectionRequestDto request) {
        return ResponseEntity.ok(seatSelectionService.selectSeat(bookingId, request));
    }

    @DeleteMapping("/tickets/{ticketId}")
    public ResponseEntity<Void> unselectSeat(
            @PathVariable Long bookingId,
            @PathVariable Long ticketId) {
        seatSelectionService.unselectSeat(bookingId, ticketId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/flights/{flightId}/auto-assign")
    public ResponseEntity<List<TicketDto>> autoAssignSeats(
            @PathVariable Long bookingId,
            @PathVariable Long flightId) {
        return ResponseEntity.ok(seatSelectionService.autoAssignSeats(bookingId, flightId));
    }
}
