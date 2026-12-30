package com.cinetix.model;

import java.time.LocalDateTime;

/**
 * Implementasi pembayaran QRIS (simulasi, bukan integrasi payment gateway nyata).
 * Batas waktu kedaluwarsa default adalah 15 menit sejak objek/QR dibuat.
 */
public class QRISPayment extends Payment {
    public static final long DEFAULT_EXPIRY_MINUTES = 15L;

    private String qrCode;
    private final LocalDateTime createdAt;
    private final long expiryMinutes;
    private boolean confirmed;

    public QRISPayment(String bookingId, double amount) {
        this(bookingId, amount, LocalDateTime.now(), DEFAULT_EXPIRY_MINUTES);
    }

    /**
     * Constructor tambahan untuk pengujian batas waktu kedaluwarsa secara deterministik.
     */
    public QRISPayment(String bookingId, double amount, LocalDateTime createdAt, long expiryMinutes) {
        super(bookingId, amount);
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.expiryMinutes = expiryMinutes > 0 ? expiryMinutes : DEFAULT_EXPIRY_MINUTES;
        this.confirmed = false;
    }

    /**
     * Menghasilkan payload kode QRIS simulasi.
     */
    public String generateQRCode() {
        if (this.qrCode == null || this.qrCode.isEmpty()) {
            this.qrCode = "QRIS-SIM|" + id + "|" + bookingId + "|" + Math.round(amount);
        }
        return this.qrCode;
    }

    /**
     * Menandai bahwa customer telah mengonfirmasi pembayaran simulasi QRIS.
     */
    public void confirmPayment() {
        generateQRCode();
        this.confirmed = true;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    @Override
    public boolean pay() {
        // Hindari memanggil pay() dua kali pada objek yang sama
        if (isAlreadyProcessed()) {
            return false;
        }
        generateQRCode();
        if (amount <= 0 || isExpired() || !confirmed) {
            markFailed();
            return false;
        }
        markSuccess();
        return true;
    }

    @Override
    public String getMethodName() {
        return Payment.METHOD_QRIS;
    }

    public String getQRCode() {
        return qrCode;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(createdAt.plusMinutes(expiryMinutes));
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public long getExpiryMinutes() {
        return expiryMinutes;
    }
}
