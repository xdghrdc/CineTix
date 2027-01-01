package com.cinetix.service;

import com.cinetix.dao.CinemaDAO;
import com.cinetix.dao.StudioDAO;
import com.cinetix.exception.AppException;
import com.cinetix.model.Cinema;
import com.cinetix.model.PremiumStudio;
import com.cinetix.model.RegularStudio;
import com.cinetix.model.Studio;

import java.util.List;
import java.util.Optional;

/**
 * Service layer untuk mengelola data bioskop (Cinema) dan studio beserta pengali harganya (Shabrina/Sasa).
 */
public class CinemaService {

    private final CinemaDAO cinemaDAO;
    private final StudioDAO studioDAO;

    public CinemaService() {
        this.studioDAO = new StudioDAO();
        this.cinemaDAO = new CinemaDAO(this.studioDAO);
    }

    public CinemaService(CinemaDAO cinemaDAO, StudioDAO studioDAO) {
        this.cinemaDAO = cinemaDAO;
        this.studioDAO = studioDAO;
    }

    public void addCinema(Cinema cinema) {
        if (cinema == null) {
            throw new AppException("Data bioskop tidak boleh null.", "INVALID_CINEMA");
        }
        if (cinemaDAO.existsById(cinema.getId())) {
            throw new AppException("Bioskop dengan ID '" + cinema.getId() + "' sudah terdaftar.", "DUPLICATE_CINEMA_ID");
        }
        cinemaDAO.insert(cinema);
    }

    public void updateCinema(Cinema cinema) {
        if (cinema == null) {
            throw new AppException("Data bioskop tidak boleh null.", "INVALID_CINEMA");
        }
        if (!cinemaDAO.existsById(cinema.getId())) {
            throw new AppException("Bioskop dengan ID '" + cinema.getId() + "' tidak ditemukan.", "CINEMA_NOT_FOUND");
        }
        cinemaDAO.update(cinema);
    }

