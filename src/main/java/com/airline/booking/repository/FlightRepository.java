package com.airline.booking.repository;

import com.airline.booking.model.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long>, JpaSpecificationExecutor<Flight> {
    List<Flight> findByDepartureTimeBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT f FROM Flight f WHERE " +
           "((LOWER(f.departureAirport.code) = LOWER(:source) OR LOWER(f.departureAirport.city) LIKE LOWER(CONCAT('%', :source, '%'))) " +
           "AND (LOWER(f.arrivalAirport.code) = LOWER(:destination) OR LOWER(f.arrivalAirport.city) LIKE LOWER(CONCAT('%', :destination, '%')))) " +
           "AND f.departureTime >= :startOfDay AND f.departureTime < :endOfDay " +
           "AND f.status = 'SCHEDULED' " +
           "AND (" +
           "  (:travelClass = 'ECONOMY' AND f.availableEconomySeats >= :minSeats) OR " +
           "  (:travelClass = 'PREMIUM_ECONOMY' AND f.availablePremiumEconomySeats >= :minSeats) OR " +
           "  (:travelClass = 'BUSINESS' AND f.availableBusinessSeats >= :minSeats) OR " +
           "  (:travelClass = 'FIRST_CLASS' AND f.availableFirstClassSeats >= :minSeats) " +
           ")")
    List<Flight> findBySourceAndDestinationAndDateAndSeatsAndClass(
            @Param("source") String source, 
            @Param("destination") String destination,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay,
            @Param("minSeats") Integer minSeats,
            @Param("travelClass") String travelClass);

    @Query("SELECT f FROM Flight f WHERE " +
           "(LOWER(f.departureAirport.code) = LOWER(:source) OR LOWER(f.departureAirport.city) LIKE LOWER(CONCAT('%', :source, '%'))) " +
           "AND f.departureTime >= :startTime AND f.departureTime <= :endTime " +
           "AND f.status = 'SCHEDULED' " +
           "AND (" +
           "  (:travelClass = 'ECONOMY' AND f.availableEconomySeats >= :minSeats) OR " +
           "  (:travelClass = 'PREMIUM_ECONOMY' AND f.availablePremiumEconomySeats >= :minSeats) OR " +
           "  (:travelClass = 'BUSINESS' AND f.availableBusinessSeats >= :minSeats) OR " +
           "  (:travelClass = 'FIRST_CLASS' AND f.availableFirstClassSeats >= :minSeats) " +
           ")")
    List<Flight> findOutboundFlights(
            @Param("source") String source, 
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("minSeats") Integer minSeats,
            @Param("travelClass") String travelClass);
}
