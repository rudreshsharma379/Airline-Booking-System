package com.airline.booking.service;

import com.airline.booking.dto.SeatSelectionRequestDto;
import com.airline.booking.dto.TicketDto;
import com.airline.booking.model.*;
import com.airline.booking.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SeatSelectionService {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final FlightSeatRepository flightSeatRepository;
    private final PassengerProfileRepository passengerProfileRepository;

    public SeatSelectionService(BookingRepository bookingRepository, TicketRepository ticketRepository, FlightSeatRepository flightSeatRepository, PassengerProfileRepository passengerProfileRepository) {
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
        this.flightSeatRepository = flightSeatRepository;
        this.passengerProfileRepository = passengerProfileRepository;
    }

    @Transactional
    public TicketDto selectSeat(Long bookingId, SeatSelectionRequestDto request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        Ticket ticket = ticketRepository.findByBookingId(bookingId).stream()
                .filter(t -> t.getFlight().getId().equals(request.getFlightId()) && t.getPassengerProfile().getId().equals(request.getPassengerProfileId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Ticket not found for given flight and passenger"));

        FlightSeat seat = flightSeatRepository.findById(request.getFlightSeatId())
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new RuntimeException("Seat is not available");
        }

        PassengerProfile passenger = ticket.getPassengerProfile();
        if (seat.getIsEmergencyExit() && !passenger.getIsAdult()) {
            throw new RuntimeException("Emergency exit rows are restricted to adults");
        }

        // Release old seat if changing
        if (ticket.getFlightSeat() != null) {
            FlightSeat oldSeat = ticket.getFlightSeat();
            oldSeat.setStatus(SeatStatus.AVAILABLE);
            booking.setTotalAmount(booking.getTotalAmount().subtract(ticket.getSeatPremium()));
            flightSeatRepository.save(oldSeat);
        }

        // Assign new seat
        seat.setStatus(SeatStatus.RESERVED);
        ticket.setFlightSeat(seat);
        ticket.setSeatPremium(seat.getPremiumPrice());
        booking.setTotalAmount(booking.getTotalAmount().add(seat.getPremiumPrice()));

        com.airline.booking.state.BookingContext context = new com.airline.booking.state.BookingContext(booking, bookingRepository);
        context.processSeatSelection();

        flightSeatRepository.save(seat);
        ticketRepository.save(ticket);
        // booking save is handled by context if status changed, but we can call it again
        bookingRepository.save(booking);

        return mapToDto(ticket);
    }

    @Transactional
    public void unselectSeat(Long bookingId, Long ticketId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        if (!ticket.getBooking().getId().equals(bookingId)) {
            throw new RuntimeException("Ticket does not belong to booking");
        }

        if (ticket.getFlightSeat() != null) {
            FlightSeat oldSeat = ticket.getFlightSeat();
            oldSeat.setStatus(SeatStatus.AVAILABLE);
            booking.setTotalAmount(booking.getTotalAmount().subtract(ticket.getSeatPremium()));
            ticket.setFlightSeat(null);
            ticket.setSeatPremium(BigDecimal.ZERO);
            
            flightSeatRepository.save(oldSeat);
            ticketRepository.save(ticket);
            bookingRepository.save(booking);
        }
    }

    @Transactional
    public List<TicketDto> autoAssignSeats(Long bookingId, Long flightId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        List<Ticket> ticketsToAssign = ticketRepository.findByBookingId(bookingId).stream()
                .filter(t -> t.getFlight().getId().equals(flightId) && t.getFlightSeat() == null)
                .collect(Collectors.toList());

        if (ticketsToAssign.isEmpty()) {
            return ticketRepository.findByBookingId(bookingId).stream()
                    .filter(t -> t.getFlight().getId().equals(flightId))
                    .map(this::mapToDto)
                    .collect(Collectors.toList());
        }

        List<FlightSeat> availableSeats = flightSeatRepository.findByFlightId(flightId).stream()
                .filter(s -> s.getStatus() == SeatStatus.AVAILABLE)
                .sorted(Comparator.comparing(FlightSeat::getRowNumber).thenComparing(FlightSeat::getSeatColumn))
                .collect(Collectors.toList());

        int numPassengers = ticketsToAssign.size();

        // Attempt to find adjacent seats
        List<FlightSeat> assignedSeats = findAdjacentSeats(availableSeats, numPassengers);

        if (assignedSeats.isEmpty()) {
            // Fallback: Assign any available
            if (availableSeats.size() < numPassengers) {
                throw new RuntimeException("Not enough available seats to auto-assign");
            }
            assignedSeats = availableSeats.subList(0, numPassengers);
        }

        List<FlightSeat> finalAssignedSeats = assignedSeats;
        for (int i = 0; i < numPassengers; i++) {
            Ticket ticket = ticketsToAssign.get(i);
            FlightSeat seat = finalAssignedSeats.get(i);

            // Skip exit rows for children if possible, but for auto-assign we prefer regular seats anyway
            if (seat.getIsEmergencyExit() && !ticket.getPassengerProfile().getIsAdult()) {
                // simple fallback: find a non-exit seat
                FlightSeat safeSeat = availableSeats.stream()
                        .filter(s -> !s.getIsEmergencyExit() && !finalAssignedSeats.contains(s))
                        .findFirst().orElseThrow(() -> new RuntimeException("No safe seat for child found"));
                seat = safeSeat;
                finalAssignedSeats.set(i, safeSeat);
            }

            seat.setStatus(SeatStatus.RESERVED);
            ticket.setFlightSeat(seat);
            ticket.setSeatPremium(seat.getPremiumPrice());
            booking.setTotalAmount(booking.getTotalAmount().add(seat.getPremiumPrice()));

            flightSeatRepository.save(seat);
            ticketRepository.save(ticket);
        }

        com.airline.booking.state.BookingContext context = new com.airline.booking.state.BookingContext(booking, bookingRepository);
        context.processSeatSelection();
        
        bookingRepository.save(booking);

        return ticketRepository.findByBookingId(bookingId).stream()
                .filter(t -> t.getFlight().getId().equals(flightId))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private List<FlightSeat> findAdjacentSeats(List<FlightSeat> availableSeats, int requiredCount) {
        if (requiredCount == 0) return new ArrayList<>();
        if (requiredCount == 1) return List.of(availableSeats.get(0));

        // Group by row
        java.util.Map<Integer, List<FlightSeat>> byRow = availableSeats.stream()
                .collect(Collectors.groupingBy(FlightSeat::getRowNumber));

        for (java.util.Map.Entry<Integer, List<FlightSeat>> entry : byRow.entrySet()) {
            List<FlightSeat> rowSeats = entry.getValue();
            if (rowSeats.size() >= requiredCount) {
                // Sort by column
                rowSeats.sort(Comparator.comparing(FlightSeat::getSeatColumn));
                // Try to find contiguous block
                for (int i = 0; i <= rowSeats.size() - requiredCount; i++) {
                    List<FlightSeat> sublist = rowSeats.subList(i, i + requiredCount);
                    boolean isContiguous = true;
                    for (int j = 0; j < sublist.size() - 1; j++) {
                        char c1 = sublist.get(j).getSeatColumn().charAt(0);
                        char c2 = sublist.get(j + 1).getSeatColumn().charAt(0);
                        if (c2 - c1 != 1) { // Not adjacent letters
                            isContiguous = false;
                            break;
                        }
                    }
                    if (isContiguous) {
                        return new ArrayList<>(sublist);
                    }
                }
            }
        }
        return new ArrayList<>();
    }

    private TicketDto mapToDto(Ticket ticket) {
        TicketDto dto = new TicketDto();
        dto.setId(ticket.getId());
        dto.setBookingId(ticket.getBooking().getId());
        dto.setFlightId(ticket.getFlight().getId());
        dto.setPassengerProfileId(ticket.getPassengerProfile().getId());
        dto.setPassengerName(ticket.getPassengerProfile().getFirstName() + " " + ticket.getPassengerProfile().getLastName());
        dto.setTicketNumber(ticket.getTicketNumber());
        dto.setBaseFare(ticket.getBaseFare());
        dto.setSeatPremium(ticket.getSeatPremium());
        if (ticket.getFlightSeat() != null) {
            dto.setFlightSeatId(ticket.getFlightSeat().getId());
            dto.setSeatNumber(ticket.getFlightSeat().getSeatNumber());
        }
        return dto;
    }
}
