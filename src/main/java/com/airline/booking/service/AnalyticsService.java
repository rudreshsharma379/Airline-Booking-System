package com.airline.booking.service;

import com.airline.booking.dto.DailyBookingReportDto;
import com.airline.booking.dto.RateReportDto;
import com.airline.booking.dto.*;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.FlightRepository;
import com.airline.booking.repository.PassengerProfileRepository;
import com.airline.booking.repository.PaymentTransactionRepository;
import com.airline.booking.repository.TicketRepository;
import org.springframework.stereotype.Service;
import com.airline.booking.model.BookingStatus;
import com.airline.booking.model.Flight;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnalyticsService {

    private final BookingRepository bookingRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;
    private final PassengerProfileRepository passengerProfileRepository;

    public AnalyticsService(BookingRepository bookingRepository, PaymentTransactionRepository paymentTransactionRepository, FlightRepository flightRepository, TicketRepository ticketRepository, PassengerProfileRepository passengerProfileRepository) {
        this.bookingRepository = bookingRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.flightRepository = flightRepository;
        this.ticketRepository = ticketRepository;
        this.passengerProfileRepository = passengerProfileRepository;
    }

    public List<DailyBookingReportDto> generateDailyBookingReport(LocalDate startDate, LocalDate endDate) {
        return bookingRepository.getDailyBookingCount(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
    }

    public List<RevenueReportDto> generateRevenueReport(LocalDate startDate, LocalDate endDate) {
        return paymentTransactionRepository.getRevenueReport(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
    }

    public List<TrendReportDto> analyzeBookingTrendsByRoute() {
        return bookingRepository.getBookingTrendsByRoute();
    }

    public List<TrendReportDto> analyzeBookingTrendsByAirline() {
        return bookingRepository.getBookingTrendsByAirline();
    }

    public BigDecimal calculateAverageBookingValue() {
        BigDecimal avg = bookingRepository.getAverageBookingValue();
        return avg != null ? avg : BigDecimal.ZERO;
    }

    public List<RateReportDto> getBookingCancellationRates() {
        List<Object[]> counts = bookingRepository.getBookingCountsByStatus();
        long total = 0;
        long cancelled = 0;
        
        for (Object[] row : counts) {
            BookingStatus status = (BookingStatus) row[0];
            long count = ((Number) row[1]).longValue();
            total += count;
            if (status == BookingStatus.CANCELLED || status == BookingStatus.REFUNDED) {
                cancelled += count;
            }
        }

        List<RateReportDto> rates = new ArrayList<>();
        double cancelRate = total > 0 ? (double) cancelled / total * 100 : 0;
        rates.add(new RateReportDto("Cancellation Rate", cancelRate));
        rates.add(new RateReportDto("Retention Rate", 100 - cancelRate));
        
        return rates;
    }

    public List<RateReportDto> getPaymentSuccessRates() {
        List<Object[]> counts = paymentTransactionRepository.getPaymentCountsByStatus();
        long total = 0;
        long success = 0;
        long failed = 0;

        for (Object[] row : counts) {
            String status = (String) row[0];
            long count = ((Number) row[1]).longValue();
            total += count;
            if ("SUCCESS".equals(status)) {
                success += count;
            } else if ("FAILED".equals(status)) {
                failed += count;
            }
        }

        List<RateReportDto> rates = new ArrayList<>();
        double successRate = total > 0 ? (double) success / total * 100 : 0;
        double failureRate = total > 0 ? (double) failed / total * 100 : 0;
        
        rates.add(new RateReportDto("Success Rate", successRate));
        rates.add(new RateReportDto("Failure Rate", failureRate));

        return rates;
    }

    public FlightOccupancyReportDto calculateFlightOccupancyRate(Long flightId) {
        Flight flight = flightRepository.findById(flightId).orElseThrow(() -> new RuntimeException("Flight not found"));
        Integer totalCapacity = flight.getAircraft().getTotalSeats();
        Integer bookedSeats = ticketRepository.countTicketsByFlightId(flightId);
        if (bookedSeats == null) bookedSeats = 0;
        return new FlightOccupancyReportDto(flightId, flight.getFlightNumber(), bookedSeats, totalCapacity);
    }

    public List<SeatUtilizationReportDto> calculateSeatUtilization(Long flightId) {
        Flight flight = flightRepository.findById(flightId).orElseThrow(() -> new RuntimeException("Flight not found"));
        List<Object[]> classCounts = ticketRepository.countTicketsByFlightIdAndClass(flightId);
        
        List<SeatUtilizationReportDto> reports = new ArrayList<>();
        
        int ecoCapacity = flight.getAircraft().getEconomySeats();
        int premiumEcoCapacity = flight.getAircraft().getPremiumEconomySeats();
        int businessCapacity = flight.getAircraft().getBusinessSeats();
        int firstCapacity = flight.getAircraft().getFirstClassSeats();
        
        for (Object[] row : classCounts) {
            String travelClass = String.valueOf(row[0]);
            Integer count = ((Number) row[1]).intValue();
            Integer capacity = 0;
            switch(travelClass) {
                case "ECONOMY": capacity = ecoCapacity; break;
                case "PREMIUM_ECONOMY": capacity = premiumEcoCapacity; break;
                case "BUSINESS": capacity = businessCapacity; break;
                case "FIRST_CLASS": capacity = firstCapacity; break;
            }
            reports.add(new SeatUtilizationReportDto(flightId, travelClass, count, capacity));
        }
        return reports;
    }

    public List<FlightRevenueReportDto> getRevenuePerFlight() {
        return bookingRepository.getFlightRevenue();
    }

    public List<AirlinePerformanceReportDto> compareAirlinePerformance() {
        return bookingRepository.getAirlinePerformance();
    }

    public List<PeakBookingPeriodDto> identifyPeakBookingPeriods() {
        return bookingRepository.getPeakBookingPeriodsByMonth();
    }

    public List<DemographicReportDto> analyzePassengerDemographics() {
        return passengerProfileRepository.getDemographicsByGender();
    }

    public List<PreferenceReportDto> analyzePassengerPreferences() {
        List<PreferenceReportDto> preferences = new ArrayList<>();
        preferences.addAll(passengerProfileRepository.getMealPreferences());
        preferences.addAll(passengerProfileRepository.getSeatPreferences());
        return preferences;
    }

    public List<RepeatCustomerReportDto> trackRepeatCustomers() {
        return bookingRepository.getRepeatCustomers();
    }

    public BigDecimal calculateCustomerLifetimeValue(Long userId) {
        BigDecimal cltv = bookingRepository.calculateLifetimeValue(userId);
        return cltv != null ? cltv : BigDecimal.ZERO;
    }
}
