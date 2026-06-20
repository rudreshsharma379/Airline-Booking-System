package com.airline.booking.repository;

import com.airline.booking.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByTicketNumber(String ticketNumber);
    List<Ticket> findByBookingId(Long bookingId);
    
    @org.springframework.data.jpa.repository.Query("SELECT COUNT(t) FROM Ticket t WHERE t.flight.id = :flightId")
    Integer countTicketsByFlightId(@org.springframework.data.repository.query.Param("flightId") Long flightId);

    @org.springframework.data.jpa.repository.Query("SELECT t.flightSeat.seatClass, COUNT(t) FROM Ticket t WHERE t.flight.id = :flightId GROUP BY t.flightSeat.seatClass")
    List<Object[]> countTicketsByFlightIdAndClass(@org.springframework.data.repository.query.Param("flightId") Long flightId);
}
