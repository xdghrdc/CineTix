package com.cinetix.model;

/**
 * Enum klasifikasi batas usia penonton film.
 */
public enum AgeRating {
    SU("Semua Umur"),
    R13("13+"),
    D17("17+"),
    D21("21+");

    private final String label;

    AgeRating(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static AgeRating fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Rating usia tidak boleh kosong.");
        }
        String normalized = value.trim().toUpperCase();
        for (AgeRating rating : values()) {
            if (rating.name().equals(normalized)) {
                return rating;
            }
        }
        throw new IllegalArgumentException("Rating usia tidak valid: " + value);
    }
}
