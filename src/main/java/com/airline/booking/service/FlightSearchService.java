package com.airline.booking.service;

import com.airline.booking.dto.FlightSearchCriteriaDto;
import com.airline.booking.dto.ItineraryDto;
import com.airline.booking.dto.FareBreakdownDto;
import com.airline.booking.dto.LayoverDto;
import com.airline.booking.model.Flight;
import com.airline.booking.repository.FlightRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightSearchService {

    private final FlightRepository flightRepository;

    public FlightSearchService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public List<ItineraryDto> searchItineraries(FlightSearchCriteriaDto criteria) {
        int minSeats = criteria.getAdults() + criteria.getChildren();
        String travelClass = criteria.getTravelClass().name();

        LocalDateTime startOfDay = criteria.getDepartureDate().atStartOfDay();
        LocalDateTime endOfDay = criteria.getDepartureDate().plusDays(1).atStartOfDay();

        List<ItineraryDto> itineraries = new ArrayList<>();
        
        // Find all initial flights departing from the source on the requested date
        List<Flight> initialFlights = flightRepository.findOutboundFlights(
                criteria.getSource(), startOfDay, endOfDay, minSeats, travelClass);

        for (Flight initialFlight : initialFlights) {
            List<Flight> currentPath = new ArrayList<>();
            currentPath.add(initialFlight);
            
            dfs(currentPath, criteria.getDestination(), criteria.getMaxStops(), 
                minSeats, travelClass, itineraries);
        }

        // Apply post-search filters and sorting
        java.util.stream.Stream<ItineraryDto> stream = itineraries.stream()
                .filter(it -> applyFilters(it, criteria));
                
        if (criteria.getSortBy() != null) {
            java.util.Comparator<ItineraryDto> comparator = switch (criteria.getSortBy()) {
                case PRICE_LOW_TO_HIGH -> java.util.Comparator.comparing(ItineraryDto::getTotalPrice);
                case PRICE_HIGH_TO_LOW -> java.util.Comparator.comparing(ItineraryDto::getTotalPrice).reversed();
                case DURATION_SHORTEST -> java.util.Comparator.comparing(ItineraryDto::getTotalDurationMinutes);
                case DEPARTURE_TIME_EARLIEST -> java.util.Comparator.comparing(ItineraryDto::getDepartureTime);
                case DEPARTURE_TIME_LATEST -> java.util.Comparator.comparing(ItineraryDto::getDepartureTime).reversed();
                case ARRIVAL_TIME_EARLIEST -> java.util.Comparator.comparing(ItineraryDto::getArrivalTime);
                case ARRIVAL_TIME_LATEST -> java.util.Comparator.comparing(ItineraryDto::getArrivalTime).reversed();
            };
            stream = stream.sorted(comparator);
        }

        return stream.collect(Collectors.toList());
    }

    private void dfs(List<Flight> currentPath, String finalDestination, int maxStops, 
                     int minSeats, String travelClass, List<ItineraryDto> itineraries) {
        
        Flight lastFlight = currentPath.get(currentPath.size() - 1);
        int currentStops = currentPath.size() - 1;

        // Check if we reached the destination
        if (lastFlight.getArrivalAirport().getCode().equalsIgnoreCase(finalDestination) || 
            lastFlight.getArrivalAirport().getCity().equalsIgnoreCase(finalDestination)) {
            itineraries.add(createItinerary(currentPath));
            // We can continue to see if there are other paths (e.g. A->B (dest)->C (dest)) 
            // but generally, if we reached the dest, we stop this branch.
            return;
        }

        // Check if we hit the max stops limit
        if (currentStops >= maxStops) {
            return;
        }

        // Minimum layover is 1 hour, maximum is 12 hours
        LocalDateTime minNextDeparture = lastFlight.getArrivalTime().plusHours(1);
        LocalDateTime maxNextDeparture = lastFlight.getArrivalTime().plusHours(12);

        // Find next flights departing from the current arrival airport within layover window
        List<Flight> nextFlights = flightRepository.findOutboundFlights(
                lastFlight.getArrivalAirport().getCode(), minNextDeparture, maxNextDeparture, 
                minSeats, travelClass);

        for (Flight nextFlight : nextFlights) {
            // Prevent cycles
            boolean hasCycle = currentPath.stream()
                    .anyMatch(f -> f.getDepartureAirport().getCode().equals(nextFlight.getArrivalAirport().getCode()));
            if (!hasCycle) {
                currentPath.add(nextFlight);
                dfs(currentPath, finalDestination, maxStops, minSeats, travelClass, itineraries);
                currentPath.remove(currentPath.size() - 1); // backtrack
            }
        }
    }

    private ItineraryDto createItinerary(List<Flight> path) {
        BigDecimal baseFare = path.stream()
                .map(Flight::getBasePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Dynamic tax calculation: 10% tax, plus $30 fees per leg
        BigDecimal taxes = baseFare.multiply(new BigDecimal("0.10"));
        BigDecimal fees = new BigDecimal(path.size() * 30);
        BigDecimal totalFare = baseFare.add(taxes).add(fees);
        FareBreakdownDto fareBreakdown = new FareBreakdownDto(baseFare, taxes, fees, totalFare);
        
        LocalDateTime departureTime = path.get(0).getDepartureTime();
        LocalDateTime arrivalTime = path.get(path.size() - 1).getArrivalTime();
        long durationMinutes = Duration.between(departureTime, arrivalTime).toMinutes();
        int stops = path.size() - 1;

        List<LayoverDto> layovers = new ArrayList<>();
        for (int i = 0; i < path.size() - 1; i++) {
            Flight current = path.get(i);
            Flight next = path.get(i + 1);
            long layoverMinutes = Duration.between(current.getArrivalTime(), next.getDepartureTime()).toMinutes();
            layovers.add(new LayoverDto(current.getArrivalAirport().getCode(), current.getArrivalAirport().getCity(), layoverMinutes));
        }

        List<com.airline.booking.dto.FlightDto> legDtos = path.stream().map(f -> {
            com.airline.booking.dto.FlightDto dto = new com.airline.booking.dto.FlightDto();
            dto.setId(f.getId());
            dto.setFlightNumber(f.getFlightNumber());
            dto.setAirlineCode(f.getAirlineCode());
            dto.setDepartureAirportCode(f.getDepartureAirport().getCode());
            dto.setDepartureAirportCity(f.getDepartureAirport().getCity());
            dto.setDepartureTimezone(f.getDepartureAirport().getTimezoneId());
            dto.setArrivalAirportCode(f.getArrivalAirport().getCode());
            dto.setArrivalAirportCity(f.getArrivalAirport().getCity());
            dto.setArrivalTimezone(f.getArrivalAirport().getTimezoneId());
            dto.setDepartureTime(f.getDepartureTime());
            dto.setArrivalTime(f.getArrivalTime());
            dto.setBasePrice(f.getBasePrice());
            dto.setStatus(f.getStatus().name());
            dto.setAirlineName(f.getAirlineName());
            dto.setDelayMinutes(f.getDelayMinutes());
            dto.setBaggageCheckInAllowance(f.getBaggageCheckInAllowance());
            dto.setBaggageCabinAllowance(f.getBaggageCabinAllowance());
            dto.setCancellationPolicy(f.getCancellationPolicy());
            dto.setModificationPolicy(f.getModificationPolicy());
            dto.setAmenities(new ArrayList<>(f.getAmenities()));
            if (f.getAircraft() != null) {
                dto.setAircraftModel(f.getAircraft().getModel());
            }
            dto.setAvailableEconomySeats(f.getAvailableEconomySeats());
            dto.setAvailablePremiumEconomySeats(f.getAvailablePremiumEconomySeats());
            dto.setAvailableBusinessSeats(f.getAvailableBusinessSeats());
            dto.setAvailableFirstClassSeats(f.getAvailableFirstClassSeats());
            return dto;
        }).collect(Collectors.toList());

        return new ItineraryDto(legDtos, fareBreakdown, stops, durationMinutes, departureTime, arrivalTime, layovers);
    }

    private boolean applyFilters(ItineraryDto itinerary, FlightSearchCriteriaDto criteria) {
        BigDecimal totalPrice = itinerary.getTotalPrice(); // uses FareBreakdown.totalFare
        if (criteria.getMinPrice() != null && totalPrice.compareTo(criteria.getMinPrice()) < 0) {
            return false;
        }
        if (criteria.getMaxPrice() != null && totalPrice.compareTo(criteria.getMaxPrice()) > 0) {
            return false;
        }
        if (criteria.getMinDepartureTime() != null && itinerary.getDepartureTime().toLocalTime().isBefore(criteria.getMinDepartureTime())) {
            return false;
        }
        if (criteria.getMaxDepartureTime() != null && itinerary.getDepartureTime().toLocalTime().isAfter(criteria.getMaxDepartureTime())) {
            return false;
        }
        if (criteria.getMinArrivalTime() != null && itinerary.getArrivalTime().toLocalTime().isBefore(criteria.getMinArrivalTime())) {
            return false;
        }
        if (criteria.getMaxArrivalTime() != null && itinerary.getArrivalTime().toLocalTime().isAfter(criteria.getMaxArrivalTime())) {
            return false;
        }
        if (criteria.getMaxDurationMinutes() != null && itinerary.getTotalDurationMinutes() > criteria.getMaxDurationMinutes()) {
            return false;
        }
        if (criteria.getPreferredAirline() != null && !criteria.getPreferredAirline().trim().isEmpty()) {
            // Ensure all flights in the itinerary match the preferred airline
            boolean allMatch = itinerary.getLegs().stream()
                    .allMatch(f -> criteria.getPreferredAirline().equalsIgnoreCase(f.getAirlineCode()));
            if (!allMatch) {
                return false;
            }
        }
        return true;
    }
}
