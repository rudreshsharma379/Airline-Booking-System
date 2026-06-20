package com.airline.booking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "passenger_profile_id", nullable = false)
    private PassengerProfile passengerProfile;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_seat_id")
    private FlightSeat flightSeat;

    @Column(name = "ticket_number", unique = true)
    private String ticketNumber;

    @Column(name = "base_fare", nullable = false)
    private BigDecimal baseFare = BigDecimal.ZERO;

    @Column(name = "seat_premium", nullable = false)
    private BigDecimal seatPremium = BigDecimal.ZERO;

    @Column(name = "check_in_status", nullable = false)
    private String checkInStatus = "PENDING";

    @Column(name = "status", nullable = false)
    private String status = "ACTIVE";

    @Enumerated(EnumType.STRING)
    @Column(name = "fare_type", nullable = false)
    private FareType fareType = FareType.STANDARD;

    public Ticket() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public Flight getFlight() { return flight; }
    public void setFlight(Flight flight) { this.flight = flight; }
    public PassengerProfile getPassengerProfile() { return passengerProfile; }
    public void setPassengerProfile(PassengerProfile passengerProfile) { this.passengerProfile = passengerProfile; }
    public FlightSeat getFlightSeat() { return flightSeat; }
    public void setFlightSeat(FlightSeat flightSeat) { this.flightSeat = flightSeat; }
    public String getTicketNumber() { return ticketNumber; }
    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }
    public BigDecimal getBaseFare() { return baseFare; }
    public void setBaseFare(BigDecimal baseFare) { this.baseFare = baseFare; }
    public BigDecimal getSeatPremium() { return seatPremium; }
    public void setSeatPremium(BigDecimal seatPremium) { this.seatPremium = seatPremium; }
    public String getCheckInStatus() { return checkInStatus; }
    public void setCheckInStatus(String checkInStatus) { this.checkInStatus = checkInStatus; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public FareType getFareType() { return fareType; }
    public void setFareType(FareType fareType) { this.fareType = fareType; }
}
