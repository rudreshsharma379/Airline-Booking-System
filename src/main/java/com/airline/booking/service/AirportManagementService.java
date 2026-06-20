package com.airline.booking.service;

import com.airline.booking.model.Airport;
import com.airline.booking.repository.AirportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AirportManagementService {

    private final AirportRepository airportRepository;

    public AirportManagementService(AirportRepository airportRepository) {
        this.airportRepository = airportRepository;
    }

    public List<Airport> getAllAirports() {
        return airportRepository.findAll();
    }

    public Airport getAirportByCode(String code) {
        return airportRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Airport not found with code: " + code));
    }

    public List<Airport> getAirportsByCity(String city) {
        return airportRepository.findByCityIgnoreCase(city);
    }

    public List<Airport> getAirportsByName(String name) {
        return airportRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Airport> getAirportsByCountry(String country) {
        return airportRepository.findByCountryIgnoreCase(country);
    }

    public List<Airport> autoSuggestAirports(String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        return airportRepository.searchByKeyword(query.trim());
    }

    @Transactional
    public Airport addAirport(Airport airport) {
        return airportRepository.save(airport);
    }

    @Transactional
    public Airport updateAirport(Long id, Airport updatedDetails) {
        Airport existing = airportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Airport not found"));

        existing.setCode(updatedDetails.getCode());
        existing.setName(updatedDetails.getName());
        existing.setCity(updatedDetails.getCity());
        existing.setCountry(updatedDetails.getCountry());
        existing.setTimezoneId(updatedDetails.getTimezoneId());
        existing.setTerminals(updatedDetails.getTerminals());
        existing.setFacilities(updatedDetails.getFacilities());
        existing.setContactEmail(updatedDetails.getContactEmail());
        existing.setContactPhone(updatedDetails.getContactPhone());

        return airportRepository.save(existing);
    }

    @Transactional
    public Airport setAirportStatus(Long id, boolean isActive) {
        Airport existing = airportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Airport not found"));
        existing.setActive(isActive);
        return airportRepository.save(existing);
    }
}
