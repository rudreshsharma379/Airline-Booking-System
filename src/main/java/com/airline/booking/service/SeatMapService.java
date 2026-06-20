package com.airline.booking.service;

import com.airline.booking.dto.FlightSeatDto;
import com.airline.booking.dto.SeatMapDto;
import com.airline.booking.model.*;
import com.airline.booking.repository.FlightRepository;
import com.airline.booking.repository.FlightSeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SeatMapService {

    private final FlightSeatRepository seatRepository;
    private final FlightRepository flightRepository;

    public SeatMapService(FlightSeatRepository seatRepository, FlightRepository flightRepository) {
        this.seatRepository = seatRepository;
        this.flightRepository = flightRepository;
    }

    @Transactional
    public SeatMapDto getSeatMap(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        if (!seatRepository.existsByFlightId(flightId)) {
            generateSeatsForFlight(flight);
        }

        List<FlightSeat> seats = seatRepository.findByFlightId(flightId);

        List<FlightSeatDto> seatDtos = seats.stream().map(this::mapToDto).collect(Collectors.toList());

        Map<String, List<FlightSeatDto>> grouped = seatDtos.stream()
                .collect(Collectors.groupingBy(s -> s.getSeatClass().name()));

        SeatMapDto mapDto = new SeatMapDto();
        mapDto.setFlightId(flight.getId());
        mapDto.setFlightNumber(flight.getFlightNumber());
        mapDto.setSeatsByClass(grouped);

        return mapDto;
    }

    private void generateSeatsForFlight(Flight flight) {
        Aircraft aircraft = flight.getAircraft();
        List<FlightSeat> seatsToSave = new ArrayList<>();

        int currentRow = 1;
        
        // Generate First Class (1-2 layout)
        currentRow = generateCabinSection(flight, seatsToSave, TravelClass.FIRST_CLASS, currentRow, aircraft.getFirstClassSeats(), 3, Arrays.asList("A", "C", "D"));
        
        // Generate Business Class (2-2 layout)
        currentRow = generateCabinSection(flight, seatsToSave, TravelClass.BUSINESS, currentRow, aircraft.getBusinessSeats(), 4, Arrays.asList("A", "B", "E", "F"));
        
        // Generate Premium Economy (2-3-2 layout)
        currentRow = generateCabinSection(flight, seatsToSave, TravelClass.PREMIUM_ECONOMY, currentRow, aircraft.getPremiumEconomySeats(), 7, Arrays.asList("A", "B", "C", "D", "E", "F", "G"));
        
        // Generate Economy (3-3 layout)
        generateCabinSection(flight, seatsToSave, TravelClass.ECONOMY, currentRow, aircraft.getEconomySeats(), 6, Arrays.asList("A", "B", "C", "D", "E", "F"));

        seatRepository.saveAll(seatsToSave);
    }

    private int generateCabinSection(Flight flight, List<FlightSeat> seats, TravelClass travelClass, int startRow, int totalSeats, int seatsPerRow, List<String> columns) {
        if (totalSeats <= 0) return startRow;

        int row = startRow;
        int seatsGenerated = 0;
        Random rand = new Random(flight.getId() + travelClass.hashCode()); // Deterministic random

        while (seatsGenerated < totalSeats) {
            boolean isEmergencyExit = (travelClass == TravelClass.ECONOMY && (row == 12 || row == 14));
            
            for (int colIdx = 0; colIdx < seatsPerRow; colIdx++) {
                if (seatsGenerated >= totalSeats) break;

                String col = columns.get(colIdx);
                FlightSeat seat = new FlightSeat();
                seat.setFlight(flight);
                seat.setRowNumber(row);
                seat.setSeatColumn(col);
                seat.setSeatNumber(row + col);
                seat.setSeatClass(travelClass);

                // Assign category based on position
                if (colIdx == 0 || colIdx == seatsPerRow - 1) {
                    seat.setCategory(SeatCategory.WINDOW);
                } else if (seatsPerRow == 3 && colIdx == 1) {
                     seat.setCategory(SeatCategory.AISLE); // middle of 3 is aisle usually if 1-2
                } else if (seatsPerRow == 4) {
                     seat.setCategory(SeatCategory.AISLE); // all middle seats in 2-2 are aisle
                } else if (seatsPerRow == 6 && (colIdx == 2 || colIdx == 3)) {
                     seat.setCategory(SeatCategory.AISLE); // C and D are aisle
                } else if (seatsPerRow == 7 && (colIdx == 1 || colIdx == 5)) {
                     seat.setCategory(SeatCategory.AISLE); 
                } else {
                    seat.setCategory(SeatCategory.MIDDLE);
                }

                // Logic for premium/exit
                seat.setIsEmergencyExit(isEmergencyExit);
                if (travelClass == TravelClass.FIRST_CLASS || travelClass == TravelClass.BUSINESS || isEmergencyExit) {
                    seat.setIsPremium(true);
                    seat.setPremiumPrice(new BigDecimal("50.00"));
                    seat.getAmenities().add("Extra Legroom");
                    seat.getAmenities().add("Power Outlet");
                }

                // Randomly assign booked/blocked status to simulate real flight
                int randStatus = rand.nextInt(10);
                if (randStatus < 2) {
                    seat.setStatus(SeatStatus.BOOKED);
                } else if (randStatus == 2) {
                    seat.setStatus(SeatStatus.BLOCKED);
                } else {
                    seat.setStatus(SeatStatus.AVAILABLE);
                }

                seats.add(seat);
                seatsGenerated++;
            }
            row++;
        }
        return row;
    }

    private FlightSeatDto mapToDto(FlightSeat seat) {
        FlightSeatDto dto = new FlightSeatDto();
        dto.setId(seat.getId());
        dto.setSeatNumber(seat.getSeatNumber());
        dto.setRowNumber(seat.getRowNumber());
        dto.setSeatColumn(seat.getSeatColumn());
        dto.setSeatClass(seat.getSeatClass());
        dto.setCategory(seat.getCategory());
        dto.setStatus(seat.getStatus());
        dto.setIsEmergencyExit(seat.getIsEmergencyExit());
        dto.setIsPremium(seat.getIsPremium());
        dto.setPremiumPrice(seat.getPremiumPrice());
        dto.setAmenities(seat.getAmenities());
        return dto;
    }
}
