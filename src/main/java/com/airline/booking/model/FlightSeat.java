package com.airline.booking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "flight_seats", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"flight_id", "seat_number"})
})
public class FlightSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Column(name = "seat_number", nullable = false)
    private String seatNumber;

    @Column(name = "row_number", nullable = false)
    private Integer rowNumber;

    @Column(name = "seat_column", nullable = false)
    private String seatColumn;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_class", nullable = false)
    private TravelClass seatClass;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status = SeatStatus.AVAILABLE;

    @Column(name = "is_emergency_exit", nullable = false)
    private Boolean isEmergencyExit = false;

    @Column(name = "is_premium", nullable = false)
    private Boolean isPremium = false;

    @Column(name = "premium_price")
    private BigDecimal premiumPrice = BigDecimal.ZERO;

    @ElementCollection
    @CollectionTable(name = "flight_seat_amenities", joinColumns = @JoinColumn(name = "flight_seat_id"))
    @Column(name = "amenity")
    private List<String> amenities = new ArrayList<>();

    public FlightSeat() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Flight getFlight() { return flight; }
    public void setFlight(Flight flight) { this.flight = flight; }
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
