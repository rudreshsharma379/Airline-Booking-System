package com.airline.booking.queue;

import com.airline.booking.dto.PriorityBookingRequestDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.PriorityLevel;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

public class BookingRequestPayload implements Comparable<BookingRequestPayload> {

    private final PriorityBookingRequestDto request;
    private final LocalDateTime timestamp;
    private final CompletableFuture<Booking> responseFuture;

    public BookingRequestPayload(PriorityBookingRequestDto request, CompletableFuture<Booking> responseFuture) {
        this.request = request;
        this.timestamp = LocalDateTime.now();
        this.responseFuture = responseFuture;
    }

    public PriorityBookingRequestDto getRequest() {
        return request;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public CompletableFuture<Booking> getResponseFuture() {
        return responseFuture;
    }

    @Override
    public int compareTo(BookingRequestPayload other) {
        PriorityLevel thisPriority = this.request.getPriority() != null ? this.request.getPriority() : PriorityLevel.REGULAR;
        PriorityLevel otherPriority = other.getRequest().getPriority() != null ? other.getRequest().getPriority() : PriorityLevel.REGULAR;

        if (thisPriority != otherPriority) {
            // EXPRESS (ordinal 0) comes before REGULAR (ordinal 1)
            return thisPriority.compareTo(otherPriority);
        }
        
        // If priority is the same, use FIFO based on timestamp
        return this.timestamp.compareTo(other.getTimestamp());
    }
}
