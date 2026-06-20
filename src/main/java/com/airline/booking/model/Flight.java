package com.airline.booking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "flights")
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "flight_number", nullable = false, unique = true)
    private String flightNumber;

    @Column(name = "airline_code", nullable = false)
    private String airlineCode;

    @Column(name = "airline_name")
    private String airlineName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departure_airport_id", nullable = false)
    private Airport departureAirport;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arrival_airport_id", nullable = false)
    private Airport arrivalAirport;

    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @Column(name = "arrival_time", nullable = false)
    private LocalDateTime arrivalTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @Column(name = "base_price", nullable = false)
    private BigDecimal basePrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FlightStatus status = FlightStatus.SCHEDULED;

    @Column(name = "delay_minutes")
    private Integer delayMinutes = 0;

    @Column(name = "gate", length = 20)
    private String gate;

    @Column(name = "baggage_checkin_allowance")
    private Integer baggageCheckInAllowance = 1;

    @Column(name = "baggage_cabin_allowance")
    private Integer baggageCabinAllowance = 1;

    @Column(name = "cancellation_policy")
    private String cancellationPolicy = "Standard cancellation policy applies.";

    @Column(name = "modification_policy")
    private String modificationPolicy = "Standard modification policy applies.";

    @ElementCollection
    @CollectionTable(name = "flight_amenities", joinColumns = @JoinColumn(name = "flight_id"))
    @Column(name = "amenity")
    private List<String> amenities = new ArrayList<>();

    @Column(name = "available_economy_seats", nullable = false)
    private Integer availableEconomySeats;

    @Column(name = "available_premium_economy_seats", nullable = false)
    private Integer availablePremiumEconomySeats;

    @Column(name = "available_business_seats", nullable = false)
    private Integer availableBusinessSeats;

    @Column(name = "available_first_class_seats", nullable = false)
    private Integer availableFirstClassSeats;

    public Flight() {}

    public Flight(String flightNumber, String airlineCode, String airlineName, Airport departureAirport, Airport arrivalAirport, LocalDateTime departureTime, LocalDateTime arrivalTime, Aircraft aircraft, BigDecimal basePrice, Integer availableEconomySeats, Integer availablePremiumEconomySeats, Integer availableBusinessSeats, Integer availableFirstClassSeats) {
        this.flightNumber = flightNumber;
        this.airlineCode = airlineCode;
        this.airlineName = airlineName;
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.aircraft = aircraft;
        this.basePrice = basePrice;
        this.availableEconomySeats = availableEconomySeats;
        this.availablePremiumEconomySeats = availablePremiumEconomySeats;
        this.availableBusinessSeats = availableBusinessSeats;
        this.availableFirstClassSeats = availableFirstClassSeats;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public String getAirlineCode() { return airlineCode; }
    public void setAirlineCode(String airlineCode) { this.airlineCode = airlineCode; }
    public Airport getDepartureAirport() { return departureAirport; }
    public void setDepartureAirport(Airport departureAirport) { this.departureAirport = departureAirport; }
    public Airport getArrivalAirport() { return arrivalAirport; }
    public void setArrivalAirport(Airport arrivalAirport) { this.arrivalAirport = arrivalAirport; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }
    public Aircraft getAircraft() { return aircraft; }
    public void setAircraft(Aircraft aircraft) { this.aircraft = aircraft; }
    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public FlightStatus getStatus() { return status; }
    public void setStatus(FlightStatus status) { this.status = status; }
    public Integer getAvailableEconomySeats() { return availableEconomySeats; }
    public void setAvailableEconomySeats(Integer availableEconomySeats) { this.availableEconomySeats = availableEconomySeats; }
    public Integer getAvailablePremiumEconomySeats() { return availablePremiumEconomySeats; }
    public void setAvailablePremiumEconomySeats(Integer availablePremiumEconomySeats) { this.availablePremiumEconomySeats = availablePremiumEconomySeats; }
    public Integer getAvailableBusinessSeats() { return availableBusinessSeats; }
    public void setAvailableBusinessSeats(Integer availableBusinessSeats) { this.availableBusinessSeats = availableBusinessSeats; }
    public Integer getAvailableFirstClassSeats() { return availableFirstClassSeats; }
    public void setAvailableFirstClassSeats(Integer availableFirstClassSeats) { this.availableFirstClassSeats = availableFirstClassSeats; }
    public String getAirlineName() { return airlineName; }
    public void setAirlineName(String airlineName) { this.airlineName = airlineName; }
    public Integer getDelayMinutes() { return delayMinutes; }
    public void setDelayMinutes(Integer delayMinutes) {
        this.delayMinutes = delayMinutes;
    }
    public String getGate() { return gate; }
    public void setGate(String gate) { this.gate = gate; }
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
}
