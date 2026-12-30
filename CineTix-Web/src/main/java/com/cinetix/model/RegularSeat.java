package com.cinetix.model;

public class RegularSeat extends Seat {
    public RegularSeat(String id, String code) { super(id, code); }
    @Override public double getSurcharge() { return 0; }
}
