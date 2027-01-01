package com.cinetix.model;

import com.cinetix.exception.AppException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract class Studio pada modul Katalog Film dan Bioskop (Shabrina/Sasa).
 * Terhubung ke kelas Seat (bagian modul Jadwal & Kursi milik anggota tim lain)
 * melalui agregasi/komposisi List<Seat> serta method abstract generateSeats().
 *
 * Catatan integrasi:
 * File Seat.java, RegularSeat.java, dan SweetBoxSeat.java tidak dibuat di modul ini.
 * Project akan terkompilasi penuh setelah digabung dengan file Seat milik tim.
 */
public abstract class Studio implements Identifiable {

    private String id;
    private String cinemaId;
    private String name;
    private int rows;
    private int seatsPerRow;
    private final List<Seat> seats;

    /**
     * Constructor sesuai class diagram tim (4 parameter).
     */
    protected Studio(String id, String name, int rows, int seatsPerRow) {
        this(id, "", name, rows, seatsPerRow);
    }

    /**
     * Overloaded constructor lengkap dengan cinemaId (selaras FK studios.cinema_id pada ERD).
     */
    protected Studio(String id, String cinemaId, String name, int rows, int seatsPerRow) {
        if (id == null || id.trim().isEmpty()) {
            throw new AppException("ID studio tidak boleh kosong.", "INVALID_STUDIO_ID");
        }
        if (rows <= 0) {
            throw new AppException("Jumlah baris kursi harus lebih dari 0.", "INVALID_ROWS");
        }
        if (seatsPerRow <= 0) {
            throw new AppException("Jumlah kursi per baris harus lebih dari 0.", "INVALID_SEATS_PER_ROW");
        }
        this.id = id.trim();
        this.cinemaId = (cinemaId == null) ? "" : cinemaId.trim();
        setName(name);
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
        this.seats = new ArrayList<>();
    }

    @Override
    public String getId() {
        return id;
    }

    public String getCinemaId() {
        return cinemaId;
    }

    public void setCinemaId(String cinemaId) {
        this.cinemaId = (cinemaId == null) ? "" : cinemaId.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new AppException("Nama studio tidak boleh kosong.", "INVALID_STUDIO_NAME");
        }
        this.name = name.trim();
    }

    public int getRows() {
        return rows;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    /**
     * Encapsulation: mengembalikan salinan read-only daftar Seat milik studio.
     */
    public List<Seat> getSeats() {
        return Collections.unmodifiableList(new ArrayList<>(seats));
    }

    public int getTotalSeats() {
        return seats.isEmpty() ? getCapacity() : seats.size();
    }

    /**
     * Kapasitas total studio (selaras dengan kolom capacity pada tabel studios MySQL).
     */
    public int getCapacity() {
        return rows * seatsPerRow;
    }

    protected void addSeat(Seat seat) {
        if (seat == null) {
            throw new AppException("Objek kursi tidak boleh null.", "INVALID_SEAT");
        }
        this.seats.add(seat);
    }

    protected void clearSeats() {
        this.seats.clear();
    }

    /**
     * Menghitung dimensi (rows, seatsPerRow) dari nilai capacity pada tabel studios MySQL.
     */
    public static int[] deriveGridDimensions(int capacity) {
        if (capacity <= 0) {
            throw new AppException("Kapasitas studio harus lebih dari 0.", "INVALID_CAPACITY");
        }
        int preferredSeatsPerRow = Math.min(10, capacity);
        for (int s = preferredSeatsPerRow; s >= 1; s--) {
            if (capacity % s == 0 && s <= 12) {
                return new int[]{capacity / s, s};
            }
        }
        int seatsPerRow = 10;
        int rows = (int) Math.ceil((double) capacity / seatsPerRow);
        return new int[]{rows, seatsPerRow};
    }

    /**
     * Tipe studio yang disimpan pada kolom studio_type di MySQL ("REGULAR" / "PREMIUM").
     * Dioverride oleh subclass RegularStudio dan PremiumStudio.
     */
    public String getStudioType() {
        return "STUDIO";
    }

    /**
     * Method polymorphic untuk menentukan pengali harga tiket sesuai kelas studio.
     */
    public abstract double getPriceMultiplier();

    /**
     * Membangkitkan objek Seat sesuai karakteristik masing-masing kelas studio.
     */
    public abstract void generateSeats();

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - %dx%d (%d kursi) | Pengali %.1fx",
                id, name, getStudioType(), rows, seatsPerRow, getCapacity(), getPriceMultiplier());
    }
}
