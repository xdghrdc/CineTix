package com.cinetix.controller;

import com.cinetix.exception.AppException;
import com.cinetix.model.Booking;
import com.cinetix.model.BookingStatus;
import com.cinetix.model.Customer;
import com.cinetix.model.ETicket;
import com.cinetix.model.Schedule;
import com.cinetix.model.Seat;
import com.cinetix.model.User;
import com.cinetix.repository.BookingDAO;
import com.cinetix.repository.ScheduleDAO;
import com.cinetix.repository.SeatDAO;
import com.cinetix.repository.VoucherDAO;
import com.cinetix.service.BookingService;
import com.cinetix.service.ScheduleService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Modul Booking, Voucher & E-Ticket (Tomcat 9 -> javax.servlet).
 *
 *   POST /checkout  action=create   : buat booking baru dari seats.jsp (scheduleId + seatIds[])
 *   GET  /checkout?id=BK-...        : tampilkan ringkasan pesanan + form voucher
 *   POST /checkout  action=voucher  : pakai kode voucher
 *   POST /checkout  action=cancel   : batalkan booking PENDING
 *   GET  /my-bookings               : riwayat transaksi user
 *   GET  /eticket?id=BK-...         : tampilkan e-ticket (hanya booking PAID)
 *
 * BUTUH DARI ANGGOTA LAIN:
 *   - AuthController menyimpan user login di session dengan nama SESSION_USER ("user").
 *   - ScheduleDAO.findById(String) dan SeatDAO.findById(String) -> Optional<...>
 *   - ScheduleService punya constructor tanpa parameter.
 */
@WebServlet(urlPatterns = {"/checkout", "/my-bookings", "/eticket"})
public class BookingController extends HttpServlet {
    public static final String SESSION_USER = "user";
    /** Booking yang baru dibuat disimpan juga di session supaya checkout tetap jalan cepat. */
    private static final String SESSION_PENDING = "pendingBooking";

    private BookingService bookingService;
    private ScheduleDAO scheduleDAO;
    private SeatDAO seatDAO;

    @Override
    public void init() throws ServletException {
        VoucherDAO voucherDAO = new VoucherDAO();
        scheduleDAO = new ScheduleDAO();
        seatDAO = new SeatDAO();
        bookingService = new BookingService(new BookingDAO(), voucherDAO, new ScheduleService());
    }

    // ===================================================================== GET

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Customer customer = requireCustomer(req, resp);
        if (customer == null) {
            return;
        }

        try {
            switch (req.getServletPath()) {
                case "/checkout":
                    showCheckout(req, resp, customer);
                    break;
                case "/my-bookings":
                    showMyBookings(req, resp, customer);
                    break;
                case "/eticket":
                    showETicket(req, resp, customer);
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            showMyBookingsSafely(req, resp, customer);
        }
    }

    private void showCheckout(HttpServletRequest req, HttpServletResponse resp, Customer customer)
            throws ServletException, IOException {
        Booking booking = loadOwnedBooking(req, customer, req.getParameter("id"));
        req.setAttribute("booking", booking);
        req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
    }

    private void showMyBookings(HttpServletRequest req, HttpServletResponse resp, Customer customer)
            throws ServletException, IOException {
        req.setAttribute("bookings", bookingService.getHistory(customer));
        req.getRequestDispatcher("/my-bookings.jsp").forward(req, resp);
    }

    /** Dipakai saat terjadi error: tetap tampilkan halaman riwayat + pesan error. */
    private void showMyBookingsSafely(HttpServletRequest req, HttpServletResponse resp, Customer customer)
            throws ServletException, IOException {
        try {
            req.setAttribute("bookings", bookingService.getHistory(customer));
        } catch (AppException ignored) {
            req.setAttribute("bookings", new ArrayList<Booking>());
        }
        req.getRequestDispatcher("/my-bookings.jsp").forward(req, resp);
    }

    private void showETicket(HttpServletRequest req, HttpServletResponse resp, Customer customer)
            throws ServletException, IOException {
        Booking booking = loadOwnedBooking(req, customer, req.getParameter("id"));
        ETicket ticket = bookingService.generateTicket(booking); // melempar AppException jika belum PAID
        req.setAttribute("ticket", ticket);
        req.getRequestDispatcher("/eticket.jsp").forward(req, resp);
    }

