package com.cinetix.model;

import com.cinetix.exception.AppException;

/**
 * Entitas master Film pada modul Katalog Film dan Bioskop (Shabrina/Sasa).
 * Mengimplementasikan interface Identifiable dan Printable dengan validasi di setter.
 */
public class Film implements Identifiable, Printable {

    private String id;
    private String title;
    private String genre;
    private int durationMinutes;
    private String synopsis;
    private AgeRating ageRating;
    private FilmStatus status;
    private String posterUrl;

    /**
     * Constructor sesuai class diagram tim (7 parameter).
     */
    public Film(String id, String title, String genre, int durationMinutes,
                String synopsis, AgeRating ageRating, FilmStatus status) {
        this(id, title, genre, durationMinutes, synopsis, ageRating, status, "");
    }

    /**
     * Overloaded constructor lengkap dengan posterUrl (sesuai tabel films pada ERD).
     */
    public Film(String id, String title, String genre, int durationMinutes,
                String synopsis, AgeRating ageRating, FilmStatus status, String posterUrl) {
        setId(id);
        setTitle(title);
        setGenre(genre);
        setDurationMinutes(durationMinutes);
        setSynopsis(synopsis);
        setAgeRating(ageRating);
        setStatus(status);
        setPosterUrl(posterUrl);
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new AppException("ID film tidak boleh kosong.", "INVALID_FILM_ID");
        }
        this.id = id.trim();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new AppException("Judul film tidak boleh kosong.", "INVALID_TITLE");
        }
        this.title = title.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new AppException("Genre film tidak boleh kosong.", "INVALID_GENRE");
        }
        this.genre = genre.trim();
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * Validasi durasi film: tidak boleh nol atau negatif.
     */
    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0) {
            throw new AppException(
                    "Durasi film harus lebih dari 0 menit (input: " + durationMinutes + ").",
                    "INVALID_DURATION"
            );
        }
        this.durationMinutes = durationMinutes;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = (synopsis == null) ? "" : synopsis.trim();
    }

    public AgeRating getAgeRating() {
        return ageRating;
    }

    public void setAgeRating(AgeRating ageRating) {
        if (ageRating == null) {
            throw new AppException("Rating usia film harus dipilih.", "INVALID_AGE_RATING");
        }
        this.ageRating = ageRating;
    }

    public FilmStatus getStatus() {
        return status;
    }

    public void setStatus(FilmStatus status) {
        if (status == null) {
            throw new AppException("Status film harus dipilih.", "INVALID_STATUS");
        }
        this.status = status;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = (posterUrl == null) ? "" : posterUrl.trim();
    }

    public boolean isNowShowing() {
        return this.status == FilmStatus.NOW_SHOWING;
    }

    public String getFormattedDuration() {
        int hours = durationMinutes / 60;
        int minutes = durationMinutes % 60;
        if (hours > 0 && minutes > 0) {
            return hours + " jam " + minutes + " menit (" + durationMinutes + " mnt)";
        } else if (hours > 0) {
            return hours + " jam (" + durationMinutes + " mnt)";
        }
        return durationMinutes + " menit";
    }

    @Override
    public String toPrintableText() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("              INFO FILM\n");
        sb.append("========================================\n");
        sb.append("ID Film    : ").append(id).append('\n');
        sb.append("Judul      : ").append(title).append('\n');
        sb.append("Genre      : ").append(genre).append('\n');
        sb.append("Durasi     : ").append(durationMinutes).append(" menit\n");
        sb.append("Rating     : ").append(ageRating.name()).append(" (").append(ageRating.getLabel()).append(")\n");
        sb.append("Status     : ").append(status.getDisplayName()).append('\n');
        if (!posterUrl.isEmpty()) {
            sb.append("Poster URL : ").append(posterUrl).append('\n');
        }
        sb.append("----------------------------------------\n");
        sb.append("Sinopsis   :\n");
        sb.append(synopsis.isEmpty() ? "(Belum ada sinopsis)" : synopsis).append('\n');
        sb.append("========================================");
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %d menit | %s | %s",
                id, title, genre, durationMinutes, ageRating.name(), status.getDisplayName());
    }
}
