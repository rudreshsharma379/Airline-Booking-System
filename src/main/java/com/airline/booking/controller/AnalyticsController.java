package com.airline.booking.controller;

import com.airline.booking.dto.*;
import com.airline.booking.service.AnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/bookings/daily")
    public ResponseEntity<List<DailyBookingReportDto>> getDailyBookings(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.generateDailyBookingReport(startDate, endDate));
    }

    @GetMapping("/revenue")
    public ResponseEntity<List<RevenueReportDto>> getRevenueReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.generateRevenueReport(startDate, endDate));
    }

    @GetMapping("/trends/route")
    public ResponseEntity<List<TrendReportDto>> getBookingTrendsByRoute() {
        return ResponseEntity.ok(analyticsService.analyzeBookingTrendsByRoute());
    }

    @GetMapping("/trends/airline")
    public ResponseEntity<List<TrendReportDto>> getBookingTrendsByAirline() {
        return ResponseEntity.ok(analyticsService.analyzeBookingTrendsByAirline());
    }

    @GetMapping("/metrics/average-value")
    public ResponseEntity<BigDecimal> getAverageBookingValue() {
        return ResponseEntity.ok(analyticsService.calculateAverageBookingValue());
    }

    @GetMapping("/metrics/cancellation-rate")
    public ResponseEntity<List<RateReportDto>> getCancellationRates() {
        return ResponseEntity.ok(analyticsService.getBookingCancellationRates());
    }

    @GetMapping("/metrics/payment-rate")
    public ResponseEntity<List<RateReportDto>> getPaymentRates() {
        return ResponseEntity.ok(analyticsService.getPaymentSuccessRates());
    }

    @GetMapping("/flights/{flightId}/occupancy")
    public ResponseEntity<FlightOccupancyReportDto> getFlightOccupancy(@PathVariable Long flightId) {
        return ResponseEntity.ok(analyticsService.calculateFlightOccupancyRate(flightId));
    }

    @GetMapping("/flights/{flightId}/seat-utilization")
    public ResponseEntity<List<SeatUtilizationReportDto>> getSeatUtilization(@PathVariable Long flightId) {
        return ResponseEntity.ok(analyticsService.calculateSeatUtilization(flightId));
    }

    @GetMapping("/flights/revenue")
    public ResponseEntity<List<FlightRevenueReportDto>> getFlightRevenue() {
        return ResponseEntity.ok(analyticsService.getRevenuePerFlight());
    }

    @GetMapping("/airlines/performance")
    public ResponseEntity<List<AirlinePerformanceReportDto>> getAirlinePerformance() {
        return ResponseEntity.ok(analyticsService.compareAirlinePerformance());
    }

    @GetMapping("/bookings/peak-periods")
    public ResponseEntity<List<PeakBookingPeriodDto>> getPeakBookingPeriods() {
        return ResponseEntity.ok(analyticsService.identifyPeakBookingPeriods());
    }

    @GetMapping("/passengers/demographics")
    public ResponseEntity<List<DemographicReportDto>> getPassengerDemographics() {
        return ResponseEntity.ok(analyticsService.analyzePassengerDemographics());
    }

    @GetMapping("/passengers/preferences")
    public ResponseEntity<List<PreferenceReportDto>> getPassengerPreferences() {
        return ResponseEntity.ok(analyticsService.analyzePassengerPreferences());
    }

    @GetMapping("/passengers/repeat")
    public ResponseEntity<List<RepeatCustomerReportDto>> getRepeatCustomers() {
        return ResponseEntity.ok(analyticsService.trackRepeatCustomers());
    }

    @GetMapping("/passengers/{userId}/lifetime-value")
    public ResponseEntity<BigDecimal> getCustomerLifetimeValue(@PathVariable Long userId) {
        return ResponseEntity.ok(analyticsService.calculateCustomerLifetimeValue(userId));
    }
}
