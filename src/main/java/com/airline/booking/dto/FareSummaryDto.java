package com.airline.booking.dto;

import java.math.BigDecimal;

public class FareSummaryDto {
    private BigDecimal baseFareTotal;
    private BigDecimal seatPremiumTotal;
    private BigDecimal subTotal;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private String promoCodeApplied;
    private BigDecimal finalPayableAmount;

    // Getters and Setters
    public BigDecimal getBaseFareTotal() { return baseFareTotal; }
    public void setBaseFareTotal(BigDecimal baseFareTotal) { this.baseFareTotal = baseFareTotal; }
    
    public BigDecimal getSeatPremiumTotal() { return seatPremiumTotal; }
    public void setSeatPremiumTotal(BigDecimal seatPremiumTotal) { this.seatPremiumTotal = seatPremiumTotal; }
    
    public BigDecimal getSubTotal() { return subTotal; }
    public void setSubTotal(BigDecimal subTotal) { this.subTotal = subTotal; }
    
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    
    public String getPromoCodeApplied() { return promoCodeApplied; }
    public void setPromoCodeApplied(String promoCodeApplied) { this.promoCodeApplied = promoCodeApplied; }
    
    public BigDecimal getFinalPayableAmount() { return finalPayableAmount; }
    public void setFinalPayableAmount(BigDecimal finalPayableAmount) { this.finalPayableAmount = finalPayableAmount; }
}
