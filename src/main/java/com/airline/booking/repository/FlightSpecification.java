package com.airline.booking.repository;

import com.airline.booking.model.Flight;
import com.airline.booking.model.FlightStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class FlightSpecification {

    public static Specification<Flight> hasAirline(String airlineCode) {
        return (root, query, cb) -> cb.equal(cb.upper(root.get("airlineCode")), airlineCode.toUpperCase());
    }

    public static Specification<Flight> hasRoute(Long departureAirportId, Long arrivalAirportId) {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("departureAirport").get("id"), departureAirportId),
                cb.equal(root.get("arrivalAirport").get("id"), arrivalAirportId)
        );
    }

    public static Specification<Flight> isBetweenDates(LocalDateTime start, LocalDateTime end) {
        return (root, query, cb) -> cb.between(root.get("departureTime"), start, end);
    }

    public static Specification<Flight> hasStatus(FlightStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
}
