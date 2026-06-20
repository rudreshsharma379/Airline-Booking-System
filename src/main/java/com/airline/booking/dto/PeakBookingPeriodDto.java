package com.airline.booking.dto;

public class PeakBookingPeriodDto {
    private String period; // e.g. "2023-10", or "Morning", "Evening" depending on group by
    private Long bookingCount;

    public PeakBookingPeriodDto(String period, Long bookingCount) {
        this.period = period;
        this.bookingCount = bookingCount;
    }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public Long getBookingCount() { return bookingCount; }
    public void setBookingCount(Long bookingCount) { this.bookingCount = bookingCount; }
}
