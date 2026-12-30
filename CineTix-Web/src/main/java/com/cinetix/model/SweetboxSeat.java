package com.cinetix.model;

public class SweetboxSeat extends Seat {
    public SweetboxSeat(String id, String code) { super(id, code); }
    @Override public double getSurcharge() { return 20000; }
}
