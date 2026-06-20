package com.airline.booking.service;

import com.airline.booking.dto.FlightCreateRequestDto;
import com.airline.booking.model.*;
import com.airline.booking.repository.AircraftRepository;
import com.airline.booking.repository.AirportRepository;
import com.airline.booking.repository.FlightRepository;
import com.airline.booking.repository.FlightSeatRepository;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.FlightSpecification;
import com.airline.booking.dto.FlightOccupancyDto;
import com.airline.booking.dto.FlightReportDto;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightManagementService {

    private final FlightRepository flightRepository;
    private final AircraftRepository aircraftRepository;
    private final AirportRepository airportRepository;
    private final FlightSeatRepository flightSeatRepository;
    private final BookingRepository bookingRepository;
    private final NotificationService notificationService;

    public FlightManagementService(FlightRepository flightRepository,
                                   AircraftRepository aircraftRepository,
                                   AirportRepository airportRepository,
                                   FlightSeatRepository flightSeatRepository,
                                   BookingRepository bookingRepository,
                                   NotificationService notificationService) {
        this.flightRepository = flightRepository;
        this.aircraftRepository = aircraftRepository;
        this.airportRepository = airportRepository;
        this.flightSeatRepository = flightSeatRepository;
        this.bookingRepository = bookingRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public List<Flight> createFlights(FlightCreateRequestDto request) {
        Aircraft aircraft = aircraftRepository.findById(request.getAircraftId())
                .orElseThrow(() -> new RuntimeException("Aircraft not found"));
        Airport departureAirport = airportRepository.findById(request.getDepartureAirportId())
                .orElseThrow(() -> new RuntimeException("Departure Airport not found"));
        Airport arrivalAirport = airportRepository.findById(request.getArrivalAirportId())
                .orElseThrow(() -> new RuntimeException("Arrival Airport not found"));

        List<Flight> createdFlights = new ArrayList<>();
        LocalDateTime currentDeparture = request.getSchedule().getDepartureTime();
        LocalDateTime currentArrival = request.getSchedule().getArrivalTime();
        LocalDateTime endDate = request.getSchedule().getEndDate();
        
        if (endDate == null || "ONCE".equalsIgnoreCase(request.getSchedule().getScheduleType())) {
            endDate = currentDeparture;
        }

        while (!currentDeparture.isAfter(endDate)) {
            Flight flight = new Flight(
                    request.getFlightNumber(),
                    request.getAirlineCode(),
                    request.getAirlineName(),
                    departureAirport,
                    arrivalAirport,
                    currentDeparture,
                    currentArrival,
                    aircraft,
                    request.getBasePrice(),
                    aircraft.getEconomySeats(),
                    aircraft.getPremiumEconomySeats(),
                    aircraft.getBusinessSeats(),
                    aircraft.getFirstClassSeats()
            );

            if (request.getBaggageCheckInAllowance() != null) flight.setBaggageCheckInAllowance(request.getBaggageCheckInAllowance());
            if (request.getBaggageCabinAllowance() != null) flight.setBaggageCabinAllowance(request.getBaggageCabinAllowance());
            if (request.getCancellationPolicy() != null) flight.setCancellationPolicy(request.getCancellationPolicy());
            if (request.getModificationPolicy() != null) flight.setModificationPolicy(request.getModificationPolicy());
            if (request.getAmenities() != null) flight.setAmenities(new ArrayList<>(request.getAmenities()));

            Flight savedFlight = flightRepository.save(flight);
            generateSeatsForFlight(savedFlight, aircraft, request.getPricing());
            
            createdFlights.add(savedFlight);

            if ("DAILY".equalsIgnoreCase(request.getSchedule().getScheduleType())) {
                currentDeparture = currentDeparture.plusDays(1);
                currentArrival = currentArrival.plusDays(1);
            } else if ("WEEKLY".equalsIgnoreCase(request.getSchedule().getScheduleType())) {
                currentDeparture = currentDeparture.plusWeeks(1);
                currentArrival = currentArrival.plusWeeks(1);
            } else {
                break;
            }
        }

        return createdFlights;
    }

    private void generateSeatsForFlight(Flight flight, Aircraft aircraft, FlightCreateRequestDto.ClassPricingConfig pricing) {
        List<FlightSeat> seats = new ArrayList<>();
        int currentRow = 1;

        // First Class: 4 abreast (A, C, D, F)
        if (aircraft.getFirstClassSeats() > 0) {
            String[] columns = {"A", "C", "D", "F"};
            currentRow = generateSeats(seats, flight, TravelClass.FIRST_CLASS, aircraft.getFirstClassSeats(), columns, currentRow, pricing.getFirstClassPremium());
        }

        // Business Class: 4 abreast (A, C, D, F)
        if (aircraft.getBusinessSeats() > 0) {
            String[] columns = {"A", "C", "D", "F"};
            currentRow = generateSeats(seats, flight, TravelClass.BUSINESS, aircraft.getBusinessSeats(), columns, currentRow, pricing.getBusinessPremium());
        }

        // Premium Economy: 6 abreast (A, B, C, D, E, F)
        if (aircraft.getPremiumEconomySeats() > 0) {
            String[] columns = {"A", "B", "C", "D", "E", "F"};
            currentRow = generateSeats(seats, flight, TravelClass.PREMIUM_ECONOMY, aircraft.getPremiumEconomySeats(), columns, currentRow, pricing.getPremiumEconomyPremium());
        }

        // Economy: 6 abreast (A, B, C, D, E, F)
        if (aircraft.getEconomySeats() > 0) {
            String[] columns = {"A", "B", "C", "D", "E", "F"};
            generateSeats(seats, flight, TravelClass.ECONOMY, aircraft.getEconomySeats(), columns, currentRow, java.math.BigDecimal.ZERO);
        }

        flightSeatRepository.saveAll(seats);
    }

    private int generateSeats(List<FlightSeat> seats, Flight flight, TravelClass travelClass, int totalSeats, String[] columns, int startRow, java.math.BigDecimal premium) {
        int seatsCreated = 0;
        int row = startRow;
        
        while (seatsCreated < totalSeats) {
            for (String col : columns) {
                if (seatsCreated >= totalSeats) break;

                FlightSeat seat = new FlightSeat();
                seat.setFlight(flight);
                seat.setRowNumber(row);
                seat.setSeatColumn(col);
                seat.setSeatNumber(row + col);
                seat.setSeatClass(travelClass);
                seat.setCategory(col.equals("A") || col.equals("F") ? SeatCategory.WINDOW : (col.equals("C") || col.equals("D") ? SeatCategory.AISLE : SeatCategory.MIDDLE));
                seat.setStatus(SeatStatus.AVAILABLE);
                
                if (premium != null && premium.compareTo(java.math.BigDecimal.ZERO) > 0) {
                    seat.setIsPremium(true);
                    seat.setPremiumPrice(premium);
                } else {
                    seat.setIsPremium(false);
                    seat.setPremiumPrice(java.math.BigDecimal.ZERO);
                }

                seats.add(seat);
                seatsCreated++;
            }
            row++;
        }
        return row;
    }

    @Transactional
    public Flight updateFlightSchedule(Long flightId, LocalDateTime newDeparture, LocalDateTime newArrival) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        flight.setDepartureTime(newDeparture);
        flight.setArrivalTime(newArrival);
        return flightRepository.save(flight);
    }

    @Transactional
    public Flight updateFareStructure(Long flightId, BigDecimal newBasePrice) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        flight.setBasePrice(newBasePrice);
        return flightRepository.save(flight);
    }

    @Transactional
    public Flight changeAircraft(Long flightId, Long newAircraftId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        Aircraft newAircraft = aircraftRepository.findById(newAircraftId)
                .orElseThrow(() -> new RuntimeException("Aircraft not found"));

        // Simplistic capacity adjustment logic
        int econDiff = newAircraft.getEconomySeats() - flight.getAircraft().getEconomySeats();
        int premEconDiff = newAircraft.getPremiumEconomySeats() - flight.getAircraft().getPremiumEconomySeats();
        int busDiff = newAircraft.getBusinessSeats() - flight.getAircraft().getBusinessSeats();
        int firstDiff = newAircraft.getFirstClassSeats() - flight.getAircraft().getFirstClassSeats();

        flight.setAircraft(newAircraft);
        flight.setAvailableEconomySeats(Math.max(0, flight.getAvailableEconomySeats() + econDiff));
        flight.setAvailablePremiumEconomySeats(Math.max(0, flight.getAvailablePremiumEconomySeats() + premEconDiff));
        flight.setAvailableBusinessSeats(Math.max(0, flight.getAvailableBusinessSeats() + busDiff));
        flight.setAvailableFirstClassSeats(Math.max(0, flight.getAvailableFirstClassSeats() + firstDiff));

        return flightRepository.save(flight);
    }

    @Transactional
    public Flight updateFlightStatus(Long flightId, FlightStatus status, Integer delayMinutes) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        flight.setStatus(status);

        if (delayMinutes != null) {
            flight.setDelayMinutes(delayMinutes);
        }

        Flight savedFlight = flightRepository.save(flight);

        if (status == FlightStatus.DELAYED && delayMinutes != null && delayMinutes > 0) {
            List<Booking> affectedBookings = bookingRepository.findByFlightId(flightId);
            notificationService.sendFlightDelayNotification(savedFlight, affectedBookings);
        }

        return savedFlight;
    }

    @Transactional
    public Flight applyDynamicPricing(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        
        int totalCapacity = flight.getAircraft().getTotalSeats();
        int availableSeats = flight.getAvailableEconomySeats() + flight.getAvailablePremiumEconomySeats() 
                           + flight.getAvailableBusinessSeats() + flight.getAvailableFirstClassSeats();
        
        int soldSeats = totalCapacity - availableSeats;
        
        // If more than 80% full, increase price by 20%
        if (totalCapacity > 0 && ((double) soldSeats / totalCapacity) > 0.80) {
            BigDecimal multiplier = new BigDecimal("1.20");
            flight.setBasePrice(flight.getBasePrice().multiply(multiplier).setScale(2, RoundingMode.HALF_UP));
        }
        
        return flightRepository.save(flight);
    }

    public List<Flight> searchFlights(String airlineCode, Long departureAirportId, Long arrivalAirportId, 
                                      LocalDateTime startDate, LocalDateTime endDate, FlightStatus status) {
        Specification<Flight> spec = Specification.where((Specification<Flight>) null);

        if (airlineCode != null && !airlineCode.isEmpty()) {
            spec = spec.and(FlightSpecification.hasAirline(airlineCode));
        }
        if (departureAirportId != null && arrivalAirportId != null) {
            spec = spec.and(FlightSpecification.hasRoute(departureAirportId, arrivalAirportId));
        }
        if (startDate != null && endDate != null) {
            spec = spec.and(FlightSpecification.isBetweenDates(startDate, endDate));
        }
        if (status != null) {
            spec = spec.and(FlightSpecification.hasStatus(status));
        }

        return flightRepository.findAll(spec);
    }

    public FlightReportDto generateFlightReport(String airlineCode, Long departureAirportId, Long arrivalAirportId, 
                                                LocalDateTime startDate, LocalDateTime endDate, FlightStatus status) {
        List<Flight> flights = searchFlights(airlineCode, departureAirportId, arrivalAirportId, startDate, endDate, status);

        List<FlightOccupancyDto> occupancyDetails = flights.stream().map(flight -> {
            int totalCapacity = flight.getAircraft().getTotalSeats();
            int availableSeats = flight.getAvailableEconomySeats() + flight.getAvailablePremiumEconomySeats() 
                               + flight.getAvailableBusinessSeats() + flight.getAvailableFirstClassSeats();
            int bookedSeats = totalCapacity - availableSeats;
            double occupancyRate = totalCapacity > 0 ? (double) bookedSeats / totalCapacity : 0.0;
            return new FlightOccupancyDto(flight.getId(), flight.getFlightNumber(), totalCapacity, bookedSeats, occupancyRate);
        }).collect(Collectors.toList());

        double totalRate = occupancyDetails.stream().mapToDouble(FlightOccupancyDto::getOccupancyRate).sum();
        double averageRate = flights.isEmpty() ? 0.0 : totalRate / flights.size();

        return new FlightReportDto(flights.size(), averageRate, occupancyDetails);
    }
}
