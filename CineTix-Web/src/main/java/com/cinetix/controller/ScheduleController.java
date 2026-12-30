package com.cinetix.controller;

import com.cinetix.exception.AppException;
import com.cinetix.model.*;
import com.cinetix.service.ScheduleService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

@WebServlet(urlPatterns = {"/schedules", "/seats"})
public class ScheduleController extends HttpServlet {
    private final ScheduleService service = new ScheduleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            if ("/seats".equals(req.getServletPath())) {
                Schedule s = service.getSchedule(req.getParameter("scheduleId"));
                req.setAttribute("schedule", s);
                req.setAttribute("seats", service.getSeats(s));
                forward("seats", req, res);
            } else {
                List<Schedule> all = service.getSchedules(
                        blank(req.getParameter("filmId")), blank(req.getParameter("cinemaId")));
                Set<LocalDate> dates = new LinkedHashSet<>();
                for (Schedule s : all) dates.add(s.getShowTime().toLocalDate());
                LocalDate chosen = dates.isEmpty() ? null : dates.iterator().next();
                for (LocalDate d : dates)
                    if (d.toString().equals(req.getParameter("date"))) chosen = d;
                List<Schedule> shown = new ArrayList<>();
                for (Schedule s : all)
                    if (s.getShowTime().toLocalDate().equals(chosen)) shown.add(s);
                req.setAttribute("dates", dates);
                req.setAttribute("chosen", chosen);
                req.setAttribute("schedules", shown);
                forward("schedules", req, res);
            }
        } catch (AppException e) {
            res.sendError(404, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String id = req.getParameter("scheduleId");
        try {
            Schedule s = service.getSchedule(id);
            try {
                List<String> seatIds = new ArrayList<>();
                double total = 0;
                for (Seat seat : service.selectSeats(s, req.getParameterValues("seatId"))) {
                    seatIds.add(seat.getId());
                    total += s.priceFor(seat);
                }
                HttpSession session = req.getSession();
                session.setAttribute("scheduleId", s.getId());
                session.setAttribute("seatIds", seatIds);
                session.setAttribute("subtotal", total);
                // Nanti ganti dengan halaman modul booking, mis. /booking
                res.sendRedirect("seats?saved=1&scheduleId=" + s.getId());
            } catch (AppException e) {
                req.setAttribute("error", e.getMessage());
                req.setAttribute("schedule", s);
                req.setAttribute("seats", service.getSeats(s));
                forward("seats", req, res);
            }
        } catch (AppException e) {
            res.sendError(404, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void forward(String view, HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/" + view + ".jsp").forward(req, res);
    }
    private String blank(String v) { return v == null || v.isEmpty() ? null : v; }
}
