package com.airline.booking.dto;

import com.airline.booking.model.TravelClass;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class FlightSearchCriteriaDto {
    private String source;
    private String destination;
    private LocalDate departureDate;
    
    // Core parameters
    private Integer adults = 1;
    private Integer children = 0;
    private Integer infants = 0;
    private TravelClass travelClass = TravelClass.ECONOMY;

    // Filters
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private LocalTime minDepartureTime;
    private LocalTime maxDepartureTime;
    private LocalTime minArrivalTime;
    private LocalTime maxArrivalTime;
    private Integer maxDurationMinutes;
    private String preferredAirline;
    private Integer maxStops = 0; // Default to non-stop for backward compatibility, maybe change to 2 later if user expects all flights
    
    // Sorting
    private FlightSortOption sortBy = FlightSortOption.PRICE_LOW_TO_HIGH;

    public FlightSearchCriteriaDto() {}

    // Getters and Setters
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public LocalDate getDepartureDate() { return departureDate; }
    public void setDepartureDate(LocalDate departureDate) { this.departureDate = departureDate; }
    public Integer getAdults() { return adults; }
    public void setAdults(Integer adults) { this.adults = adults; }
    public Integer getChildren() { return children; }
    public void setChildren(Integer children) { this.children = children; }
    public Integer getInfants() { return infants; }
    public void setInfants(Integer infants) { this.infants = infants; }
    public TravelClass getTravelClass() { return travelClass; }
    public void setTravelClass(TravelClass travelClass) { this.travelClass = travelClass; }
    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
    public LocalTime getMinDepartureTime() { return minDepartureTime; }
    public void setMinDepartureTime(LocalTime minDepartureTime) { this.minDepartureTime = minDepartureTime; }
    public LocalTime getMaxDepartureTime() { return maxDepartureTime; }
    public void setMaxDepartureTime(LocalTime maxDepartureTime) { this.maxDepartureTime = maxDepartureTime; }
    public LocalTime getMinArrivalTime() { return minArrivalTime; }
    public void setMinArrivalTime(LocalTime minArrivalTime) { this.minArrivalTime = minArrivalTime; }
    public LocalTime getMaxArrivalTime() { return maxArrivalTime; }
    public void setMaxArrivalTime(LocalTime maxArrivalTime) { this.maxArrivalTime = maxArrivalTime; }
    public Integer getMaxDurationMinutes() { return maxDurationMinutes; }
    public void setMaxDurationMinutes(Integer maxDurationMinutes) { this.maxDurationMinutes = maxDurationMinutes; }
    public String getPreferredAirline() { return preferredAirline; }
    public void setPreferredAirline(String preferredAirline) { this.preferredAirline = preferredAirline; }
    public Integer getMaxStops() { return maxStops; }
    public void setMaxStops(Integer maxStops) { this.maxStops = maxStops; }
    public FlightSortOption getSortBy() { return sortBy; }
    public void setSortBy(FlightSortOption sortBy) { this.sortBy = sortBy; }
}
