package com.airline.booking.dto;

import java.math.BigDecimal;

public class SeatChangeQuoteDto {
    private Long ticketId;
    private Long oldSeatId;
    private Long newSeatId;
    private BigDecimal oldSeatPremium;
    private BigDecimal newSeatPremium;
    private BigDecimal fareDifference;
    private BigDecimal netPayable;
    private BigDecimal netRefundable;

    public SeatChangeQuoteDto() {}

    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
    public Long getOldSeatId() { return oldSeatId; }
    public void setOldSeatId(Long oldSeatId) { this.oldSeatId = oldSeatId; }
    public Long getNewSeatId() { return newSeatId; }
    public void setNewSeatId(Long newSeatId) { this.newSeatId = newSeatId; }
    public BigDecimal getOldSeatPremium() { return oldSeatPremium; }
    public void setOldSeatPremium(BigDecimal oldSeatPremium) { this.oldSeatPremium = oldSeatPremium; }
    public BigDecimal getNewSeatPremium() { return newSeatPremium; }
    public void setNewSeatPremium(BigDecimal newSeatPremium) { this.newSeatPremium = newSeatPremium; }
    public BigDecimal getFareDifference() { return fareDifference; }
    public void setFareDifference(BigDecimal fareDifference) { this.fareDifference = fareDifference; }
    public BigDecimal getNetPayable() { return netPayable; }
    public void setNetPayable(BigDecimal netPayable) { this.netPayable = netPayable; }
    public BigDecimal getNetRefundable() { return netRefundable; }
    public void setNetRefundable(BigDecimal netRefundable) { this.netRefundable = netRefundable; }
}
