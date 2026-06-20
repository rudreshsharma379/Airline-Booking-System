package com.airline.booking.service;

import com.airline.booking.dto.BookingDetailsDto;
import com.airline.booking.dto.FlightSummaryDto;
import com.airline.booking.dto.TicketDetailsDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.Flight;
import com.airline.booking.model.Ticket;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingRetrievalService {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;

    public BookingRetrievalService(BookingRepository bookingRepository, TicketRepository ticketRepository) {
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public BookingDetailsDto getBookingByPnr(String pnr) {
        Booking booking = bookingRepository.findByBookingReference(pnr)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        return mapToDto(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingDetailsDto> getBookingsByEmail(String email) {
        return bookingRepository.findByContactEmail(email).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookingDetailsDto> getBookingsByPhone(String phone) {
        return bookingRepository.findByContactPhone(phone).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BookingDetailsDto getBookingByTicketNumber(String ticketNumber) {
        Ticket ticket = ticketRepository.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        return mapToDto(ticket.getBooking());
    }

    public byte[] generateMockPdf(Long bookingId) {
        // Return a mock byte array representing a PDF stream
        String mockContent = "MOCK PDF CONTENT FOR BOOKING " + bookingId;
        return mockContent.getBytes();
    }

    private BookingDetailsDto mapToDto(Booking booking) {
        BookingDetailsDto dto = new BookingDetailsDto();
        dto.setBookingReference(booking.getBookingReference());
        dto.setBookingDate(booking.getBookingDate());
        dto.setExpiryTime(booking.getExpiryTime());
        dto.setStatus(booking.getStatus().name());
        dto.setTotalAmount(booking.getTotalAmount());
        dto.setContactEmail(booking.getContactEmail());
        dto.setContactPhone(booking.getContactPhone());

        List<FlightSummaryDto> flightDtos = booking.getFlights().stream().map(f -> {
            FlightSummaryDto fdto = new FlightSummaryDto();
            fdto.setFlightId(f.getId());
            fdto.setFlightNumber(f.getFlightNumber());
            fdto.setAirlineCode(f.getAirlineCode());
            fdto.setDepartureAirport(f.getDepartureAirport().getCode());
            fdto.setArrivalAirport(f.getArrivalAirport().getCode());
            fdto.setDepartureTime(f.getDepartureTime());
            fdto.setArrivalTime(f.getArrivalTime());
            return fdto;
        }).collect(Collectors.toList());
        dto.setFlights(flightDtos);

        List<TicketDetailsDto> ticketDtos = booking.getTickets().stream().map(t -> {
            TicketDetailsDto tdto = new TicketDetailsDto();
            tdto.setTicketNumber(t.getTicketNumber());
            tdto.setPassengerFirstName(t.getPassengerProfile().getFirstName());
            tdto.setPassengerLastName(t.getPassengerProfile().getLastName());
            if (t.getFlightSeat() != null) {
                tdto.setSeatNumber(t.getFlightSeat().getSeatNumber());
                tdto.setSeatClass(t.getFlightSeat().getSeatClass().name());
            }
            tdto.setCheckInStatus(t.getCheckInStatus());
            tdto.setBaseFare(t.getBaseFare());
            tdto.setSeatPremium(t.getSeatPremium());
            tdto.setFlightId(t.getFlight().getId());
            return tdto;
        }).collect(Collectors.toList());
        dto.setTickets(ticketDtos);

        return dto;
    }
}
