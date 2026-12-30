package com.cinetix.model;

public abstract class Seat implements Identifiable {
    private final String id;
    protected final String code;
    protected Seat(String id, String code) { this.id = id; this.code = code; }
    public String getId() { return id; }
    public String getCode() { return code; }
    public abstract double getSurcharge();
}
