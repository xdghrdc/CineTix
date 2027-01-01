package com.cinetix.model;

import com.cinetix.exception.AppException;

/**
 * Implementasi Studio Premium dengan pengali harga 1.5 (Shabrina/Sasa).
 * Mengisi baris depan dengan RegularSeat dan baris belakang dengan SweetBoxSeat
 * (kelas kursi berasal dari modul Jadwal & Kursi milik anggota tim lain).
 */
public class PremiumStudio extends Studio {

    private static final double PRICE_MULTIPLIER = 1.5;
    private static final String DEFAULT_SCREEN_TYPE = "Dolby Atmos";

    private String screenType;
    private int sweetboxRows;

    /**
     * Constructor sesuai class diagram tim (6 parameter).
     */
    public PremiumStudio(String id, String name, int rows, int seatsPerRow,
                         String screenType, int sweetboxRows) {
        this(id, "", name, rows, seatsPerRow, screenType, sweetboxRows);
    }

    /**
     * Overloaded constructor dengan nilai default screenType dan sweetboxRows
     * (dipakai saat membaca baris dari tabel studios MySQL).
     */
    public PremiumStudio(String id, String cinemaId, String name, int rows, int seatsPerRow) {
        this(id, cinemaId, name, rows, seatsPerRow, DEFAULT_SCREEN_TYPE, Math.max(1, rows / 4));
    }

    public PremiumStudio(String id, String cinemaId, String name, int rows, int seatsPerRow,
                         String screenType, int sweetboxRows) {
        super(id, cinemaId, name, rows, seatsPerRow);
        setScreenType(screenType);
        setSweetboxRows(sweetboxRows);
        generateSeats();
    }

    public String getScreenType() {
        return screenType;
    }

    public void setScreenType(String screenType) {
        this.screenType = (screenType == null || screenType.trim().isEmpty())
                ? DEFAULT_SCREEN_TYPE
                : screenType.trim();
    }

    public int getSweetboxRows() {
        return sweetboxRows;
    }

    public void setSweetboxRows(int sweetboxRows) {
        if (sweetboxRows < 0 || sweetboxRows > getRows()) {
            throw new AppException(
                    "Jumlah baris SweetBox harus di antara 0 dan " + getRows() + ".",
                    "INVALID_SWEETBOX_ROWS"
            );
        }
        this.sweetboxRows = sweetboxRows;
    }

    @Override
    public String getStudioType() {
        return "PREMIUM";
    }

    @Override
    public double getPriceMultiplier() {
        return PRICE_MULTIPLIER;
    }

    @Override
    public void generateSeats() {
        clearSeats();
        int regularRowLimit = getRows() - sweetboxRows;
        for (int r = 0; r < getRows(); r++) {
            char rowLabel = (char) ('A' + r);
            for (int c = 1; c <= getSeatsPerRow(); c++) {
                String code = rowLabel + String.valueOf(c);
                if (r >= regularRowLimit) {
                    addSeat(new SweetBoxSeat(code));
                } else {
                    addSeat(new RegularSeat(code));
                }
            }
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - Premium Studio (%s, %dx%d = %d kursi, %d baris SweetBox, pengali %.1fx)",
                getId(), getName(), screenType, getRows(), getSeatsPerRow(),
                getCapacity(), sweetboxRows, getPriceMultiplier());
    }
}
