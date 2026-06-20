package com.airline.booking.dto;

import com.airline.booking.model.Flight;
import java.util.List;

public class FlightSearchResponseDto {
    private List<Flight> outboundFlights;
    private List<Flight> returnFlights;

    public FlightSearchResponseDto(List<Flight> outboundFlights, List<Flight> returnFlights) {
        this.outboundFlights = outboundFlights;
        this.returnFlights = returnFlights;
    }

    public List<Flight> getOutboundFlights() {
        return outboundFlights;
    }

    public void setOutboundFlights(List<Flight> outboundFlights) {
        this.outboundFlights = outboundFlights;
    }

    public List<Flight> getReturnFlights() {
        return returnFlights;
    }

    public void setReturnFlights(List<Flight> returnFlights) {
        this.returnFlights = returnFlights;
    }
}
