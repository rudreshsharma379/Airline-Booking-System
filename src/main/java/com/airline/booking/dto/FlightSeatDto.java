package com.airline.booking.dto;

import com.airline.booking.model.TravelClass;
import com.airline.booking.model.SeatCategory;
import com.airline.booking.model.SeatStatus;
import java.math.BigDecimal;
import java.util.List;

public class FlightSeatDto {
    private Long id;
    private String seatNumber;
    private Integer rowNumber;
    private String seatColumn;
    private TravelClass seatClass;
    private SeatCategory category;
    private SeatStatus status;
    private Boolean isEmergencyExit;
    private Boolean isPremium;
    private BigDecimal premiumPrice;
    private List<String> amenities;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public Integer getRowNumber() { return rowNumber; }
    public void setRowNumber(Integer rowNumber) { this.rowNumber = rowNumber; }
    public String getSeatColumn() { return seatColumn; }
    public void setSeatColumn(String seatColumn) { this.seatColumn = seatColumn; }
    public TravelClass getSeatClass() { return seatClass; }
    public void setSeatClass(TravelClass seatClass) { this.seatClass = seatClass; }
    public SeatCategory getCategory() { return category; }
    public void setCategory(SeatCategory category) { this.category = category; }
    public SeatStatus getStatus() { return status; }
    public void setStatus(SeatStatus status) { this.status = status; }
    public Boolean getIsEmergencyExit() { return isEmergencyExit; }
    public void setIsEmergencyExit(Boolean emergencyExit) { isEmergencyExit = emergencyExit; }
    public Boolean getIsPremium() { return isPremium; }
    public void setIsPremium(Boolean premium) { isPremium = premium; }
    public BigDecimal getPremiumPrice() { return premiumPrice; }
    public void setPremiumPrice(BigDecimal premiumPrice) { this.premiumPrice = premiumPrice; }
    public List<String> getAmenities() { return amenities; }
    public void setAmenities(List<String> amenities) { this.amenities = amenities; }
}
