package com.airline.booking.singleton;

import com.airline.booking.model.Flight;
import com.airline.booking.model.TravelClass;
import com.airline.booking.model.FlightStatus;
import com.airline.booking.repository.FlightRepository;
import com.airline.booking.service.FlightManagementService;
import com.airline.booking.dto.FlightCreateRequestDto;

import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class FlightManager {

    private static volatile FlightManager instance;

    // In-memory cache for flights
    private final ConcurrentHashMap<Long, Flight> flightCache;

    // Dependencies to be injected by Spring
    private FlightManagementService flightManagementService;
    private FlightRepository flightRepository;
    private com.airline.booking.repository.BookingRepository bookingRepository;
    private com.airline.booking.service.NotificationService notificationService;
    private boolean initialized = false;

    private FlightManager() {
        this.flightCache = new ConcurrentHashMap<>();
    }

    public static FlightManager getInstance() {
        if (instance == null) {
            synchronized (FlightManager.class) {
                if (instance == null) {
                    instance = new FlightManager();
                }
            }
        }
        return instance;
    }

    public void initialize(FlightManagementService flightManagementService, 
                           FlightRepository flightRepository,
                           com.airline.booking.repository.BookingRepository bookingRepository,
                           com.airline.booking.service.NotificationService notificationService) {
        this.flightManagementService = flightManagementService;
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
        this.notificationService = notificationService;
        this.initialized = true;
    }

    private void checkInitialization() {
        if (!initialized) {
            throw new IllegalStateException("FlightManager is not initialized with Spring dependencies.");
        }
    }

    // --- Cache Operations ---

    public Flight getFlight(Long id) {
        checkInitialization();
        if (flightCache.containsKey(id)) {
            return flightCache.get(id);
        }

        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Flight not found"));
        flightCache.put(id, flight);
        return flight;
    }

    // --- Thread-Safe Seat Allocation ---

    public synchronized void allocateSeat(Long flightId, TravelClass seatClass) {
        Flight flight = getFlight(flightId);
        
        switch (seatClass) {
            case ECONOMY:
                if (flight.getAvailableEconomySeats() <= 0) throw new RuntimeException("No economy seats available");
                flight.setAvailableEconomySeats(flight.getAvailableEconomySeats() - 1);
                break;
            case PREMIUM_ECONOMY:
                if (flight.getAvailablePremiumEconomySeats() <= 0) throw new RuntimeException("No premium economy seats available");
                flight.setAvailablePremiumEconomySeats(flight.getAvailablePremiumEconomySeats() - 1);
                break;
            case BUSINESS:
                if (flight.getAvailableBusinessSeats() <= 0) throw new RuntimeException("No business seats available");
                flight.setAvailableBusinessSeats(flight.getAvailableBusinessSeats() - 1);
                break;
            case FIRST_CLASS:
                if (flight.getAvailableFirstClassSeats() <= 0) throw new RuntimeException("No first class seats available");
                flight.setAvailableFirstClassSeats(flight.getAvailableFirstClassSeats() - 1);
                break;
        }
        
        flightRepository.save(flight);
        flightCache.put(flightId, flight);
    }

    public synchronized void releaseSeat(Long flightId, TravelClass seatClass) {
        Flight flight = getFlight(flightId);
        
        switch (seatClass) {
            case ECONOMY:
                flight.setAvailableEconomySeats(flight.getAvailableEconomySeats() + 1);
                break;
            case PREMIUM_ECONOMY:
                flight.setAvailablePremiumEconomySeats(flight.getAvailablePremiumEconomySeats() + 1);
                break;
            case BUSINESS:
                flight.setAvailableBusinessSeats(flight.getAvailableBusinessSeats() + 1);
                break;
            case FIRST_CLASS:
                flight.setAvailableFirstClassSeats(flight.getAvailableFirstClassSeats() + 1);
                break;
        }
        
        flightRepository.save(flight);
        flightCache.put(flightId, flight);
    }

    // --- CRUD Coordination ---

    public List<Flight> createFlights(FlightCreateRequestDto request) {
        checkInitialization();
        List<Flight> flights = flightManagementService.createFlights(request);
        for (Flight f : flights) {
            flightCache.put(f.getId(), f);
        }
        return flights;
    }

    public Flight updateFlightSchedule(Long flightId, LocalDateTime newDeparture, LocalDateTime newArrival) {
        checkInitialization();
        Flight updated = flightManagementService.updateFlightSchedule(flightId, newDeparture, newArrival);
        flightCache.put(flightId, updated);
        return updated;
    }

    public Flight updateFareStructure(Long flightId, BigDecimal newBasePrice) {
        checkInitialization();
        Flight updated = flightManagementService.updateFareStructure(flightId, newBasePrice);
        flightCache.put(flightId, updated);
        return updated;
    }

    public Flight changeAircraft(Long flightId, Long newAircraftId) {
        checkInitialization();
        Flight updated = flightManagementService.changeAircraft(flightId, newAircraftId);
        flightCache.put(flightId, updated);
        return updated;
    }

    public Flight updateFlightStatus(Long flightId, FlightStatus status, Integer delayMinutes) {
        checkInitialization();
        Flight updated = flightManagementService.updateFlightStatus(flightId, status, delayMinutes);
        flightCache.put(flightId, updated);
        
        List<com.airline.booking.model.Booking> affectedBookings = bookingRepository.findByFlightId(flightId);
        if (status == FlightStatus.DELAYED) {
            notificationService.sendFlightDelayNotification(updated, affectedBookings);
        } else if (status == FlightStatus.CANCELLED) {
            notificationService.sendFlightCancellationNotification(updated, affectedBookings);
        }
        
        return updated;
    }
    
    public Flight updateFlightGate(Long flightId, String newGate) {
        checkInitialization();
        Flight flight = getFlight(flightId);
        String oldGate = flight.getGate();
        flight.setGate(newGate);
        Flight updated = flightRepository.save(flight);
        flightCache.put(flightId, updated);
        
        List<com.airline.booking.model.Booking> affectedBookings = bookingRepository.findByFlightId(flightId);
        notificationService.sendGateChangeNotification(updated, oldGate, newGate, affectedBookings);
        
        return updated;
    }

    public Flight applyDynamicPricing(Long flightId) {
        checkInitialization();
        Flight updated = flightManagementService.applyDynamicPricing(flightId);
        flightCache.put(flightId, updated);
        return updated;
    }
}
