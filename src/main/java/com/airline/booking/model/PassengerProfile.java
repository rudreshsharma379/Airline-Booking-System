package com.airline.booking.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "passenger_profiles")
public class PassengerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false)
    private String gender;

    @Column(name = "document_number")
    private String documentNumber;

    @Column(name = "frequent_flyer_number")
    private String frequentFlyerNumber;

    @Column(name = "meal_preference")
    private String mealPreference;

    @Column(name = "seat_preference")
    private String seatPreference;

    @Column(name = "document_expiry_date")
    private LocalDate documentExpiryDate;

    @Column(name = "is_adult", nullable = false)
    private Boolean isAdult = true;

    @Column(name = "special_assistance")
    private String specialAssistance;

    public PassengerProfile() {
    }

    public PassengerProfile(User user, String firstName, String lastName, LocalDate dateOfBirth, String gender, String documentNumber, String frequentFlyerNumber, String mealPreference, String seatPreference, String specialAssistance) {
        this.user = user;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.documentNumber = documentNumber;
        this.frequentFlyerNumber = frequentFlyerNumber;
        this.mealPreference = mealPreference;
        this.seatPreference = seatPreference;
        this.specialAssistance = specialAssistance;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public LocalDate getDocumentExpiryDate() {
        return documentExpiryDate;
    }

    public void setDocumentExpiryDate(LocalDate documentExpiryDate) {
        this.documentExpiryDate = documentExpiryDate;
    }

    public Boolean getIsAdult() {
        return isAdult;
    }

    public void setIsAdult(Boolean isAdult) {
        this.isAdult = isAdult;
    }

    public String getFrequentFlyerNumber() {
        return frequentFlyerNumber;
    }

    public void setFrequentFlyerNumber(String frequentFlyerNumber) {
        this.frequentFlyerNumber = frequentFlyerNumber;
    }

    public String getMealPreference() {
        return mealPreference;
    }

    public void setMealPreference(String mealPreference) {
        this.mealPreference = mealPreference;
    }

    public String getSeatPreference() {
        return seatPreference;
    }

    public void setSeatPreference(String seatPreference) {
        this.seatPreference = seatPreference;
    }

    public String getSpecialAssistance() {
        return specialAssistance;
    }

    public void setSpecialAssistance(String specialAssistance) {
        this.specialAssistance = specialAssistance;
    }
}
