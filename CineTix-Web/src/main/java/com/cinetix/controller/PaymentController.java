package com.cinetix.controller;

import com.cinetix.exception.AppException;
import com.cinetix.model.Booking;
import com.cinetix.model.BookingPaymentInfo;
import com.cinetix.model.Customer;
import com.cinetix.model.EWalletPayment;
import com.cinetix.model.Payment;
import com.cinetix.model.PaymentRecord;
import com.cinetix.model.QRISPayment;
import com.cinetix.model.User;
import com.cinetix.service.PaymentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Servlet modul pembayaran Cinetix.
 * Endpoint:
 * - GET  /payment?bookingId=...
 * - POST /payment
 * - GET  /payment/result?paymentId=... (Post/Redirect/Get hasil transaksi)
 */
@WebServlet(name = "PaymentController", urlPatterns = {"/payment", "/payment/result"})
public class PaymentController extends HttpServlet {
    private static final String VIEW_PAYMENT = "/WEB-INF/views/payment.jsp";
    private static final String VIEW_RESULT = "/WEB-INF/views/payment-result.jsp";
    private static final String SESSION_USER_KEY = "user";
    private static final String SESSION_QRIS_PREFIX = "qris_preview_";

    private PaymentService paymentService;

    @Override
    public void init() {
        this.paymentService = new PaymentService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/payment/result".equals(req.getServletPath())) {
            handleResultGet(req, resp);
            return;
        }
        handlePaymentGet(req, resp);
    }

    private void handlePaymentGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Customer customer = requireCustomer(req, resp, VIEW_PAYMENT);
        if (customer == null) {
            return;
        }

        HttpSession session = req.getSession(false);
        String bookingId = req.getParameter("bookingId");
        try {
            BookingPaymentInfo bookingInfo = paymentService.getBookingForCustomer(bookingId, customer.getId());
            req.setAttribute("booking", bookingInfo);

            if (Booking.STATUS_PENDING.equalsIgnoreCase(bookingInfo.getStatus())) {
                attachQrisPreview(req, session, bookingInfo);
            } else if (Booking.STATUS_PAID.equalsIgnoreCase(bookingInfo.getStatus())) {
                req.setAttribute("infoMessage", "Booking ini sudah lunas (PAID). Pembayaran ganda tidak diizinkan.");
            } else {
                req.setAttribute("errorMessage", "Booking tidak dapat dibayar karena berstatus " + bookingInfo.getStatus() + ".");
            }
        } catch (AppException e) {
            mapStatusFromError(resp, e.getErrorCode());
            req.setAttribute("errorMessage", e.getMessage());
        }

        req.getRequestDispatcher(VIEW_PAYMENT).forward(req, resp);
    }

    private void handleResultGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Customer customer = requireCustomer(req, resp, VIEW_RESULT);
        if (customer == null) {
            return;
        }

        String paymentId = req.getParameter("paymentId");
        try {
            Optional<PaymentRecord> optRecord = paymentService.findPaymentById(paymentId);
            if (optRecord.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                req.setAttribute("errorMessage", "Data pembayaran tidak ditemukan.");
            } else {
                PaymentRecord record = optRecord.get();
                BookingPaymentInfo bookingInfo = paymentService.getBookingForCustomer(
                        record.getBookingId(), customer.getId());
                req.setAttribute("paymentRecord", record);
                req.setAttribute("booking", bookingInfo);
            }
        } catch (AppException e) {
            mapStatusFromError(resp, e.getErrorCode());
            req.setAttribute("errorMessage", e.getMessage());
        }

        req.getRequestDispatcher(VIEW_RESULT).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Customer customer = requireCustomer(req, resp, VIEW_PAYMENT);
        if (customer == null) {
            return;
        }

        HttpSession session = req.getSession(false);
        String bookingId = req.getParameter("bookingId");
        String method = req.getParameter("method");
        // Parameter "amount" dari client sengaja diabaikan; nominal selalu diambil dari database.

        BookingPaymentInfo bookingInfo = null;
        try {
            bookingInfo = paymentService.getBookingForCustomer(bookingId, customer.getId());
            if (!Booking.STATUS_PENDING.equalsIgnoreCase(bookingInfo.getStatus())) {
                String code = Booking.STATUS_PAID.equalsIgnoreCase(bookingInfo.getStatus())
                        ? "ALREADY_PAID"
                        : "INVALID_STATUS";
                throw new AppException(
                        "Booking tidak dapat dibayar karena berstatus " + bookingInfo.getStatus() + ".",
                        code);
            }

            Payment payment = createPaymentFromMethod(req, session, bookingInfo, customer, method);
            if (payment == null) {
                req.setAttribute("booking", bookingInfo);
                attachQrisPreview(req, session, bookingInfo);
                req.getRequestDispatcher(VIEW_PAYMENT).forward(req, resp);
                return;
            }

            Payment result = paymentService.processPayment(
                    bookingInfo.getBookingId(), customer.getId(), payment);

            if (session != null) {
                session.removeAttribute(SESSION_QRIS_PREFIX + bookingInfo.getBookingId());
            }

            String redirectUrl = req.getContextPath()
                    + "/payment/result?paymentId="
                    + URLEncoder.encode(result.getId(), StandardCharsets.UTF_8);
            resp.sendRedirect(redirectUrl);
        } catch (AppException e) {
            mapStatusFromError(resp, e.getErrorCode());
            req.setAttribute("errorMessage", e.getMessage());
            if (bookingInfo != null) {
                req.setAttribute("booking", bookingInfo);
                if (Booking.STATUS_PENDING.equalsIgnoreCase(bookingInfo.getStatus())) {
                    attachQrisPreview(req, session, bookingInfo);
                }
            }
            req.getRequestDispatcher(VIEW_PAYMENT).forward(req, resp);
        }
    }

    private Payment createPaymentFromMethod(
            HttpServletRequest req,
            HttpSession session,
            BookingPaymentInfo bookingInfo,
            Customer customer,
            String method) {
        if (Payment.METHOD_EWALLET.equalsIgnoreCase(method)) {
            return new EWalletPayment(bookingInfo.getBookingId(), bookingInfo.getTotalPrice(), customer);
        }
        if (Payment.METHOD_QRIS.equalsIgnoreCase(method)) {
            QRISPayment qris = getOrCreateSessionQRIS(
                    session, bookingInfo.getBookingId(), bookingInfo.getTotalPrice());
            if (!"true".equalsIgnoreCase(req.getParameter("qrisConfirmed"))) {
                req.setAttribute("errorMessage", "Centang konfirmasi pembayaran simulasi QRIS terlebih dahulu.");
                return null;
            }
            qris.confirmPayment();
            return qris;
        }
        req.setAttribute("errorMessage", "Metode pembayaran tidak valid. Pilih EWALLET atau QRIS.");
        return null;
    }

    private Customer requireCustomer(HttpServletRequest req, HttpServletResponse resp, String viewPath)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Object obj = (session != null) ? session.getAttribute(SESSION_USER_KEY) : null;
        if (!(obj instanceof User user)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            req.setAttribute("errorMessage", "Silakan login terlebih dahulu sebagai Customer.");
            req.getRequestDispatcher(viewPath).forward(req, resp);
            return null;
        }
        if (!(user instanceof Customer customer) || !"CUSTOMER".equalsIgnoreCase(user.getRole())) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorMessage", "Hanya akun Customer yang dapat mengakses halaman pembayaran.");
            req.getRequestDispatcher(viewPath).forward(req, resp);
            return null;
        }
        return customer;
    }

    private void attachQrisPreview(
            HttpServletRequest req,
            HttpSession session,
            BookingPaymentInfo bookingInfo) {
        QRISPayment qris = getOrCreateSessionQRIS(
                session, bookingInfo.getBookingId(), bookingInfo.getTotalPrice());
        req.setAttribute("qrisCode", qris.generateQRCode());
        req.setAttribute("qrisExpired", qris.isExpired());
        req.setAttribute("qrisExpiryMinutes", qris.getExpiryMinutes());
    }

    private QRISPayment getOrCreateSessionQRIS(HttpSession session, String bookingId, double dbAmount) {
        String key = SESSION_QRIS_PREFIX + bookingId;
        Object existing = session.getAttribute(key);
        if (existing instanceof QRISPayment qris
                && bookingId.equals(qris.getBookingId())
                && Math.abs(qris.getAmount() - dbAmount) <= 0.001
                && !qris.isPaid()
                && !Payment.STATUS_FAILED.equals(qris.getStatus())) {
            return qris;
        }
        QRISPayment preview = paymentService.createQRISPreview(bookingId, dbAmount);
        session.setAttribute(key, preview);
        return preview;
    }

    private void mapStatusFromError(HttpServletResponse resp, String errorCode) {
        if ("FORBIDDEN_BOOKING".equals(errorCode)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        } else if ("BOOKING_NOT_FOUND".equals(errorCode)) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } else if ("ALREADY_PAID".equals(errorCode)) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
        } else if ("UNAUTHORIZED".equals(errorCode)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}
