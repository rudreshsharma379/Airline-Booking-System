package com.airline.booking.service;

import com.airline.booking.dto.FareSummaryDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.Ticket;
import com.airline.booking.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class FareCalculationService {

    private final BookingRepository bookingRepository;

    public FareCalculationService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public FareSummaryDto calculateFareSummary(Long bookingId, String promoCode) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        BigDecimal baseFareTotal = BigDecimal.ZERO;
        BigDecimal seatPremiumTotal = BigDecimal.ZERO;

        for (Ticket ticket : booking.getTickets()) {
            baseFareTotal = baseFareTotal.add(ticket.getBaseFare());
            seatPremiumTotal = seatPremiumTotal.add(ticket.getSeatPremium());
        }

        BigDecimal subTotal = baseFareTotal.add(seatPremiumTotal);
        BigDecimal discountAmount = BigDecimal.ZERO;
        String appliedPromo = null;

        // Mock Promo Logic
        if ("SAVE20".equalsIgnoreCase(promoCode)) {
            // 20% discount on subtotal
            discountAmount = subTotal.multiply(new BigDecimal("0.20")).setScale(2, RoundingMode.HALF_UP);
            appliedPromo = "SAVE20";
        }

        BigDecimal discountedSubTotal = subTotal.subtract(discountAmount);
        
        // 18% GST Tax
        BigDecimal taxAmount = discountedSubTotal.multiply(new BigDecimal("0.18")).setScale(2, RoundingMode.HALF_UP);
        
        BigDecimal finalPayableAmount = discountedSubTotal.add(taxAmount);

        FareSummaryDto dto = new FareSummaryDto();
        dto.setBaseFareTotal(baseFareTotal);
        dto.setSeatPremiumTotal(seatPremiumTotal);
        dto.setSubTotal(subTotal);
        dto.setDiscountAmount(discountAmount);
        dto.setPromoCodeApplied(appliedPromo);
        dto.setTaxAmount(taxAmount);
        dto.setFinalPayableAmount(finalPayableAmount);

        return dto;
    }
}
