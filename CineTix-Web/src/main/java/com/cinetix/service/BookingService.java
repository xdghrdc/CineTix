package com.cinetix.service;

import com.cinetix.exception.AppException;
import com.cinetix.model.Booking;
import com.cinetix.model.BookingStatus;
import com.cinetix.model.Customer;
import com.cinetix.model.ETicket;
import com.cinetix.model.EWalletPayment;
import com.cinetix.model.Payment;
import com.cinetix.model.Schedule;
import com.cinetix.model.Seat;
import com.cinetix.model.Voucher;
import com.cinetix.repository.BookingDAO;
import com.cinetix.repository.VoucherDAO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class BookingService {
    private final BookingDAO bookingRepo;
    private final VoucherDAO voucherRepo;
    private final ScheduleService scheduleService;
    private static final long MIN_CANCEL_HOURS_BEFORE_SHOW = 2;
    private int counter = 1;

    public BookingService(BookingDAO bookingRepo, VoucherDAO voucherRepo, ScheduleService scheduleService) {
        this.bookingRepo = bookingRepo;
        this.voucherRepo = voucherRepo;
        this.scheduleService = scheduleService;
    }

    public Booking createBooking(Customer customer, Schedule schedule, List<Seat> seats) {
        if (customer == null) {
            throw new AppException("Login terlebih dahulu.", "UNAUTHORIZED");
        }
        if (schedule == null) {
            throw new AppException("Jadwal tayang tidak ditemukan.", "SCHEDULE_NOT_FOUND");
        }
        if (seats == null || seats.isEmpty()) {
            throw new AppException("Pilih minimal 1 kursi untuk melanjutkan.", "EMPTY_SEATS");
        }

        List<Seat> reserved = new ArrayList<>();
        try {
            for (Seat seat : seats) {
                scheduleService.bookSeat(schedule, seat);
                reserved.add(seat);
            }
            Booking booking = new Booking(generateBookingCode(), customer, schedule, seats);
            bookingRepo.save(booking);
            return booking;
        } catch (RuntimeException e) {
            for (Seat seat : reserved) {
                schedule.release(seat.getCode());
            }
            throw e;
        }
    }

    public void applyVoucher(Booking booking, String voucherCode) {
        if (booking == null) {
            throw new AppException("Booking tidak ditemukan.", "BOOKING_NOT_FOUND");
        }
        if (voucherCode == null || voucherCode.trim().isEmpty()) {
            throw new AppException("Masukkan kode voucher terlebih dahulu.", "EMPTY_VOUCHER");
        }
        Optional<Voucher> voucherOpt = voucherRepo.findById(voucherCode.trim().toUpperCase());
        if (!voucherOpt.isPresent()) {
            throw new AppException("Kode voucher '" + voucherCode + "' tidak ditemukan.", "VOUCHER_NOT_FOUND");
        }
        Voucher voucher = voucherOpt.get();
        if (!voucher.isActive()) {
            throw new AppException("Voucher '" + voucher.getId() + "' sudah tidak aktif.", "VOUCHER_INACTIVE");
        }
        if (!voucher.isValidFor(booking.getSubtotal())) {
            throw new AppException(
                    String.format("Minimal belanja untuk voucher %s adalah Rp%,.0f.",
                            voucher.getId(), voucher.getMinSpend()),
                    "VOUCHER_MIN_SPEND"
            );
        }
        booking.applyVoucher(voucher);
        bookingRepo.save(booking);
    }

    public boolean pay(Booking booking, Payment payment) {
        if (booking == null || payment == null) {
            throw new AppException("Data booking atau pembayaran tidak valid.", "INVALID_PAYMENT");
        }
        if (booking.getStatus() == BookingStatus.PAID) {
            return true;
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new AppException("Booking sudah dibatalkan.", "BOOKING_CANCELLED");
        }

        boolean success = payment.pay();
        if (success) {
            booking.markPaid(payment);
            bookingRepo.save(booking);
            if (payment instanceof EWalletPayment) {
                bookingRepo.updateCustomerWallet(booking.getCustomer());
            }
        }
        return success;
    }

    public void cancel(Booking booking) {
        if (booking == null) {
            throw new AppException("Booking tidak ditemukan.", "BOOKING_NOT_FOUND");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new AppException("Booking sudah dibatalkan.", "BOOKING_ALREADY_CANCELLED");
        }

        boolean wasPaid = (booking.getStatus() == BookingStatus.PAID);
        if (wasPaid) {
            if (booking.getSchedule() != null && booking.getSchedule().getShowTime() != null) {
                LocalDateTime deadline = booking.getSchedule().getShowTime().minusHours(MIN_CANCEL_HOURS_BEFORE_SHOW);
                if (!LocalDateTime.now().isBefore(deadline)) {
                    throw new AppException(
                            "Pembatalan & refund hanya dapat dilakukan maksimal 2 jam sebelum penayangan.",
                            "CANCEL_DEADLINE_PASSED"
                    );
                }
            }
        }

        booking.markCancelled();
        bookingRepo.save(booking);

        if (wasPaid && booking.getCustomer() != null) {
            booking.getCustomer().refundBalance(booking.getTotal());
            bookingRepo.updateCustomerWallet(booking.getCustomer());
        }
    }

    public List<Booking> getHistory(Customer customer) {
        if (customer == null) {
            return new ArrayList<>();
        }
        return bookingRepo.findByCustomerId(customer.getId());
    }

    public ETicket generateTicket(Booking booking) {
        if (booking == null) {
            throw new AppException("Booking tidak ditemukan.", "BOOKING_NOT_FOUND");
        }
        if (booking.getStatus() != BookingStatus.PAID) {
            throw new AppException("E-Ticket hanya dapat diterbitkan untuk booking berstatus PAID.", "UNPAID_BOOKING");
        }
        String ticketCode = "TKT-" + booking.getBookingID();
        return new ETicket(ticketCode, booking);
    }

    public Optional<Booking> findBookingById(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return Optional.empty();
        }
        return bookingRepo.findById(bookingId.trim());
    }

    private synchronized String generateBookingCode() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return String.format("BK-%s-%03d%s", datePart, counter++, randomPart);
    }
}
