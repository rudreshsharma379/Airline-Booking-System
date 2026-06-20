package com.airline.booking.dto;

import com.airline.booking.model.Booking;
import com.airline.booking.model.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BookingDto {
    private Long id;
    private String bookingReference;
    private LocalDateTime bookingDate;
    private BookingStatus status;
    private BigDecimal totalAmount;

    public BookingDto(Booking booking) {
        this.id = booking.getId();
        this.bookingReference = booking.getBookingReference();
        this.bookingDate = booking.getBookingDate();
        this.status = booking.getStatus();
        this.totalAmount = booking.getTotalAmount();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public void setBookingReference(String bookingReference) {
        this.bookingReference = bookingReference;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
