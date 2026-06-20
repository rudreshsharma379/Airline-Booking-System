package com.airline.booking.dto;

import java.math.BigDecimal;

public class RepeatCustomerReportDto {
    private Long userId;
    private String userName;
    private String userEmail;
    private Long totalBookings;
    private BigDecimal lifetimeValue;

    public RepeatCustomerReportDto(Long userId, String userName, String userEmail, Long totalBookings, BigDecimal lifetimeValue) {
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
        this.totalBookings = totalBookings;
        this.lifetimeValue = lifetimeValue;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public Long getTotalBookings() { return totalBookings; }
    public void setTotalBookings(Long totalBookings) { this.totalBookings = totalBookings; }

    public BigDecimal getLifetimeValue() { return lifetimeValue; }
    public void setLifetimeValue(BigDecimal lifetimeValue) { this.lifetimeValue = lifetimeValue; }
}