    // ==================================================================== POST

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Customer customer = requireCustomer(req, resp);
        if (customer == null) {
            return;
        }
        if (!"/checkout".equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        String action = req.getParameter("action");
        if (action == null) {
            action = "create";
        }

        switch (action) {
            case "create":
                handleCreate(req, resp, customer);
                break;
            case "voucher":
                handleVoucher(req, resp, customer);
                break;
            case "cancel":
                handleCancel(req, resp, customer);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action tidak dikenal: " + action);
        }
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp, Customer customer)
            throws ServletException, IOException {
        try {
            Schedule schedule = scheduleDAO.findById(req.getParameter("scheduleId")).orElse(null);

            List<Seat> seats = new ArrayList<>();
            String[] seatIds = req.getParameterValues("seatIds");
            if (seatIds != null) {
                for (String seatId : seatIds) {
                    Seat seat = seatDAO.findById(seatId)
                            .orElseThrow(() -> new AppException("Kursi tidak ditemukan.", "SEAT_NOT_FOUND"));
                    seats.add(seat);
                }
            }

            Booking booking = bookingService.createBooking(customer, schedule, seats);
            req.getSession().setAttribute(SESSION_PENDING, booking);
            redirectToCheckout(req, resp, booking);
        } catch (AppException e) {
            // Gagal membuat booking (kursi sudah diambil, dsb.) -> kembali ke halaman jadwal/kursi.
            req.getSession().setAttribute("flashError", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/schedules");
        }
    }

    private void handleVoucher(HttpServletRequest req, HttpServletResponse resp, Customer customer)
            throws ServletException, IOException {
        Booking booking = null;
        try {
            booking = loadOwnedBooking(req, customer, req.getParameter("bookingId"));
            bookingService.applyVoucher(booking, req.getParameter("voucherCode"));
            req.getSession().setAttribute("flashSuccess", "Voucher berhasil digunakan.");
            redirectToCheckout(req, resp, booking);
        } catch (AppException e) {
            if (booking == null) {
                req.setAttribute("error", e.getMessage());
                showMyBookingsSafely(req, resp, customer);
                return;
            }
            // Tampilkan ulang checkout.jsp dengan pesan error + kode yang tadi diketik.
            req.setAttribute("booking", booking);
            req.setAttribute("error", e.getMessage());
            req.setAttribute("voucherCode", req.getParameter("voucherCode"));
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
        }
    }

    private void handleCancel(HttpServletRequest req, HttpServletResponse resp, Customer customer)
            throws ServletException, IOException {
        try {
            Booking booking = loadOwnedBooking(req, customer, req.getParameter("bookingId"));
            boolean wasPaid = (booking.getStatus() == BookingStatus.PAID);
            bookingService.cancel(booking);
            req.getSession().removeAttribute(SESSION_PENDING);
            if (wasPaid) {
                if (booking.getCustomer() != null) {
                    customer.setWalletBalance(booking.getCustomer().getWalletBalance());
                }
                req.getSession().setAttribute("flashSuccess",
                        String.format("Booking %s dibatalkan. Saldo Rp%,.0f telah dikembalikan ke E-Wallet.",
                                booking.getBookingID(), booking.getTotal()));
            } else {
                req.getSession().setAttribute("flashSuccess",
                        "Booking " + booking.getBookingID() + " dibatalkan.");
            }
        } catch (AppException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/my-bookings");
    }

    // ================================================================= HELPER

    /** Ambil Customer dari session. Jika belum login / bukan customer -> redirect ke /login. */
    private Customer requireCustomer(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Object user = session != null ? session.getAttribute(SESSION_USER) : null;
        if (user instanceof Customer) {
            return (Customer) user;
        }
        if (user instanceof User) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Halaman ini khusus customer.");
        } else {
            resp.sendRedirect(req.getContextPath() + "/login");
        }
        return null;
    }

    /**
     * Cari booking berdasarkan ID: cek session dulu (booking yang baru dibuat),
     * lalu database. Pastikan booking itu milik customer yang sedang login.
     */
    private Booking loadOwnedBooking(HttpServletRequest req, Customer customer, String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new AppException("ID booking tidak boleh kosong.", "BOOKING_NOT_FOUND");
        }

        Booking booking = null;
        Object pending = req.getSession().getAttribute(SESSION_PENDING);
        if (pending instanceof Booking && bookingId.equals(((Booking) pending).getBookingID())) {
            booking = (Booking) pending;
        } else {
            Optional<Booking> fromDb = bookingService.findBookingById(bookingId);
            if (fromDb.isPresent()) {
                booking = fromDb.get();
            }
        }

        if (booking == null) {
            throw new AppException("Booking " + bookingId + " tidak ditemukan.", "BOOKING_NOT_FOUND");
        }
        if (booking.getCustomer() == null || !customer.getId().equals(booking.getCustomer().getId())) {
            throw new AppException("Kamu tidak punya akses ke booking ini.", "FORBIDDEN");
        }
        return booking;
    }

    private void redirectToCheckout(HttpServletRequest req, HttpServletResponse resp, Booking booking)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + "/checkout?id=" + booking.getBookingID());
    }
}
