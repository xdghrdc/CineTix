package com.cinetix.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Abstract class Payment ter-mapping ke tabel payments sesuai JSON ERD:
 * id (PK), booking_id (UNIQUE), method, amount, payment_date, status.
 */
public abstract class Payment implements Payable, Identifiable {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    public static final String METHOD_EWALLET = "EWALLET";
    public static final String METHOD_QRIS = "QRIS";

    protected String id;
    protected String bookingId;
    protected double amount;
    protected String status;
    protected LocalDateTime paymentDate;

    public Payment(String bookingId, double amount) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new IllegalArgumentException("bookingId tidak boleh kosong.");
        }
        if (amount < 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException("Nominal pembayaran tidak valid.");
        }
        this.id = generatePaymentId();
        this.bookingId = bookingId.trim();
        this.amount = amount;
        this.status = STATUS_PENDING;
        this.paymentDate = LocalDateTime.now();
    }

    private String generatePaymentId() {
        return "PAY-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    @Override
    public abstract boolean pay();

    public abstract String getMethodName();

    protected void markSuccess() {
        this.status = STATUS_SUCCESS;
        this.paymentDate = LocalDateTime.now();
    }

    protected void markFailed() {
        this.status = STATUS_FAILED;
        this.paymentDate = LocalDateTime.now();
    }

    protected boolean isAlreadyProcessed() {
        return STATUS_SUCCESS.equals(status) || STATUS_FAILED.equals(status);
    }

    public boolean isPaid() {
        return STATUS_SUCCESS.equals(status);
    }

    @Override
    public String getId() {
        return id;
    }

    public String getPaymentID() {
        return id;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getBookingID() {
        return bookingId;
    }

    @Override
    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public LocalDateTime getPaidAt() {
        return paymentDate;
    }

    @Override
    public String toString() {
        return "Payment{"
                + "id='" + id + '\''
                + ", bookingId='" + bookingId + '\''
                + ", method='" + getMethodName() + '\''
                + ", amount=" + amount
                + ", status='" + status + '\''
                + ", paymentDate=" + paymentDate
                + '}';
    }
}
