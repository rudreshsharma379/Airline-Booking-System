package com.airline.booking.singleton;

import com.airline.booking.repository.BookingRepository;
import com.airline.booking.service.BookingStateService;
import com.airline.booking.queue.BookingQueueManager;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class BookingManagerInitializer {

    private final BookingStateService bookingStateService;
    private final BookingRepository bookingRepository;
    private final BookingQueueManager bookingQueueManager;

    public BookingManagerInitializer(BookingStateService bookingStateService, 
                                     BookingRepository bookingRepository,
                                     BookingQueueManager bookingQueueManager) {
        this.bookingStateService = bookingStateService;
        this.bookingRepository = bookingRepository;
        this.bookingQueueManager = bookingQueueManager;
    }

    @PostConstruct
    public void init() {
        BookingManager.getInstance().initialize(bookingStateService, bookingRepository, bookingQueueManager);
    }
}
