package com.airline.booking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "refund_transactions")
public class RefundTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long bookingId;

    @Column(nullable = false)
    private String originalPaymentTransactionId;

    @Column(unique = true)
    private String refundGatewayTxnId;

    @Column(nullable = false)
    private BigDecimal totalFare;

    @Column(nullable = false)
    private BigDecimal cancellationFee;

    @Column(nullable = false)
    private BigDecimal netRefundAmount;

    @Column(nullable = false)
    private String status; // INITIATED, COMPLETED, FAILED

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public RefundTransaction() {
        this.timestamp = LocalDateTime.now();
    }

    public RefundTransaction(Long bookingId, String originalPaymentTransactionId, String refundGatewayTxnId, BigDecimal totalFare, BigDecimal cancellationFee, BigDecimal netRefundAmount, String status) {
        this.bookingId = bookingId;
        this.originalPaymentTransactionId = originalPaymentTransactionId;
        this.refundGatewayTxnId = refundGatewayTxnId;
        this.totalFare = totalFare;
        this.cancellationFee = cancellationFee;
        this.netRefundAmount = netRefundAmount;
        this.status = status;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public String getOriginalPaymentTransactionId() { return originalPaymentTransactionId; }
    public void setOriginalPaymentTransactionId(String originalPaymentTransactionId) { this.originalPaymentTransactionId = originalPaymentTransactionId; }
    public String getRefundGatewayTxnId() { return refundGatewayTxnId; }
    public void setRefundGatewayTxnId(String refundGatewayTxnId) { this.refundGatewayTxnId = refundGatewayTxnId; }
    public BigDecimal getTotalFare() { return totalFare; }
    public void setTotalFare(BigDecimal totalFare) { this.totalFare = totalFare; }
    public BigDecimal getCancellationFee() { return cancellationFee; }
    public void setCancellationFee(BigDecimal cancellationFee) { this.cancellationFee = cancellationFee; }
    public BigDecimal getNetRefundAmount() { return netRefundAmount; }
    public void setNetRefundAmount(BigDecimal netRefundAmount) { this.netRefundAmount = netRefundAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
