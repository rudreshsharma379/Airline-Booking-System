package com.airline.booking.controller;

import com.airline.booking.model.Airport;
import com.airline.booking.service.AirportManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/airports")
public class AirportController {

    private final AirportManagementService airportManagementService;

    public AirportController(AirportManagementService airportManagementService) {
        this.airportManagementService = airportManagementService;
    }

    @GetMapping
    public ResponseEntity<List<Airport>> getAllAirports() {
        return ResponseEntity.ok(airportManagementService.getAllAirports());
    }

    @GetMapping("/{code}")
    public ResponseEntity<Airport> getAirportByCode(@PathVariable String code) {
        return ResponseEntity.ok(airportManagementService.getAirportByCode(code));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Airport>> searchAirports(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String country) {
        
        if (city != null) {
            return ResponseEntity.ok(airportManagementService.getAirportsByCity(city));
        } else if (name != null) {
            return ResponseEntity.ok(airportManagementService.getAirportsByName(name));
        } else if (country != null) {
            return ResponseEntity.ok(airportManagementService.getAirportsByCountry(country));
        }
        
        return ResponseEntity.ok(airportManagementService.getAllAirports());
    }

    @GetMapping("/suggest")
    public ResponseEntity<List<Airport>> autoSuggestAirports(@RequestParam String query) {
        return ResponseEntity.ok(airportManagementService.autoSuggestAirports(query));
    }
}
