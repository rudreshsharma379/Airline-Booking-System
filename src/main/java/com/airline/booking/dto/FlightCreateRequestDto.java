package com.airline.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class FlightCreateRequestDto {

    private String flightNumber;
    private String airlineCode;
    private String airlineName;
    private Long departureAirportId;
    private Long arrivalAirportId;
    private Long aircraftId;
    private BigDecimal basePrice;
    private Integer baggageCheckInAllowance;
    private Integer baggageCabinAllowance;
    private String cancellationPolicy;
    private String modificationPolicy;
    private List<String> amenities;

    private ScheduleConfig schedule;
    private ClassPricingConfig pricing;

    public FlightCreateRequestDto() {}

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public String getAirlineCode() { return airlineCode; }
    public void setAirlineCode(String airlineCode) { this.airlineCode = airlineCode; }
    public String getAirlineName() { return airlineName; }
    public void setAirlineName(String airlineName) { this.airlineName = airlineName; }
    public Long getDepartureAirportId() { return departureAirportId; }
    public void setDepartureAirportId(Long departureAirportId) { this.departureAirportId = departureAirportId; }
    public Long getArrivalAirportId() { return arrivalAirportId; }
    public void setArrivalAirportId(Long arrivalAirportId) { this.arrivalAirportId = arrivalAirportId; }
    public Long getAircraftId() { return aircraftId; }
    public void setAircraftId(Long aircraftId) { this.aircraftId = aircraftId; }
    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public Integer getBaggageCheckInAllowance() { return baggageCheckInAllowance; }
    public void setBaggageCheckInAllowance(Integer baggageCheckInAllowance) { this.baggageCheckInAllowance = baggageCheckInAllowance; }
    public Integer getBaggageCabinAllowance() { return baggageCabinAllowance; }
    public void setBaggageCabinAllowance(Integer baggageCabinAllowance) { this.baggageCabinAllowance = baggageCabinAllowance; }
    public String getCancellationPolicy() { return cancellationPolicy; }
    public void setCancellationPolicy(String cancellationPolicy) { this.cancellationPolicy = cancellationPolicy; }
    public String getModificationPolicy() { return modificationPolicy; }
    public void setModificationPolicy(String modificationPolicy) { this.modificationPolicy = modificationPolicy; }
    public List<String> getAmenities() { return amenities; }
    public void setAmenities(List<String> amenities) { this.amenities = amenities; }
    public ScheduleConfig getSchedule() { return schedule; }
    public void setSchedule(ScheduleConfig schedule) { this.schedule = schedule; }
    public ClassPricingConfig getPricing() { return pricing; }
    public void setPricing(ClassPricingConfig pricing) { this.pricing = pricing; }

    public static class ScheduleConfig {
        private String scheduleType; // ONCE, DAILY, WEEKLY
        private LocalDateTime departureTime;
        private LocalDateTime arrivalTime;
        private LocalDateTime endDate;

        public String getScheduleType() { return scheduleType; }
        public void setScheduleType(String scheduleType) { this.scheduleType = scheduleType; }
        public LocalDateTime getDepartureTime() { return departureTime; }
        public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
        public LocalDateTime getArrivalTime() { return arrivalTime; }
        public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }
        public LocalDateTime getEndDate() { return endDate; }
        public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
    }

    public static class ClassPricingConfig {
        private BigDecimal premiumEconomyPremium = BigDecimal.ZERO;
        private BigDecimal businessPremium = BigDecimal.ZERO;
        private BigDecimal firstClassPremium = BigDecimal.ZERO;

        public BigDecimal getPremiumEconomyPremium() { return premiumEconomyPremium; }
        public void setPremiumEconomyPremium(BigDecimal premiumEconomyPremium) { this.premiumEconomyPremium = premiumEconomyPremium; }
        public BigDecimal getBusinessPremium() { return businessPremium; }
        public void setBusinessPremium(BigDecimal businessPremium) { this.businessPremium = businessPremium; }
        public BigDecimal getFirstClassPremium() { return firstClassPremium; }
        public void setFirstClassPremium(BigDecimal firstClassPremium) { this.firstClassPremium = firstClassPremium; }
    }
}
