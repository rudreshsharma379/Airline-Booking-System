package com.airline.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class FlightDto {
    private Long id;
    private String flightNumber;
    private String airlineCode;
    private String departureAirportCode;
    private String departureAirportCity;
    private String arrivalAirportCode;
    private String arrivalAirportCity;
    private String departureTimezone;
    private String arrivalTimezone;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal basePrice;
    private String status;
    private String airlineName;
    private Integer delayMinutes;
    private Integer baggageCheckInAllowance;
    private Integer baggageCabinAllowance;
    private String cancellationPolicy;
    private String modificationPolicy;
    private List<String> amenities;
    private String aircraftModel;
    private Integer availableEconomySeats;
    private Integer availablePremiumEconomySeats;
    private Integer availableBusinessSeats;
    private Integer availableFirstClassSeats;

    public FlightDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public String getAirlineCode() { return airlineCode; }
    public void setAirlineCode(String airlineCode) { this.airlineCode = airlineCode; }
    public String getDepartureAirportCode() { return departureAirportCode; }
    public void setDepartureAirportCode(String departureAirportCode) { this.departureAirportCode = departureAirportCode; }
    public String getDepartureAirportCity() { return departureAirportCity; }
    public void setDepartureAirportCity(String departureAirportCity) { this.departureAirportCity = departureAirportCity; }
    public String getArrivalAirportCode() { return arrivalAirportCode; }
    public void setArrivalAirportCode(String arrivalAirportCode) { this.arrivalAirportCode = arrivalAirportCode; }
    public String getArrivalAirportCity() { return arrivalAirportCity; }
    public void setArrivalAirportCity(String arrivalAirportCity) { this.arrivalAirportCity = arrivalAirportCity; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }
    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDepartureTimezone() { return departureTimezone; }
    public void setDepartureTimezone(String departureTimezone) { this.departureTimezone = departureTimezone; }
    public String getArrivalTimezone() { return arrivalTimezone; }
    public void setArrivalTimezone(String arrivalTimezone) { this.arrivalTimezone = arrivalTimezone; }
    public String getAirlineName() { return airlineName; }
    public void setAirlineName(String airlineName) { this.airlineName = airlineName; }
    public Integer getDelayMinutes() { return delayMinutes; }
    public void setDelayMinutes(Integer delayMinutes) { this.delayMinutes = delayMinutes; }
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
    public String getAircraftModel() { return aircraftModel; }
    public void setAircraftModel(String aircraftModel) { this.aircraftModel = aircraftModel; }
    public Integer getAvailableEconomySeats() { return availableEconomySeats; }
    public void setAvailableEconomySeats(Integer availableEconomySeats) { this.availableEconomySeats = availableEconomySeats; }
    public Integer getAvailablePremiumEconomySeats() { return availablePremiumEconomySeats; }
    public void setAvailablePremiumEconomySeats(Integer availablePremiumEconomySeats) { this.availablePremiumEconomySeats = availablePremiumEconomySeats; }
    public Integer getAvailableBusinessSeats() { return availableBusinessSeats; }
    public void setAvailableBusinessSeats(Integer availableBusinessSeats) { this.availableBusinessSeats = availableBusinessSeats; }
    public Integer getAvailableFirstClassSeats() { return availableFirstClassSeats; }
    public void setAvailableFirstClassSeats(Integer availableFirstClassSeats) { this.availableFirstClassSeats = availableFirstClassSeats; }
}
