package com.airline.booking.queue;

import com.airline.booking.dto.PriorityBookingRequestDto;
import com.airline.booking.dto.QueueMetricsDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.PriorityLevel;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.service.BookingStateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookingQueueManager {

    private static final Logger logger = LoggerFactory.getLogger(BookingQueueManager.class);
    private static final BigDecimal EXPRESS_FEE = new BigDecimal("50.00");
    private static final int MAX_WAIT_SECONDS_REGULAR = 30;

    private final PriorityBlockingQueue<BookingRequestPayload> queue = new PriorityBlockingQueue<>();
    private final BookingStateService bookingStateService;
    private final BookingRepository bookingRepository;
    
    // Dedicated resources: Thread pool of 4
    private final ExecutorService executorService = Executors.newFixedThreadPool(4);

    // Metrics
    private final AtomicLong totalRequestsProcessed = new AtomicLong(0);
    private final AtomicLong expressProcessed = new AtomicLong(0);
    private final AtomicLong regularProcessed = new AtomicLong(0);
    private final AtomicLong totalProcessingTimeMs = new AtomicLong(0);
    private final AtomicLong itemsUpgradedDueToStarvation = new AtomicLong(0);

    public BookingQueueManager(BookingStateService bookingStateService, BookingRepository bookingRepository) {
        this.bookingStateService = bookingStateService;
        this.bookingRepository = bookingRepository;
    }

    @PostConstruct
    public void init() {
        // Start 4 consumer threads
        for (int i = 0; i < 4; i++) {
            executorService.submit(this::processQueue);
        }
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdownNow();
    }

    public CompletableFuture<Booking> enqueueRequest(PriorityBookingRequestDto request) {
        CompletableFuture<Booking> future = new CompletableFuture<>();
        BookingRequestPayload payload = new BookingRequestPayload(request, future);
        queue.add(payload);
        logger.info("Enqueued booking request. Priority: {}, Queue size: {}", 
                request.getPriority(), queue.size());
        return future;
    }

    private void processQueue() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                BookingRequestPayload payload = queue.take(); // Blocks until an element is available
                long startTime = System.currentTimeMillis();
                PriorityLevel priorityExecutedAs = payload.getRequest().getPriority() != null ? payload.getRequest().getPriority() : PriorityLevel.REGULAR;
                
                logger.info("Dequeued booking request. Priority: {}", priorityExecutedAs);
                
                try {
                    Booking booking = bookingStateService.initiateBooking(payload.getRequest());
                    
                    if (PriorityLevel.EXPRESS == priorityExecutedAs) {
                        booking.setTotalAmount(booking.getTotalAmount().add(EXPRESS_FEE));
                        booking = bookingRepository.save(booking);
                        logger.info("Applied express fee of {} to booking {}", EXPRESS_FEE, booking.getBookingReference());
                    }
                    
                    payload.getResponseFuture().complete(booking);
                } catch (Exception e) {
                    logger.error("Failed to process booking request from queue", e);
                    payload.getResponseFuture().completeExceptionally(e);
                } finally {
                    long duration = System.currentTimeMillis() - startTime;
                    updateMetrics(priorityExecutedAs, duration);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Booking queue processor interrupted");
                break;
            }
        }
    }

    private void updateMetrics(PriorityLevel priority, long durationMs) {
        totalRequestsProcessed.incrementAndGet();
        totalProcessingTimeMs.addAndGet(durationMs);
        if (PriorityLevel.EXPRESS == priority) {
            expressProcessed.incrementAndGet();
        } else {
            regularProcessed.incrementAndGet();
        }
    }

    // Starvation Prevention (Aging Algorithm)
    @Scheduled(fixedRate = 10000) // Runs every 10 seconds
    public void preventStarvation() {
        if (queue.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        List<BookingRequestPayload> upgradedPayloads = new ArrayList<>();

        // Drain to inspect (inefficient for massive queues, but safe for PriorityBlockingQueue)
        List<BookingRequestPayload> currentItems = new ArrayList<>();
        queue.drainTo(currentItems);

        for (BookingRequestPayload payload : currentItems) {
            PriorityLevel currentPriority = payload.getRequest().getPriority() != null ? payload.getRequest().getPriority() : PriorityLevel.REGULAR;
            
            if (currentPriority == PriorityLevel.REGULAR) {
                long waitSeconds = ChronoUnit.SECONDS.between(payload.getTimestamp(), now);
                if (waitSeconds > MAX_WAIT_SECONDS_REGULAR) {
                    // Upgrade priority to prevent starvation
                    payload.getRequest().setPriority(PriorityLevel.EXPRESS);
                    upgradedPayloads.add(payload);
                    itemsUpgradedDueToStarvation.incrementAndGet();
                    logger.info("Starvation prevention: Upgraded REGULAR request to EXPRESS. Waiting for {} seconds.", waitSeconds);
                }
            }
        }

        // Re-insert all items. The PriorityBlockingQueue will re-heapify based on the new priorities.
        queue.addAll(currentItems);
    }

    public QueueMetricsDto getQueueMetrics() {
        long processed = totalRequestsProcessed.get();
        double avgTime = processed == 0 ? 0.0 : (double) totalProcessingTimeMs.get() / processed;

        return new QueueMetricsDto(
                queue.size(),
                processed,
                expressProcessed.get(),
                regularProcessed.get(),
                avgTime,
                itemsUpgradedDueToStarvation.get()
        );
    }
}
