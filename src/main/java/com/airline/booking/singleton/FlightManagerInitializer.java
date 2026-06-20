package com.airline.booking.singleton;

import com.airline.booking.repository.FlightRepository;
import com.airline.booking.service.FlightManagementService;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class FlightManagerInitializer {

    private final FlightManagementService flightManagementService;
    private final FlightRepository flightRepository;
    private final com.airline.booking.repository.BookingRepository bookingRepository;
    private final com.airline.booking.service.NotificationService notificationService;

    public FlightManagerInitializer(FlightManagementService flightManagementService, 
                                    FlightRepository flightRepository,
                                    com.airline.booking.repository.BookingRepository bookingRepository,
                                    com.airline.booking.service.NotificationService notificationService) {
        this.flightManagementService = flightManagementService;
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
        this.notificationService = notificationService;
    }

    @PostConstruct
    public void init() {
        FlightManager.getInstance().initialize(flightManagementService, flightRepository, bookingRepository, notificationService);
    }
}
