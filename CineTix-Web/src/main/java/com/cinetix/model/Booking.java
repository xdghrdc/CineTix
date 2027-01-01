package com.cinetix.model;

import com.cinetix.exception.AppException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Booking implements Identifiable, Printable {
    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);

    private String bookingID;
    private Customer customer;
    private Schedule schedule;
    private List<Seat> seats;
    private Voucher voucher;
    private Payment payment;
    private BookingStatus status;
    private double subtotal;
    private double discount;
    private double total;
    private LocalDateTime createdAt;

    public Booking(String bookingID, Customer customer, Schedule schedule, List<Seat> seats) {
        this.bookingID = bookingID;
        this.customer = customer;
        this.schedule = schedule;
        this.seats = seats != null ? new ArrayList<>(seats) : new ArrayList<>();
        this.voucher = null;
        this.payment = null;
        this.status = BookingStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        recalculateTotals();
    }

    public Booking(String bookingID, Customer customer, Schedule schedule, List<Seat> seats,
                   Voucher voucher, BookingStatus status, LocalDateTime createdAt, double storedTotal) {
        this.bookingID = bookingID;
        this.customer = customer;
        this.schedule = schedule;
        this.seats = seats != null ? new ArrayList<>(seats) : new ArrayList<>();
        this.voucher = voucher;
        this.payment = null;
        this.status = status != null ? status : BookingStatus.PENDING;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        recalculateSubtotal();
        this.total = storedTotal;
        this.discount = Math.max(0.0, subtotal - storedTotal);
    }

    public Booking(String bookingID, Customer customer, Schedule schedule, List<Seat> seats,
                   Voucher voucher, BookingStatus status, double storedTotal, LocalDateTime createdAt) {
        this(bookingID, customer, schedule, seats, voucher, status, createdAt, storedTotal);
    }

    private void recalculateSubtotal() {
        subtotal = 0.0;
        if (schedule != null) {
            for (Seat seat : seats) {
                subtotal += schedule.priceFor(seat);
            }
        }
    }

    private void recalculateTotals() {
        recalculateSubtotal();
        if (voucher != null && voucher.isValidFor(subtotal)) {
            discount = voucher.calculateDiscount(subtotal);
        } else {
            discount = 0.0;
        }
        total = Math.max(0.0, subtotal - discount);
    }

    public void applyVoucher(Voucher v) {
        if (status != BookingStatus.PENDING) {
            throw new AppException(
                "Voucher hanya dapat digunakan pada booking berstatus PENDING.",
                "INVALID_BOOKING_STATUS"
            );
        }
        if (v == null || !v.isValidFor(subtotal)) {
            throw new AppException("Voucher tidak valid.", "INVALID_VOUCHER");
        }
        voucher = v;
        recalculateTotals();
    }

    public void markPaid(Payment payment) {
        requirePending();
        if (payment == null || !payment.isPaid()) {
            throw new AppException("Pembayaran belum berhasil.", "PAYMENT_FAILED");
        }
        this.payment = payment;
        this.status = BookingStatus.PAID;
    }

    public void markCancelled() {
        if (status == BookingStatus.CANCELLED) {
            throw new AppException("Booking sudah dibatalkan.", "BOOKING_ALREADY_CANCELLED");
        }
        status = BookingStatus.CANCELLED;

        if (schedule != null) {
            for (Seat seat : seats) {
                schedule.release(seat.getCode());
            }
        }
    }

    private void requirePending() {
        if (status != BookingStatus.PENDING) {
            throw new AppException("Booking sudah " + status + ".", "INVALID_BOOKING_STATUS");
        }
    }

    @Override
    public String getId() {
        return bookingID;
    }

    @Override
    public String toPrintableText() {
        return String.format(
            "Booking [%s] | Status: %s | Subtotal: Rp%.0f | Diskon: Rp%.0f | Total: Rp%.0f",
            bookingID, status, subtotal, discount, total
        );
    }

    public String getBookingID() { return bookingID; }
    public Customer getCustomer() { return customer; }
    public Schedule getSchedule() { return schedule; }
    public List<Seat> getSeats() { return Collections.unmodifiableList(seats); }

    public List<String> getSeatCodes() {
        List<String> codes = new ArrayList<>();
        for (Seat seat : seats) {
            codes.add(seat.getCode());
        }
        return codes;
    }

    public String getSeatCodesText() {
        return String.join(", ", getSeatCodes());
    }

    public Voucher getVoucher() { return voucher; }
    public Payment getPayment() { return payment; }
    public BookingStatus getStatus() { return status; }
    public double getSubtotal() { return subtotal; }
    public double getDiscount() { return discount; }
    public double getTotal() { return total; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public String getCreatedAtText() {
        return createdAt != null ? createdAt.format(DISPLAY_FMT) : "-";
    }

    public String getFilmTitle() {
        return (schedule != null && schedule.getFilm() != null) ? schedule.getFilm().getTitle() : "-";
    }

    public String getStudioName() {
        return (schedule != null && schedule.getStudio() != null) ? schedule.getStudio().getName() : "-";
    }
    
    public String getCinemaName() {
        return (schedule != null && schedule.getStudio() != null && schedule.getStudio().getCinemaName() != null)
                ? schedule.getStudio().getCinemaName() : "-";
    }

    public String getShowTimeText() {
        if (schedule == null || schedule.getShowTime() == null) {
            return "-";
        }
        LocalDateTime st = schedule.getShowTime();
        return st.format(DAY_FMT).toUpperCase(Locale.ENGLISH) + ", " + st.format(DISPLAY_FMT);
    }
}
