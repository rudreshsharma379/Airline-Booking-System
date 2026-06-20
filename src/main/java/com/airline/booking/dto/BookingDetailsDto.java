package com.airline.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class BookingDetailsDto {
    private String bookingReference;
    private LocalDateTime bookingDate;
    private LocalDateTime expiryTime;
    private String status;
    private BigDecimal totalAmount;
    private String contactEmail;
    private String contactPhone;

    private List<FlightSummaryDto> flights;
    private List<TicketDetailsDto> tickets;

    // Getters and Setters
    public String getBookingReference() { return bookingReference; }
    public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }
    public LocalDateTime getExpiryTime() { return expiryTime; }
    public void setExpiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public List<FlightSummaryDto> getFlights() { return flights; }
    public void setFlights(List<FlightSummaryDto> flights) { this.flights = flights; }
    public List<TicketDetailsDto> getTickets() { return tickets; }
    public void setTickets(List<TicketDetailsDto> tickets) { this.tickets = tickets; }
}
