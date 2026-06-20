package com.airline.booking.model;

import jakarta.persistence.*;

@Entity
@Table(name = "aircrafts")
public class Aircraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration_number", nullable = false, unique = true)
    private String registrationNumber;

    @Column(nullable = false)
    private String model;

    @Column(name = "economy_seats", nullable = false)
    private int economySeats;

    @Column(name = "premium_economy_seats", nullable = false)
    private int premiumEconomySeats;

    @Column(name = "business_seats", nullable = false)
    private int businessSeats;

    @Column(name = "first_class_seats", nullable = false)
    private int firstClassSeats;

    public Aircraft() {}

    public Aircraft(String registrationNumber, String model, int economySeats, int premiumEconomySeats, int businessSeats, int firstClassSeats) {
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.economySeats = economySeats;
        this.premiumEconomySeats = premiumEconomySeats;
        this.businessSeats = businessSeats;
        this.firstClassSeats = firstClassSeats;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getEconomySeats() { return economySeats; }
    public void setEconomySeats(int economySeats) { this.economySeats = economySeats; }
    public int getPremiumEconomySeats() { return premiumEconomySeats; }
    public void setPremiumEconomySeats(int premiumEconomySeats) { this.premiumEconomySeats = premiumEconomySeats; }
    public int getBusinessSeats() { return businessSeats; }
    public void setBusinessSeats(int businessSeats) { this.businessSeats = businessSeats; }
    public int getFirstClassSeats() { return firstClassSeats; }
    public void setFirstClassSeats(int firstClassSeats) { this.firstClassSeats = firstClassSeats; }

    public int getTotalSeats() {
        return economySeats + premiumEconomySeats + businessSeats + firstClassSeats;
    }
}