    public void deleteCinema(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new AppException("ID bioskop tidak boleh kosong.", "INVALID_CINEMA_ID");
        }
        String trimmedId = id.trim();
        if (!cinemaDAO.existsById(trimmedId)) {
            throw new AppException("Bioskop dengan ID '" + trimmedId + "' tidak ditemukan.", "CINEMA_NOT_FOUND");
        }
        cinemaDAO.deleteById(trimmedId);
    }

    public Optional<Cinema> findCinemaById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return cinemaDAO.findById(id.trim());
    }

    public Cinema getCinemaById(String id) {
        return findCinemaById(id)
                .orElseThrow(() -> new AppException("Bioskop dengan ID '" + id + "' tidak ditemukan.", "CINEMA_NOT_FOUND"));
    }

    public List<Cinema> getAllCinemas() {
        return cinemaDAO.findAll();
    }

    public List<Cinema> getCinemasByCity(String city) {
        if (city == null || city.trim().isEmpty() || "all".equalsIgnoreCase(city.trim())) {
            return cinemaDAO.findAll();
        }
        return cinemaDAO.findByCity(city);
    }

    public List<String> getAllCities() {
        return cinemaDAO.findAllCities();
    }

    /**
     * Factory helper untuk membentuk objek RegularStudio atau PremiumStudio secara polymorphic.
     */
    public Studio createStudio(String id, String cinemaId, String name, String studioType,
                               int rows, int seatsPerRow, String screenType, int sweetboxRows) {
        if (studioType == null || studioType.trim().isEmpty()) {
            throw new AppException("Tipe studio wajib dipilih (REGULAR/PREMIUM).", "INVALID_STUDIO_TYPE");
        }
        if ("PREMIUM".equalsIgnoreCase(studioType.trim())) {
            return new PremiumStudio(id, cinemaId, name, rows, seatsPerRow, screenType, sweetboxRows);
        } else if ("REGULAR".equalsIgnoreCase(studioType.trim())) {
            return new RegularStudio(id, cinemaId, name, rows, seatsPerRow);
        }
        throw new AppException("Tipe studio tidak dikenal: " + studioType, "INVALID_STUDIO_TYPE");
    }

    public void addStudio(String cinemaId, Studio studio) {
        if (cinemaId == null || cinemaId.trim().isEmpty()) {
            throw new AppException("ID bioskop wajib dipilih.", "INVALID_CINEMA_ID");
        }
        if (studio == null) {
            throw new AppException("Data studio tidak boleh null.", "INVALID_STUDIO");
        }
        if (!cinemaDAO.existsById(cinemaId.trim())) {
            throw new AppException("Bioskop dengan ID '" + cinemaId + "' tidak ditemukan.", "CINEMA_NOT_FOUND");
        }
        if (studioDAO.existsById(studio.getId())) {
            throw new AppException("Studio dengan ID '" + studio.getId() + "' sudah terdaftar.", "DUPLICATE_STUDIO_ID");
        }
        studio.setCinemaId(cinemaId.trim());
        studioDAO.insert(studio);
    }

    public void updateStudio(Studio studio) {
        if (studio == null) {
            throw new AppException("Data studio tidak boleh null.", "INVALID_STUDIO");
        }
        if (!studioDAO.existsById(studio.getId())) {
            throw new AppException("Studio dengan ID '" + studio.getId() + "' tidak ditemukan.", "STUDIO_NOT_FOUND");
        }
        studioDAO.update(studio);
    }

    public void deleteStudio(String studioId) {
        if (studioId == null || studioId.trim().isEmpty()) {
            throw new AppException("ID studio tidak boleh kosong.", "INVALID_STUDIO_ID");
        }
        String trimmedId = studioId.trim();
        if (!studioDAO.existsById(trimmedId)) {
            throw new AppException("Studio dengan ID '" + trimmedId + "' tidak ditemukan.", "STUDIO_NOT_FOUND");
        }
        studioDAO.deleteById(trimmedId);
    }

    public Studio getStudioById(String studioId) {
        if (studioId == null || studioId.trim().isEmpty()) {
            throw new AppException("ID studio tidak boleh kosong.", "INVALID_STUDIO_ID");
        }
        return studioDAO.findById(studioId.trim())
                .orElseThrow(() -> new AppException("Studio dengan ID '" + studioId + "' tidak ditemukan.", "STUDIO_NOT_FOUND"));
    }

    public List<Studio> getStudiosByCinema(String cinemaId) {
        return studioDAO.findByCinemaId(cinemaId);
    }

    public List<Studio> getAllStudios() {
        return studioDAO.findAll();
    }

    /**
     * Penerapan polymorphism: harga akhir dihitung dari getPriceMultiplier()
     * milik masing-masing turunan Studio (RegularStudio = 1.0, PremiumStudio = 1.5).
     */
    public double calculateStudioPrice(Studio studio, double basePrice) {
        if (studio == null) {
            throw new AppException("Studio tidak boleh null.", "INVALID_STUDIO");
        }
        if (basePrice < 0) {
            throw new AppException("Harga dasar tidak boleh negatif.", "INVALID_PRICE");
        }
        return basePrice * studio.getPriceMultiplier();
    }

    public String generateNextCinemaId() {
        int maxNum = 0;
        for (Cinema cinema : cinemaDAO.findAll()) {
            String id = cinema.getId();
            if (id != null && id.toUpperCase().startsWith("CIN-")) {
                try {
                    int num = Integer.parseInt(id.substring(4));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("CIN-%03d", maxNum + 1);
    }

    public String generateNextStudioId() {
        int maxNum = 0;
        for (Studio studio : studioDAO.findAll()) {
            String id = studio.getId();
            if (id != null && id.toUpperCase().startsWith("STD-")) {
                try {
                    int num = Integer.parseInt(id.substring(4));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("STD-%03d", maxNum + 1);
    }
}
