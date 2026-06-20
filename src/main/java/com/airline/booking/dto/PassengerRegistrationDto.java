package com.airline.booking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class PassengerRegistrationDto {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Phone number is required")
    private String phone;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Passport or ID is required")
    private String passportId;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    // Constructors
    public PassengerRegistrationDto() {}

    public PassengerRegistrationDto(String name, String email, String phone, LocalDate dateOfBirth, String passportId, String password) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.passportId = passportId;
        this.password = password;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPassportId() {
        return passportId;
    }

    public void setPassportId(String passportId) {
        this.passportId = passportId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Builder Pattern
    public static PassengerRegistrationDtoBuilder builder() {
        return new PassengerRegistrationDtoBuilder();
    }

    public static class PassengerRegistrationDtoBuilder {
        private String name;
        private String email;
        private String phone;
        private LocalDate dateOfBirth;
        private String passportId;
        private String password;

        public PassengerRegistrationDtoBuilder name(String name) {
            this.name = name;
            return this;
        }

        public PassengerRegistrationDtoBuilder email(String email) {
            this.email = email;
            return this;
        }

        public PassengerRegistrationDtoBuilder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public PassengerRegistrationDtoBuilder dateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }

        public PassengerRegistrationDtoBuilder passportId(String passportId) {
            this.passportId = passportId;
            return this;
        }

        public PassengerRegistrationDtoBuilder password(String password) {
            this.password = password;
            return this;
        }

        public PassengerRegistrationDto build() {
            return new PassengerRegistrationDto(name, email, phone, dateOfBirth, passportId, password);
        }
    }
}
