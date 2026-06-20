package com.airline.booking.dto;

import java.math.BigDecimal;

public class FareBreakdownDto {
    private BigDecimal baseFare;
    private BigDecimal taxes;
    private BigDecimal fees;
    private BigDecimal totalFare;

    public FareBreakdownDto() {}

    public FareBreakdownDto(BigDecimal baseFare, BigDecimal taxes, BigDecimal fees, BigDecimal totalFare) {
        this.baseFare = baseFare;
        this.taxes = taxes;
        this.fees = fees;
        this.totalFare = totalFare;
    }

    public BigDecimal getBaseFare() { return baseFare; }
    public void setBaseFare(BigDecimal baseFare) { this.baseFare = baseFare; }
    public BigDecimal getTaxes() { return taxes; }
    public void setTaxes(BigDecimal taxes) { this.taxes = taxes; }
    public BigDecimal getFees() { return fees; }
    public void setFees(BigDecimal fees) { this.fees = fees; }
    public BigDecimal getTotalFare() { return totalFare; }
    public void setTotalFare(BigDecimal totalFare) { this.totalFare = totalFare; }
}
