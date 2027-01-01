package com.cinetix.model;

/**
 * Implementasi Studio Reguler dengan pengali harga 1.0 (Shabrina/Sasa).
 * Mengisi daftar kursi studio menggunakan kelas RegularSeat (modul Jadwal & Kursi).
 */
public class RegularStudio extends Studio {

    private static final double PRICE_MULTIPLIER = 1.0;

    public RegularStudio(String id, String name, int rows, int seatsPerRow) {
        this(id, "", name, rows, seatsPerRow);
    }

    public RegularStudio(String id, String cinemaId, String name, int rows, int seatsPerRow) {
        super(id, cinemaId, name, rows, seatsPerRow);
        generateSeats();
    }

    @Override
    public String getStudioType() {
        return "REGULAR";
    }

    @Override
    public double getPriceMultiplier() {
        return PRICE_MULTIPLIER;
    }

    @Override
    public void generateSeats() {
        clearSeats();
        for (int r = 0; r < getRows(); r++) {
            char rowLabel = (char) ('A' + r);
            for (int c = 1; c <= getSeatsPerRow(); c++) {
                addSeat(new RegularSeat(rowLabel + String.valueOf(c)));
            }
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - Regular Studio (%dx%d = %d kursi, pengali %.1fx)",
                getId(), getName(), getRows(), getSeatsPerRow(), getCapacity(), getPriceMultiplier());
    }
}
