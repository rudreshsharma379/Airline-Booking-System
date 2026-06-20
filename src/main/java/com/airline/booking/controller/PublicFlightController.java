package com.airline.booking.controller;

import com.airline.booking.model.Flight;
import com.airline.booking.repository.FlightRepository;
import com.airline.booking.dto.FlightSearchResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class PublicFlightController {

    private final FlightRepository flightRepository;
    private final com.airline.booking.service.FlightSearchService flightSearchService;
    private final com.airline.booking.service.SeatMapService seatMapService;

    public PublicFlightController(FlightRepository flightRepository, com.airline.booking.service.FlightSearchService flightSearchService, com.airline.booking.service.SeatMapService seatMapService) {
        this.flightRepository = flightRepository;
        this.flightSearchService = flightSearchService;
        this.seatMapService = seatMapService;
    }

    @GetMapping("/{id}/seats")
    public ResponseEntity<com.airline.booking.dto.SeatMapDto> getSeatMap(@PathVariable Long id) {
        return ResponseEntity.ok(seatMapService.getSeatMap(id));
    }

    @GetMapping("/search")
    public ResponseEntity<java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>>> searchFlights(
            @ModelAttribute com.airline.booking.dto.FlightSearchCriteriaDto criteria,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate returnDate) {
        
        List<com.airline.booking.dto.ItineraryDto> outboundItineraries = flightSearchService.searchItineraries(criteria);
                
        List<com.airline.booking.dto.ItineraryDto> returnItineraries = null;
        if (returnDate != null) {
            com.airline.booking.dto.FlightSearchCriteriaDto returnCriteria = createReturnCriteria(criteria, returnDate);
            returnItineraries = flightSearchService.searchItineraries(returnCriteria);
        }
        
        java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>> response = new java.util.HashMap<>();
        response.put("outbound", outboundItineraries);
        if (returnItineraries != null) {
            response.put("return", returnItineraries);
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search/grouped-by-airline")
    public ResponseEntity<java.util.Map<String, java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>>>> searchFlightsGroupedByAirline(
            @ModelAttribute com.airline.booking.dto.FlightSearchCriteriaDto criteria,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate returnDate) {
        
        List<com.airline.booking.dto.ItineraryDto> outboundItineraries = flightSearchService.searchItineraries(criteria);
        
        java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>> groupedOutbound = outboundItineraries.stream()
                .collect(java.util.stream.Collectors.groupingBy(it -> it.getLegs().get(0).getAirlineName() != null ? it.getLegs().get(0).getAirlineName() : it.getLegs().get(0).getAirlineCode()));
                
        List<com.airline.booking.dto.ItineraryDto> returnItineraries = null;
        java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>> groupedReturn = null;
        if (returnDate != null) {
            com.airline.booking.dto.FlightSearchCriteriaDto returnCriteria = createReturnCriteria(criteria, returnDate);
            returnItineraries = flightSearchService.searchItineraries(returnCriteria);
            groupedReturn = returnItineraries.stream()
                    .collect(java.util.stream.Collectors.groupingBy(it -> it.getLegs().get(0).getAirlineName() != null ? it.getLegs().get(0).getAirlineName() : it.getLegs().get(0).getAirlineCode()));
        }
        
        java.util.Map<String, java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>>> response = new java.util.HashMap<>();
        response.put("outbound", groupedOutbound);
        if (groupedReturn != null) {
            response.put("return", groupedReturn);
        }
        return ResponseEntity.ok(response);
    }

    private String getPriceCategory(java.math.BigDecimal price) {
        if (price.compareTo(new java.math.BigDecimal("500")) < 0) return "Under $500";
        if (price.compareTo(new java.math.BigDecimal("1000")) < 0) return "$500 - $1000";
        return "Over $1000";
    }

    @GetMapping("/search/grouped-by-price")
    public ResponseEntity<java.util.Map<String, java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>>>> searchFlightsGroupedByPrice(
            @ModelAttribute com.airline.booking.dto.FlightSearchCriteriaDto criteria,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate returnDate) {
        
        List<com.airline.booking.dto.ItineraryDto> outboundItineraries = flightSearchService.searchItineraries(criteria);
        java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>> groupedOutbound = outboundItineraries.stream()
                .collect(java.util.stream.Collectors.groupingBy(it -> getPriceCategory(it.getTotalPrice())));
                
        java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>> groupedReturn = null;
        if (returnDate != null) {
            com.airline.booking.dto.FlightSearchCriteriaDto returnCriteria = createReturnCriteria(criteria, returnDate);
            List<com.airline.booking.dto.ItineraryDto> returnItineraries = flightSearchService.searchItineraries(returnCriteria);
            groupedReturn = returnItineraries.stream()
                    .collect(java.util.stream.Collectors.groupingBy(it -> getPriceCategory(it.getTotalPrice())));
        }
        
        java.util.Map<String, java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>>> response = new java.util.HashMap<>();
        response.put("outbound", groupedOutbound);
        if (groupedReturn != null) {
            response.put("return", groupedReturn);
        }
        return ResponseEntity.ok(response);
    }

    private String getTimeSlot(java.time.LocalDateTime time) {
        int hour = time.getHour();
        if (hour >= 6 && hour < 12) return "Morning";
        if (hour >= 12 && hour < 18) return "Afternoon";
        if (hour >= 18 && hour < 24) return "Evening";
        return "Night";
    }

    @GetMapping("/search/grouped-by-time")
    public ResponseEntity<java.util.Map<String, java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>>>> searchFlightsGroupedByTime(
            @ModelAttribute com.airline.booking.dto.FlightSearchCriteriaDto criteria,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate returnDate) {
        
        List<com.airline.booking.dto.ItineraryDto> outboundItineraries = flightSearchService.searchItineraries(criteria);
        java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>> groupedOutbound = outboundItineraries.stream()
                .collect(java.util.stream.Collectors.groupingBy(it -> getTimeSlot(it.getDepartureTime())));
                
        java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>> groupedReturn = null;
        if (returnDate != null) {
            com.airline.booking.dto.FlightSearchCriteriaDto returnCriteria = createReturnCriteria(criteria, returnDate);
            List<com.airline.booking.dto.ItineraryDto> returnItineraries = flightSearchService.searchItineraries(returnCriteria);
            groupedReturn = returnItineraries.stream()
                    .collect(java.util.stream.Collectors.groupingBy(it -> getTimeSlot(it.getDepartureTime())));
        }
        
        java.util.Map<String, java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>>> response = new java.util.HashMap<>();
        response.put("outbound", groupedOutbound);
        if (groupedReturn != null) {
            response.put("return", groupedReturn);
        }
        return ResponseEntity.ok(response);
    }

    private com.airline.booking.dto.FlightSearchCriteriaDto createReturnCriteria(com.airline.booking.dto.FlightSearchCriteriaDto criteria, java.time.LocalDate returnDate) {
        com.airline.booking.dto.FlightSearchCriteriaDto returnCriteria = new com.airline.booking.dto.FlightSearchCriteriaDto();
        returnCriteria.setSource(criteria.getDestination());
        returnCriteria.setDestination(criteria.getSource());
        returnCriteria.setDepartureDate(returnDate);
        returnCriteria.setAdults(criteria.getAdults());
        returnCriteria.setChildren(criteria.getChildren());
        returnCriteria.setInfants(criteria.getInfants());
        returnCriteria.setTravelClass(criteria.getTravelClass());
        returnCriteria.setMinPrice(criteria.getMinPrice());
        returnCriteria.setMaxPrice(criteria.getMaxPrice());
        returnCriteria.setMinDepartureTime(criteria.getMinDepartureTime());
        returnCriteria.setMaxDepartureTime(criteria.getMaxDepartureTime());
        returnCriteria.setMinArrivalTime(criteria.getMinArrivalTime());
        returnCriteria.setMaxArrivalTime(criteria.getMaxArrivalTime());
        returnCriteria.setMaxDurationMinutes(criteria.getMaxDurationMinutes());
        returnCriteria.setPreferredAirline(criteria.getPreferredAirline());
        returnCriteria.setMaxStops(criteria.getMaxStops());
        return returnCriteria;
    }

    @PostMapping("/search/multi-city")
    public ResponseEntity<List<List<com.airline.booking.dto.ItineraryDto>>> searchMultiCityFlights(@RequestBody com.airline.booking.dto.MultiCitySearchRequestDto request) {
        List<List<com.airline.booking.dto.ItineraryDto>> multiCityResults = new java.util.ArrayList<>();
        
        for (com.airline.booking.dto.FlightLegRequestDto leg : request.getLegs()) {
            com.airline.booking.dto.FlightSearchCriteriaDto criteria = new com.airline.booking.dto.FlightSearchCriteriaDto();
            criteria.setSource(leg.getSource());
            criteria.setDestination(leg.getDestination());
            criteria.setDepartureDate(leg.getDepartureDate());
            criteria.setAdults(request.getAdults());
            criteria.setChildren(request.getChildren());
            criteria.setInfants(request.getInfants());
            criteria.setTravelClass(request.getTravelClass());
            
            // For multi-city, we'll assume maxStops is 0 unless we add it to the DTO. 
            // We'll leave it as default (0 stops) for now.
            List<com.airline.booking.dto.ItineraryDto> legResults = flightSearchService.searchItineraries(criteria);
            multiCityResults.add(legResults);
        }
        
        return ResponseEntity.ok(multiCityResults);
    }

    // --- Stream Analytics Endpoints ---

    @GetMapping("/analytics/average-fare-by-airline")
    public ResponseEntity<java.util.Map<String, Double>> getAverageFareByAirline(
            @ModelAttribute com.airline.booking.dto.FlightSearchCriteriaDto criteria) {
        List<com.airline.booking.dto.ItineraryDto> itineraries = flightSearchService.searchItineraries(criteria);
        java.util.Map<String, Double> avgFare = itineraries.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        it -> it.getLegs().get(0).getAirlineName() != null ? it.getLegs().get(0).getAirlineName() : it.getLegs().get(0).getAirlineCode(),
                        java.util.stream.Collectors.averagingDouble(it -> it.getTotalPrice().doubleValue())
                ));
        return ResponseEntity.ok(avgFare);
    }

    @GetMapping("/analytics/cheapest-by-route")
    public ResponseEntity<java.util.Map<String, com.airline.booking.dto.ItineraryDto>> getCheapestByRoute(
            @ModelAttribute com.airline.booking.dto.FlightSearchCriteriaDto criteria) {
        List<com.airline.booking.dto.ItineraryDto> itineraries = flightSearchService.searchItineraries(criteria);
        java.util.Map<String, java.util.Optional<com.airline.booking.dto.ItineraryDto>> cheapest = itineraries.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        it -> it.getLegs().get(0).getDepartureAirportCode() + "-" + it.getLegs().get(it.getLegs().size() - 1).getArrivalAirportCode(),
                        java.util.stream.Collectors.minBy(java.util.Comparator.comparing(com.airline.booking.dto.ItineraryDto::getTotalPrice))
                ));
                
        java.util.Map<String, com.airline.booking.dto.ItineraryDto> result = new java.util.HashMap<>();
        cheapest.forEach((k, v) -> v.ifPresent(val -> result.put(k, val)));
        return ResponseEntity.ok(result);
    }

    private String getLayoverCategory(com.airline.booking.dto.ItineraryDto it) {
        long maxLayover = it.getLayovers().stream()
                .mapToLong(com.airline.booking.dto.LayoverDto::getDurationMinutes)
                .max().orElse(0);
        if (maxLayover < 180) return "Short Layover (< 3h)";
        if (maxLayover < 360) return "Medium Layover (3-6h)";
        return "Long Layover (> 6h)";
    }

    @GetMapping("/search/grouped-by-layover")
    public ResponseEntity<java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>>> searchGroupedByLayover(
            @ModelAttribute com.airline.booking.dto.FlightSearchCriteriaDto criteria) {
        List<com.airline.booking.dto.ItineraryDto> itineraries = flightSearchService.searchItineraries(criteria);
        java.util.Map<String, List<com.airline.booking.dto.ItineraryDto>> grouped = itineraries.stream()
                .filter(it -> it.getStops() > 0)
                .collect(java.util.stream.Collectors.groupingBy(this::getLayoverCategory));
        return ResponseEntity.ok(grouped);
    }

    @GetMapping("/analytics/total-available-seats")
    public ResponseEntity<java.util.Map<String, Integer>> getTotalAvailableSeats(
            @ModelAttribute com.airline.booking.dto.FlightSearchCriteriaDto criteria) {
        List<com.airline.booking.dto.ItineraryDto> itineraries = flightSearchService.searchItineraries(criteria);
        
        int totalSeats = itineraries.stream()
                .flatMap(it -> it.getLegs().stream())
                // Distinct by Flight ID to avoid counting the same flight multiple times across different itineraries
                .filter(distinctByKey(com.airline.booking.dto.FlightDto::getId))
                .mapToInt(leg -> leg.getAvailableEconomySeats() + leg.getAvailablePremiumEconomySeats() + 
                                 leg.getAvailableBusinessSeats() + leg.getAvailableFirstClassSeats())
                .sum();
                
        return ResponseEntity.ok(java.util.Collections.singletonMap("totalAvailableSeatsAcrossAllMatchedFlights", totalSeats));
    }
    
    private static <T> java.util.function.Predicate<T> distinctByKey(java.util.function.Function<? super T, ?> keyExtractor) {
        java.util.Set<Object> seen = java.util.concurrent.ConcurrentHashMap.newKeySet();
        return t -> seen.add(keyExtractor.apply(t));
    }

    @GetMapping("/search/round-trip/grouped-by-journey-time")
    public ResponseEntity<java.util.Map<String, List<java.util.Map<String, com.airline.booking.dto.ItineraryDto>>>> groupRoundTripsByJourneyTime(
            @ModelAttribute com.airline.booking.dto.FlightSearchCriteriaDto criteria,
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate returnDate) {
        
        List<com.airline.booking.dto.ItineraryDto> outbound = flightSearchService.searchItineraries(criteria);
        com.airline.booking.dto.FlightSearchCriteriaDto returnCriteria = createReturnCriteria(criteria, returnDate);
        List<com.airline.booking.dto.ItineraryDto> inbound = flightSearchService.searchItineraries(returnCriteria);
        
        List<java.util.Map<String, com.airline.booking.dto.ItineraryDto>> roundTrips = new java.util.ArrayList<>();
        for (com.airline.booking.dto.ItineraryDto out : outbound) {
            for (com.airline.booking.dto.ItineraryDto in : inbound) {
                // Ensure inbound departs after outbound arrives (basic sanity check)
                if (in.getDepartureTime().isAfter(out.getArrivalTime())) {
                    java.util.Map<String, com.airline.booking.dto.ItineraryDto> trip = new java.util.HashMap<>();
                    trip.put("outbound", out);
                    trip.put("return", in);
                    roundTrips.add(trip);
                }
            }
        }
        
        java.util.Map<String, List<java.util.Map<String, com.airline.booking.dto.ItineraryDto>>> grouped = roundTrips.stream()
                .collect(java.util.stream.Collectors.groupingBy(trip -> {
                    long totalDuration = trip.get("outbound").getTotalDurationMinutes() + trip.get("return").getTotalDurationMinutes();
                    if (totalDuration < 600) return "Short Journey (< 10h)";
                    if (totalDuration < 1200) return "Medium Journey (10-20h)";
                    return "Long Journey (> 20h)";
                }));
                
        return ResponseEntity.ok(grouped);
    }
}
