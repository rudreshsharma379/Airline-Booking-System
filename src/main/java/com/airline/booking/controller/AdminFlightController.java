package com.airline.booking.controller;

import com.airline.booking.model.Aircraft;
import com.airline.booking.model.Airport;
import com.airline.booking.model.Flight;
import com.airline.booking.model.FlightStatus;
import com.airline.booking.repository.AircraftRepository;
import com.airline.booking.repository.AirportRepository;
import com.airline.booking.repository.FlightRepository;
import com.airline.booking.model.FlightStatus;
import com.airline.booking.dto.FlightCreateRequestDto;
import com.airline.booking.dto.FlightOccupancyDto;
import com.airline.booking.dto.FlightReportDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.airline.booking.service.FlightManagementService;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/flights")
@PreAuthorize("hasRole('ROLE_AIRLINE_STAFF')")
public class AdminFlightController {

    private final FlightRepository flightRepository;
    private final AirportRepository airportRepository;
    private final AircraftRepository aircraftRepository;
    private final FlightManagementService flightManagementService;

    public AdminFlightController(FlightRepository flightRepository, AirportRepository airportRepository, AircraftRepository aircraftRepository, FlightManagementService flightManagementService) {
        this.flightRepository = flightRepository;
        this.airportRepository = airportRepository;
        this.aircraftRepository = aircraftRepository;
        this.flightManagementService = flightManagementService;
    }

    // Aircraft Management
    @PostMapping("/aircrafts")
    public ResponseEntity<Aircraft> addAircraft(@RequestBody Aircraft aircraft) {
        return ResponseEntity.ok(aircraftRepository.save(aircraft));
    }

    @GetMapping("/aircrafts")
    public ResponseEntity<List<Aircraft>> getAllAircrafts() {
        return ResponseEntity.ok(aircraftRepository.findAll());
    }

    // Flight Management
    @PostMapping
    public ResponseEntity<List<Flight>> scheduleFlight(@RequestBody FlightCreateRequestDto request) {
        List<Flight> createdFlights = com.airline.booking.singleton.FlightManager.getInstance().createFlights(request);
        return ResponseEntity.ok(createdFlights);
    }

    @GetMapping
    public ResponseEntity<List<Flight>> getAllFlights() {
        return ResponseEntity.ok(flightRepository.findAll());
    }

    @PutMapping("/{id}/schedule")
    public ResponseEntity<Flight> updateFlightSchedule(@PathVariable Long id, @RequestParam LocalDateTime newDeparture, @RequestParam LocalDateTime newArrival) {
        return ResponseEntity.ok(com.airline.booking.singleton.FlightManager.getInstance().updateFlightSchedule(id, newDeparture, newArrival));
    }

    @PutMapping("/{id}/fare")
    public ResponseEntity<Flight> updateFareStructure(@PathVariable Long id, @RequestParam BigDecimal newBasePrice) {
        return ResponseEntity.ok(com.airline.booking.singleton.FlightManager.getInstance().updateFareStructure(id, newBasePrice));
    }

    @PutMapping("/{id}/aircraft")
    public ResponseEntity<Flight> changeAircraft(@PathVariable Long id, @RequestParam Long newAircraftId) {
        return ResponseEntity.ok(com.airline.booking.singleton.FlightManager.getInstance().changeAircraft(id, newAircraftId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Flight> updateFlightStatus(@PathVariable Long id, @RequestParam FlightStatus status, @RequestParam(required = false) Integer delayMinutes) {
        return ResponseEntity.ok(com.airline.booking.singleton.FlightManager.getInstance().updateFlightStatus(id, status, delayMinutes));
    }

    @PostMapping("/{id}/apply-dynamic-pricing")
    public ResponseEntity<Flight> applyDynamicPricing(@PathVariable Long id) {
        return ResponseEntity.ok(com.airline.booking.singleton.FlightManager.getInstance().applyDynamicPricing(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Flight>> searchFlights(
            @RequestParam(required = false) String airlineCode,
            @RequestParam(required = false) Long departureAirportId,
            @RequestParam(required = false) Long arrivalAirportId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) FlightStatus status) {
        
        List<Flight> flights = flightManagementService.searchFlights(airlineCode, departureAirportId, arrivalAirportId, startDate, endDate, status);
        return ResponseEntity.ok(flights);
    }

    @GetMapping("/report")
    public ResponseEntity<FlightReportDto> generateFlightReport(
            @RequestParam(required = false) String airlineCode,
            @RequestParam(required = false) Long departureAirportId,
            @RequestParam(required = false) Long arrivalAirportId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) FlightStatus status) {
        
        FlightReportDto report = flightManagementService.generateFlightReport(airlineCode, departureAirportId, arrivalAirportId, startDate, endDate, status);
        return ResponseEntity.ok(report);
    }
}
