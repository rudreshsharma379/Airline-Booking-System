package com.airline.booking.dto;

import java.math.BigDecimal;

public class ModificationQuoteDto {
    private Long oldFlightId;
    private Long newFlightId;
    private BigDecimal oldTotalFare;
    private BigDecimal newTotalFare;
    private BigDecimal modificationFee;
    private BigDecimal fareDifference;
    private BigDecimal netPayable;
    private BigDecimal netRefundable;

    public ModificationQuoteDto() {}

    // Getters and Setters
    public Long getOldFlightId() { return oldFlightId; }
    public void setOldFlightId(Long oldFlightId) { this.oldFlightId = oldFlightId; }
    public Long getNewFlightId() { return newFlightId; }
    public void setNewFlightId(Long newFlightId) { this.newFlightId = newFlightId; }
    public BigDecimal getOldTotalFare() { return oldTotalFare; }
    public void setOldTotalFare(BigDecimal oldTotalFare) { this.oldTotalFare = oldTotalFare; }
    public BigDecimal getNewTotalFare() { return newTotalFare; }
    public void setNewTotalFare(BigDecimal newTotalFare) { this.newTotalFare = newTotalFare; }
    public BigDecimal getModificationFee() { return modificationFee; }
    public void setModificationFee(BigDecimal modificationFee) { this.modificationFee = modificationFee; }
    public BigDecimal getFareDifference() { return fareDifference; }
    public void setFareDifference(BigDecimal fareDifference) { this.fareDifference = fareDifference; }
    public BigDecimal getNetPayable() { return netPayable; }
    public void setNetPayable(BigDecimal netPayable) { this.netPayable = netPayable; }
    public BigDecimal getNetRefundable() { return netRefundable; }
    public void setNetRefundable(BigDecimal netRefundable) { this.netRefundable = netRefundable; }
}
