package com.airline.booking.dto;

import java.time.LocalDate;

public class DailyBookingReportDto {
    private LocalDate date;
    private Long totalBookings;

    public DailyBookingReportDto(LocalDate date, Long totalBookings) {
        this.date = date;
        this.totalBookings = totalBookings;
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public Long getTotalBookings() { return totalBookings; }
    public void setTotalBookings(Long totalBookings) { this.totalBookings = totalBookings; }
}
