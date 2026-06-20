package com.airline.booking.controller;

import com.airline.booking.model.Airport;
import com.airline.booking.service.AirportManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/airports")
@PreAuthorize("hasRole('ROLE_AIRLINE_STAFF')")
public class AdminAirportController {

    private final AirportManagementService airportManagementService;

    public AdminAirportController(AirportManagementService airportManagementService) {
        this.airportManagementService = airportManagementService;
    }

    @GetMapping
    public ResponseEntity<List<Airport>> getAllAirports() {
        return ResponseEntity.ok(airportManagementService.getAllAirports());
    }

    @PostMapping
    public ResponseEntity<Airport> addAirport(@RequestBody Airport airport) {
        return ResponseEntity.ok(airportManagementService.addAirport(airport));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Airport> updateAirport(@PathVariable Long id, @RequestBody Airport airport) {
        return ResponseEntity.ok(airportManagementService.updateAirport(id, airport));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Airport> setAirportStatus(@PathVariable Long id, @RequestParam boolean isActive) {
        return ResponseEntity.ok(airportManagementService.setAirportStatus(id, isActive));
    }
}
