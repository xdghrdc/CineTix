package com.cinetix.service;

import com.cinetix.dao.FilmDAO;
import com.cinetix.exception.AppException;
import com.cinetix.model.Film;
import com.cinetix.model.FilmStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service layer untuk mengelola katalog film (Now Showing / Coming Soon) dan CRUD film (Shabrina/Sasa).
 */
public class FilmService {

    private final FilmDAO filmDAO;

    public FilmService() {
        this(new FilmDAO());
    }

    public FilmService(FilmDAO filmDAO) {
        this.filmDAO = filmDAO;
    }

    public void addFilm(Film film) {
        if (film == null) {
            throw new AppException("Data film tidak boleh null.", "INVALID_FILM");
        }
        if (filmDAO.existsById(film.getId())) {
            throw new AppException("Film dengan ID '" + film.getId() + "' sudah terdaftar.", "DUPLICATE_FILM_ID");
        }
        filmDAO.insert(film);
    }

    public void updateFilm(Film film) {
        if (film == null) {
            throw new AppException("Data film tidak boleh null.", "INVALID_FILM");
        }
        if (!filmDAO.existsById(film.getId())) {
            throw new AppException("Film dengan ID '" + film.getId() + "' tidak ditemukan.", "FILM_NOT_FOUND");
        }
        filmDAO.update(film);
    }

    public void deleteFilm(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new AppException("ID film tidak boleh kosong.", "INVALID_FILM_ID");
        }
        String trimmedId = id.trim();
        if (!filmDAO.existsById(trimmedId)) {
            throw new AppException("Film dengan ID '" + trimmedId + "' tidak ditemukan.", "FILM_NOT_FOUND");
        }
        filmDAO.deleteById(trimmedId);
    }

    public Optional<Film> findFilmById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return filmDAO.findById(id.trim());
    }

    public Film getFilmById(String id) {
        return findFilmById(id)
                .orElseThrow(() -> new AppException("Film dengan ID '" + id + "' tidak ditemukan.", "FILM_NOT_FOUND"));
    }

    public List<Film> getAllFilms() {
        return filmDAO.findAll();
    }

    /**
     * Mengambil film berstatus NOW_SHOWING menggunakan filter isNowShowing().
     */
    public List<Film> getNowShowingFilms() {
        List<Film> result = new ArrayList<>();
        for (Film film : filmDAO.findAll()) {
            if (film.isNowShowing()) {
                result.add(film);
            }
        }
        return result;
    }

    /**
     * Mengambil film berstatus COMING_SOON.
     */
    public List<Film> getComingSoonFilms() {
        List<Film> result = new ArrayList<>();
        for (Film film : filmDAO.findAll()) {
            if (!film.isNowShowing()) {
                result.add(film);
            }
        }
        return result;
    }

    public List<Film> filterFilms(String keyword, String statusParam, String genre) {
        FilmStatus status = null;
        if (statusParam != null && !statusParam.trim().isEmpty() && !"all".equalsIgnoreCase(statusParam.trim())) {
            try {
                status = FilmStatus.fromString(statusParam);
            } catch (IllegalArgumentException ignored) {
                status = null;
            }
        }
        return filmDAO.search(keyword, status, genre);
    }

    public List<String> getAllGenres() {
        return filmDAO.findAllGenres();
    }

    public String generateNextFilmId() {
        int maxNum = 0;
        for (Film film : filmDAO.findAll()) {
            String id = film.getId();
            if (id != null && id.toUpperCase().startsWith("FLM-")) {
                try {
                    int num = Integer.parseInt(id.substring(4));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                    // Abaikan ID kustom yang tidak berpola FLM-###
                }
            }
        }
        return String.format("FLM-%03d", maxNum + 1);
    }
}
