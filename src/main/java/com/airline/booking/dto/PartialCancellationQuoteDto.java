package com.airline.booking.dto;

import java.math.BigDecimal;
import java.util.List;

public class PartialCancellationQuoteDto {
    private List<Long> ticketIds;
    private BigDecimal totalFareToCancel;
    private BigDecimal cancellationFee;
    private BigDecimal netRefundAmount;
    private boolean isEligible;
    private String ineligibilityReason;

    public PartialCancellationQuoteDto() {}

    public List<Long> getTicketIds() { return ticketIds; }
    public void setTicketIds(List<Long> ticketIds) { this.ticketIds = ticketIds; }
    public BigDecimal getTotalFareToCancel() { return totalFareToCancel; }
    public void setTotalFareToCancel(BigDecimal totalFareToCancel) { this.totalFareToCancel = totalFareToCancel; }
    public BigDecimal getCancellationFee() { return cancellationFee; }
    public void setCancellationFee(BigDecimal cancellationFee) { this.cancellationFee = cancellationFee; }
    public BigDecimal getNetRefundAmount() { return netRefundAmount; }
    public void setNetRefundAmount(BigDecimal netRefundAmount) { this.netRefundAmount = netRefundAmount; }
    public boolean isEligible() { return isEligible; }
    public void setEligible(boolean eligible) { isEligible = eligible; }
    public String getIneligibilityReason() { return ineligibilityReason; }
    public void setIneligibilityReason(String ineligibilityReason) { this.ineligibilityReason = ineligibilityReason; }
}
