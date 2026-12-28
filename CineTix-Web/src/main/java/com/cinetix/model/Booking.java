package main.java.com.cinetix.model;

import java.util.ArrayList;
import java.util.List;

public class Booking implements Identifiable, Printable {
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

    public Booking(String code, Customer customer, Schedule schedule, List<Seat> seats) {
        bookingID = code;
        this.customer = customer;
        this.schedule = schedule;
        this.seats = new ArrayList<>(seats);
        this.voucher = null;
        this.payment = null;
        this.status = BookingStatus.PENDING;
        this.subtotal = schedule.getPrice() * seats.size();
        this.discount = 0;
        this.total = subtotal;
    }
    
    public void applyVoucher(Voucher v){
        
    }
    
    public void markPaid(Payment payment){
        
    }
    
    public void markCancelled(){
        
    }

    public getSeatCodes()
}
