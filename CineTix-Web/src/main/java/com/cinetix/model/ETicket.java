package com.cinetix.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ETicket implements Printable {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private String ticketCode;
    private Booking booking;
    private LocalDateTime ticketCreatedAt;

    public ETicket(String ticketCode, Booking booking) {
        this(ticketCode, booking, LocalDateTime.now());
    }

    public ETicket(String ticketCode, Booking booking, LocalDateTime ticketCreatedAt) {
        this.ticketCode = ticketCode;
        this.booking = booking;
        this.ticketCreatedAt = (ticketCreatedAt != null) ? ticketCreatedAt : LocalDateTime.now();
    }

    public String getTicketCode() { return ticketCode; }
    public Booking getBooking() { return booking; }
    public LocalDateTime getTicketCreatedAt() { return ticketCreatedAt; }

    public String getFilmTitle() { return booking.getFilmTitle(); }
    public String getStudioName() { return booking.getStudioName(); }
    public String getCinemaName() { return booking.getCinemaName(); }
    public String getShowTimeText() { return booking.getShowTimeText(); }

    public String getCustomerName() {
        return booking.getCustomer() != null ? booking.getCustomer().getName() : "-";
    }

    public String getTicketCreatedAtText() {
        return ticketCreatedAt != null ? ticketCreatedAt.format(FMT) : "-";
    }

    @Override
    public String toPrintableText() {
        return "================ E-TICKET ========================\n"
            + "Ticket Code      : " + ticketCode + "\n"
            + "Booking Code     : " + booking.getBookingID() + "\n"
            + "Film             : " + getFilmTitle() + "\n"
            + "Cinema           : " + getCinemaName() + "\n"
            + "Studio           : " + getStudioName() + "\n"
            + "Show Time        : " + getShowTimeText() + "\n"
            + "Seats            : " + booking.getSeatCodesText() + "\n"
            + "Total Paid       : Rp" + String.format("%.0f", booking.getTotal()) + "\n"
            + "Ticket Created   : " + getTicketCreatedAtText() + "\n"
            + "===============================================";
    }
}
