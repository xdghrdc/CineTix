package com.cinetix.service;

import com.cinetix.dao.PaymentDAO;
import com.cinetix.exception.AppException;
import com.cinetix.model.BookingPaymentInfo;
import com.cinetix.model.DashboardStats;
import com.cinetix.model.EWalletPayment;
import com.cinetix.model.Payment;
import com.cinetix.model.PaymentRecord;
import com.cinetix.model.QRISPayment;

import java.util.Optional;

/**
 * Service pendukung logika pembayaran web (relasi bookings 1:0..1 payments).
 * Nominal selalu mengacu pada bookings.total_price di database.
 */
public class PaymentService {
    private final PaymentDAO paymentDAO;

    public PaymentService() {
        this(new PaymentDAO());
    }

    public PaymentService(PaymentDAO paymentDAO) {
        this.paymentDAO = paymentDAO;
    }

    public BookingPaymentInfo getBookingForCustomer(String bookingId, String userId)
            throws AppException {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new AppException("ID booking wajib diisi.", "INVALID_BOOKING_ID");
        }
        BookingPaymentInfo info = paymentDAO.findBookingForPayment(bookingId.trim())
                .orElseThrow(() -> new AppException(
                        "Booking dengan ID " + bookingId + " tidak ditemukan.",
                        "BOOKING_NOT_FOUND"));
        if (userId == null || !userId.equals(info.getUserId())) {
            throw new AppException(
                    "Anda tidak memiliki akses ke booking tersebut.",
                    "FORBIDDEN_BOOKING");
        }
        return info;
    }

    public Payment payWithEWallet(String bookingId, String userId) throws AppException {
        validateBookingAndUser(bookingId, userId);
        return paymentDAO.processEWalletTransaction(bookingId.trim(), userId);
    }

    public Payment payWithQRIS(String bookingId, String userId, QRISPayment qrisPayment)
            throws AppException {
        validateBookingAndUser(bookingId, userId);
        return paymentDAO.processQRISTransaction(bookingId.trim(), userId, qrisPayment);
    }

    public Payment processPayment(String bookingId, String userId, Payment payment)
            throws AppException {
        if (payment == null) {
            throw new AppException("Metode pembayaran tidak boleh null.", "INVALID_PAYMENT");
        }
        if (payment instanceof EWalletPayment) {
            return payWithEWallet(bookingId, userId);
        }
        if (payment instanceof QRISPayment qrisPayment) {
            return payWithQRIS(bookingId, userId, qrisPayment);
        }
        throw new AppException("Metode pembayaran tidak didukung: " + payment.getMethodName(), "UNSUPPORTED_METHOD");
    }

    public QRISPayment createQRISPreview(String bookingId, double dbAmount) {
        QRISPayment qris = new QRISPayment(bookingId, dbAmount);
        qris.generateQRCode();
        return qris;
    }

    public Optional<PaymentRecord> findPaymentById(String paymentId) throws AppException {
        if (paymentId == null || paymentId.trim().isEmpty()) {
            return Optional.empty();
        }
        return paymentDAO.findPaymentById(paymentId.trim());
    }

    public Optional<PaymentRecord> findPaymentByBookingId(String bookingId) throws AppException {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return Optional.empty();
        }
        return paymentDAO.findPaymentByBookingId(bookingId.trim());
    }

    public DashboardStats getDashboardStats() throws AppException {
        return paymentDAO.getDashboardStats();
    }

    private void validateBookingAndUser(String bookingId, String userId) throws AppException {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new AppException("ID booking wajib diisi.", "INVALID_BOOKING_ID");
        }
        if (userId == null || userId.trim().isEmpty()) {
            throw new AppException("Customer belum terautentikasi.", "UNAUTHORIZED");
        }
    }
}
