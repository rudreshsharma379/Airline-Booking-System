package com.airline.booking.repository;

import com.airline.booking.model.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    List<PaymentTransaction> findByBookingId(Long bookingId);

    @org.springframework.data.jpa.repository.Query("SELECT new com.airline.booking.dto.RevenueReportDto(CAST(p.timestamp AS localdate), SUM(p.amount)) FROM PaymentTransaction p WHERE p.status = 'SUCCESS' AND p.timestamp >= :startDate AND p.timestamp <= :endDate GROUP BY CAST(p.timestamp AS localdate) ORDER BY CAST(p.timestamp AS localdate)")
    List<com.airline.booking.dto.RevenueReportDto> getRevenueReport(@org.springframework.data.repository.query.Param("startDate") java.time.LocalDateTime startDate, @org.springframework.data.repository.query.Param("endDate") java.time.LocalDateTime endDate);

    @org.springframework.data.jpa.repository.Query("SELECT p.status, COUNT(p) FROM PaymentTransaction p GROUP BY p.status")
    List<Object[]> getPaymentCountsByStatus();
}
