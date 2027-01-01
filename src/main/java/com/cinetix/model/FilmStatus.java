package com.cinetix.model;

/**
 * Enum status penayangan film di katalog CineTix.
 */
public enum FilmStatus {
    NOW_SHOWING("Now Showing"),
    COMING_SOON("Coming Soon");

    private final String displayName;

    FilmStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static FilmStatus fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Status film tidak boleh kosong.");
        }
        String normalized = value.trim().toUpperCase();
        for (FilmStatus status : values()) {
            if (status.name().equals(normalized)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Status film tidak valid: " + value);
    }
}
