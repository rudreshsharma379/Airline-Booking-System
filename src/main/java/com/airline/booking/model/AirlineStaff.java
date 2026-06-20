package com.airline.booking.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("AIRLINE_STAFF")
public class AirlineStaff extends User {

    public AirlineStaff() {
        super();
        this.setRole(Role.ROLE_AIRLINE_STAFF);
    }

}
