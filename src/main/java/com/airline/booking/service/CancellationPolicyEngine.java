package com.airline.booking.service;

import com.airline.booking.model.FareType;
import com.airline.booking.model.Ticket;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class CancellationPolicyEngine {

    public BigDecimal calculatePenalty(Ticket ticket) {
        BigDecimal baseFare = ticket.getBaseFare();
        BigDecimal seatPremium = ticket.getSeatPremium() != null ? ticket.getSeatPremium() : BigDecimal.ZERO;
        BigDecimal ticketValue = baseFare.add(seatPremium);

        if (ticket.getFareType() == FareType.NON_REFUNDABLE) {
            return ticketValue; // 100% penalty
        }

        if (ticket.getFareType() == FareType.FLEXIBLE) {
            return BigDecimal.ZERO; // 0% penalty
        }

        // FareType.STANDARD
        LocalDateTime departureTime = ticket.getFlight().getDepartureTime();
        long hoursUntilDeparture = ChronoUnit.HOURS.between(LocalDateTime.now(), departureTime);

        if (hoursUntilDeparture >= 24) {
            return BigDecimal.ZERO; // 0% penalty
        } else if (hoursUntilDeparture >= 2) {
            return ticketValue.multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP); // 50% penalty
        } else {
            // Under 2 hours usually shouldn't happen due to validation, but if it does, 100% penalty
            return ticketValue; 
        }
    }
}
