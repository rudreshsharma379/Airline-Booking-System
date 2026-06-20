package com.airline.booking.singleton;

import com.airline.booking.model.Booking;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.service.BookingStateService;
import com.airline.booking.queue.BookingQueueManager;
import com.airline.booking.dto.InitiateBookingRequestDto;
import com.airline.booking.dto.PriorityBookingRequestDto;
import com.airline.booking.dto.PassengerSubmissionRequestDto;
import com.airline.booking.dto.PaymentRequestDto;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;

public class BookingManager {

    private static volatile BookingManager instance;

    // In-memory cache for bookings
    private final ConcurrentHashMap<Long, Booking> bookingCache;

    // Dependencies to be injected by Spring
    private BookingStateService bookingStateService;
    private BookingRepository bookingRepository;
    private BookingQueueManager bookingQueueManager;
    private boolean initialized = false;

    private BookingManager() {
        this.bookingCache = new ConcurrentHashMap<>();
    }

    public static BookingManager getInstance() {
        if (instance == null) {
            synchronized (BookingManager.class) {
                if (instance == null) {
                    instance = new BookingManager();
                }
            }
        }
        return instance;
    }

    public void initialize(BookingStateService bookingStateService, 
                           BookingRepository bookingRepository,
                           BookingQueueManager bookingQueueManager) {
        this.bookingStateService = bookingStateService;
        this.bookingRepository = bookingRepository;
        this.bookingQueueManager = bookingQueueManager;
        this.initialized = true;
    }

    private void checkInitialization() {
        if (!initialized) {
            throw new IllegalStateException("BookingManager is not initialized with Spring dependencies.");
        }
    }

    // --- Core Operations ---

    public Booking getBooking(Long id) {
        checkInitialization();
        // Check cache first
        if (bookingCache.containsKey(id)) {
            return bookingCache.get(id);
        }

        // Fetch from DB and cache it
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        bookingCache.put(id, booking);
        return booking;
    }

    public Booking initiateBooking(InitiateBookingRequestDto request) {
        checkInitialization();
        Booking booking = bookingStateService.initiateBooking(request);
        bookingCache.put(booking.getId(), booking);
        return booking;
    }

    public Booking priorityInitiateBooking(PriorityBookingRequestDto request) throws Exception {
        checkInitialization();
        Booking booking = bookingQueueManager.enqueueRequest(request).get();
        bookingCache.put(booking.getId(), booking);
        return booking;
    }

    public void submitPassengers(Long bookingId, PassengerSubmissionRequestDto request) {
        checkInitialization();
        bookingStateService.submitPassengers(bookingId, request);
        // Evict from cache so the next get retrieves updated state
        bookingCache.remove(bookingId);
    }

    public void confirmPayment(Long bookingId, PaymentRequestDto request) {
        checkInitialization();
        bookingStateService.confirmPayment(bookingId, request);
        bookingCache.remove(bookingId);
    }

    public void cancelBooking(Long bookingId) {
        checkInitialization();
        bookingStateService.cancelBooking(bookingId);
        bookingCache.remove(bookingId);
    }

    public void updateCache(Booking booking) {
        if (booking != null && booking.getId() != null) {
            bookingCache.put(booking.getId(), booking);
        }
    }
    
    public void clearCache() {
        bookingCache.clear();
    }
}
