package com.airline.booking.dto;

import java.time.LocalDate;
import java.math.BigDecimal;

public class RevenueReportDto {
    private LocalDate date;
    private BigDecimal revenue;

    public RevenueReportDto(LocalDate date, BigDecimal revenue) {
        this.date = date;
        this.revenue = revenue;
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public BigDecimal getRevenue() { return revenue; }
    public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
}
