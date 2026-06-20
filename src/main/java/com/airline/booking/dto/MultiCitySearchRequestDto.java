package com.airline.booking.dto;

import com.airline.booking.model.TravelClass;
import java.util.List;

public class MultiCitySearchRequestDto {
    private List<FlightLegRequestDto> legs;
    private Integer adults = 1;
    private Integer children = 0;
    private Integer infants = 0;
    private TravelClass travelClass = TravelClass.ECONOMY;

    public MultiCitySearchRequestDto() {}

    public List<FlightLegRequestDto> getLegs() {
        return legs;
    }

    public void setLegs(List<FlightLegRequestDto> legs) {
        this.legs = legs;
    }

    public Integer getAdults() {
        return adults;
    }

    public void setAdults(Integer adults) {
        this.adults = adults;
    }

    public Integer getChildren() {
        return children;
    }

    public void setChildren(Integer children) {
        this.children = children;
    }

    public Integer getInfants() {
        return infants;
    }

    public void setInfants(Integer infants) {
        this.infants = infants;
    }

    public TravelClass getTravelClass() {
        return travelClass;
    }

    public void setTravelClass(TravelClass travelClass) {
        this.travelClass = travelClass;
    }
}
