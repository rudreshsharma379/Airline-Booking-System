package com.airline.booking.repository;

import com.airline.booking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {
    List<Booking> findByUserId(Long userId);
    Optional<Booking> findByBookingReference(String bookingReference);
    List<Booking> findByContactEmail(String contactEmail);
    List<Booking> findByContactPhone(String contactPhone);

    @Query("SELECT DISTINCT b FROM Booking b JOIN b.tickets t WHERE t.flight.id = :flightId")
    List<Booking> findByFlightId(@Param("flightId") Long flightId);

    // Reporting Queries
    @Query("SELECT new com.airline.booking.dto.DailyBookingReportDto(CAST(b.bookingDate AS localdate), COUNT(b)) FROM Booking b WHERE b.bookingDate >= :startDate AND b.bookingDate <= :endDate GROUP BY CAST(b.bookingDate AS localdate) ORDER BY CAST(b.bookingDate AS localdate)")
    List<com.airline.booking.dto.DailyBookingReportDto> getDailyBookingCount(@Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate);

    @Query("SELECT new com.airline.booking.dto.TrendReportDto(CONCAT(f.departureAirport.code, '-', f.arrivalAirport.code), COUNT(b)) FROM Booking b JOIN b.tickets t JOIN t.flight f GROUP BY f.departureAirport.code, f.arrivalAirport.code ORDER BY COUNT(b) DESC")
    List<com.airline.booking.dto.TrendReportDto> getBookingTrendsByRoute();

    @Query("SELECT new com.airline.booking.dto.TrendReportDto(f.airlineName, COUNT(b)) FROM Booking b JOIN b.tickets t JOIN t.flight f GROUP BY f.airlineName ORDER BY COUNT(b) DESC")
    List<com.airline.booking.dto.TrendReportDto> getBookingTrendsByAirline();

    @Query("SELECT AVG(b.totalAmount) FROM Booking b")
    java.math.BigDecimal getAverageBookingValue();

    @Query("SELECT b.status, COUNT(b) FROM Booking b GROUP BY b.status")
    List<Object[]> getBookingCountsByStatus();

    @Query("SELECT new com.airline.booking.dto.AirlinePerformanceReportDto(f.airlineName, COUNT(DISTINCT f.id), SUM(b.totalAmount)) FROM Booking b JOIN b.tickets t JOIN t.flight f GROUP BY f.airlineName ORDER BY SUM(b.totalAmount) DESC")
    List<com.airline.booking.dto.AirlinePerformanceReportDto> getAirlinePerformance();

    @Query("SELECT new com.airline.booking.dto.FlightRevenueReportDto(f.id, f.flightNumber, SUM(b.totalAmount)) FROM Booking b JOIN b.tickets t JOIN t.flight f GROUP BY f.id, f.flightNumber ORDER BY SUM(b.totalAmount) DESC")
    List<com.airline.booking.dto.FlightRevenueReportDto> getFlightRevenue();

    // Grouping by Month (YYYY-MM)
    @Query("SELECT new com.airline.booking.dto.PeakBookingPeriodDto(SUBSTRING(CAST(b.bookingDate AS string), 1, 7), COUNT(b)) FROM Booking b GROUP BY SUBSTRING(CAST(b.bookingDate AS string), 1, 7) ORDER BY COUNT(b) DESC")
    List<com.airline.booking.dto.PeakBookingPeriodDto> getPeakBookingPeriodsByMonth();

    @Query("SELECT new com.airline.booking.dto.RepeatCustomerReportDto(b.user.id, b.user.name, b.user.email, COUNT(b), SUM(b.totalAmount)) FROM Booking b GROUP BY b.user.id, b.user.name, b.user.email HAVING COUNT(b) > 1 ORDER BY COUNT(b) DESC")
    List<com.airline.booking.dto.RepeatCustomerReportDto> getRepeatCustomers();

    @Query("SELECT SUM(b.totalAmount) FROM Booking b WHERE b.user.id = :userId")
    java.math.BigDecimal calculateLifetimeValue(@org.springframework.data.repository.query.Param("userId") Long userId);
}
