package com.airline.booking.controller;

import com.airline.booking.dto.QueueMetricsDto;
import com.airline.booking.queue.BookingQueueManager;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/queues")
@PreAuthorize("hasRole('ROLE_AIRLINE_STAFF')")
public class AdminQueueController {

    private final BookingQueueManager bookingQueueManager;

    public AdminQueueController(BookingQueueManager bookingQueueManager) {
        this.bookingQueueManager = bookingQueueManager;
    }

    @GetMapping("/report")
    public ResponseEntity<QueueMetricsDto> getQueueReport() {
        return ResponseEntity.ok(bookingQueueManager.getQueueMetrics());
    }
}
