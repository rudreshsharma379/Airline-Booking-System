package com.airline.booking.service;

import com.airline.booking.dto.BookingSummaryDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.BookingStatus;
import com.airline.booking.model.Flight;
import com.airline.booking.repository.BookingRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingHistoryService {

    private final BookingRepository bookingRepository;

    public BookingHistoryService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<BookingSummaryDto> getBookingHistory(Long userId, String statusFilter, LocalDate startDate, LocalDate endDate, String sortDirection) {
        Specification<Booking> spec = Specification.where((root, query, cb) -> 
            cb.equal(root.get("user").get("id"), userId)
        );

        if (startDate != null && endDate != null) {
            spec = spec.and((root, query, cb) -> 
                cb.between(root.get("bookingDate"), startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay())
            );
        }

        if (statusFilter != null && !statusFilter.isEmpty()) {
            if ("cancelled".equalsIgnoreCase(statusFilter)) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), BookingStatus.CANCELLED));
            } else if ("upcoming".equalsIgnoreCase(statusFilter)) {
                spec = spec.and((root, query, cb) -> cb.notEqual(root.get("status"), BookingStatus.CANCELLED));
                // Realistically, would filter by flight departure dates being > now
            } else if ("past".equalsIgnoreCase(statusFilter)) {
                spec = spec.and((root, query, cb) -> cb.notEqual(root.get("status"), BookingStatus.CANCELLED));
            }
        }

        Sort.Direction dir = "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(dir, "bookingDate");

        List<Booking> bookings = bookingRepository.findAll(spec, sort);

        return bookings.stream().map(this::mapToSummary).collect(Collectors.toList());
    }

    public byte[] exportHistory(Long userId) {
        Specification<Booking> spec = Specification.where((root, query, cb) -> cb.equal(root.get("user").get("id"), userId));
        List<Booking> bookings = bookingRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "bookingDate"));

        StringBuilder csv = new StringBuilder();
        csv.append("Booking ID,PNR,Date,Status,Total Amount\n");
        for (Booking b : bookings) {
            csv.append(b.getId()).append(",")
               .append(b.getBookingReference()).append(",")
               .append(b.getBookingDate()).append(",")
               .append(b.getStatus()).append(",")
               .append(b.getTotalAmount()).append("\n");
        }
        return csv.toString().getBytes();
    }

    private BookingSummaryDto mapToSummary(Booking booking) {
        BookingSummaryDto dto = new BookingSummaryDto();
        dto.setBookingId(booking.getId());
        dto.setBookingReference(booking.getBookingReference());
        dto.setBookingDate(booking.getBookingDate());
        dto.setStatus(booking.getStatus().name());
        dto.setTotalAmount(booking.getTotalAmount());

        List<Flight> flights = booking.getFlights();
        if (flights != null && !flights.isEmpty()) {
            // Sort by departure time to find origin and destination
            flights.sort(Comparator.comparing(Flight::getDepartureTime));
            dto.setOriginAirportCode(flights.get(0).getDepartureAirport().getCode());
            dto.setDestinationAirportCode(flights.get(flights.size() - 1).getArrivalAirport().getCode());
        }

        return dto;
    }
}
