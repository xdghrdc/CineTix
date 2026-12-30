package com.cinetix.controller;

import com.cinetix.exception.AppException;
import com.cinetix.model.DashboardStats;
import com.cinetix.model.User;
import com.cinetix.service.PaymentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet statistik penjualan dasar untuk Admin Dashboard.
 * Hanya dapat diakses oleh user dengan role ADMIN.
 */
@WebServlet(name = "AdminController", urlPatterns = {"/admin/dashboard"})
public class AdminController extends HttpServlet {
    private static final String VIEW_DASHBOARD = "/WEB-INF/views/admin-dashboard.jsp";
    private static final String SESSION_USER_KEY = "user";

    private PaymentService paymentService;

    @Override
    public void init() {
        this.paymentService = new PaymentService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null && session.getAttribute(SESSION_USER_KEY) instanceof User)
                ? (User) session.getAttribute(SESSION_USER_KEY)
                : null;

        if (user == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            req.setAttribute("errorMessage", "Silakan login sebagai Admin untuk mengakses dashboard.");
            req.getRequestDispatcher(VIEW_DASHBOARD).forward(req, resp);
            return;
        }

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorMessage", "Akses ditolak. Halaman ini hanya dapat diakses oleh Admin.");
            req.getRequestDispatcher(VIEW_DASHBOARD).forward(req, resp);
            return;
        }

        try {
            DashboardStats stats = paymentService.getDashboardStats();
            req.setAttribute("stats", stats);
            req.setAttribute("adminName", user.getName());
        } catch (AppException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.setAttribute("errorMessage", e.getMessage());
        }

        req.getRequestDispatcher(VIEW_DASHBOARD).forward(req, resp);
    }
}
