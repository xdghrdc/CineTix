package com.cinetix.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class Schedule implements Identifiable {
    private final String id, studioId, studioName, studioType, filmTitle, cinemaName;
    private final LocalDateTime showTime;
    private final double basePrice;
    private final Set<String> bookedSeatCodes = new HashSet<>();

    public Schedule(String id, String studioId, String studioName, String studioType,
            String filmTitle, String cinemaName, LocalDateTime showTime, double basePrice) {
        this.id = id; this.studioId = studioId; this.studioName = studioName;
        this.studioType = studioType; this.filmTitle = filmTitle;
        this.cinemaName = cinemaName; this.showTime = showTime; this.basePrice = basePrice;
    }

    public String getId() { return id; }
    public String getStudioId() { return studioId; }
    public String getStudioName() { return studioName; }
    public String getStudioType() { return studioType; }
    public String getFilmTitle() { return filmTitle; }
    public String getCinemaName() { return cinemaName; }
    public LocalDateTime getShowTime() { return showTime; }

    // Sesuaikan angka ini dengan RegularStudio/PremiumStudio milik kelompok
    public double getPriceMultiplier() {
        return "PREMIUM".equalsIgnoreCase(studioType) ? 1.5 : 1.0;
    }
    public double priceFor(Seat seat) {
        return basePrice * getPriceMultiplier() + seat.getSurcharge();
    }
    public boolean isSeatAvailable(String code) { return !bookedSeatCodes.contains(code); }
    public void reserve(String code) { bookedSeatCodes.add(code); }
    public void release(String code) { bookedSeatCodes.remove(code); }
}
