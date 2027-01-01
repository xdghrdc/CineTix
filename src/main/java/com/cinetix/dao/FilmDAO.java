package com.cinetix.dao;

import com.cinetix.config.DBConnection;
import com.cinetix.exception.AppException;
import com.cinetix.model.AgeRating;
import com.cinetix.model.Film;
import com.cinetix.model.FilmStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO/Repository untuk operasi CRUD tabel films pada MySQL (Shabrina/Sasa).
 * Kolom tabel sesuai ERD: id, title, genre, duration_minutes, age_rating, status, poster_url, synopsis.
 */
public class FilmDAO {

    private static final String SELECT_COLUMNS =
            "id, title, genre, duration_minutes, age_rating, status, poster_url, synopsis";

    public void save(Film film) {
        if (existsById(film.getId())) {
            update(film);
        } else {
            insert(film);
        }
    }

    public boolean insert(Film film) {
        String sql = "INSERT INTO films (" + SELECT_COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, film.getId());
            ps.setString(2, film.getTitle());
            ps.setString(3, film.getGenre());
            ps.setInt(4, film.getDurationMinutes());
            ps.setString(5, film.getAgeRating().name());
            ps.setString(6, film.getStatus().name());
            ps.setString(7, film.getPosterUrl());
            ps.setString(8, film.getSynopsis());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Gagal menambahkan film ke database: " + e.getMessage(), "DB_INSERT_ERROR", e);
        }
    }

    public boolean update(Film film) {
        String sql = "UPDATE films SET title = ?, genre = ?, duration_minutes = ?, age_rating = ?, "
                + "status = ?, poster_url = ?, synopsis = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, film.getTitle());
            ps.setString(2, film.getGenre());
            ps.setInt(3, film.getDurationMinutes());
            ps.setString(4, film.getAgeRating().name());
            ps.setString(5, film.getStatus().name());
            ps.setString(6, film.getPosterUrl());
            ps.setString(7, film.getSynopsis());
            ps.setString(8, film.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Gagal memperbarui data film: " + e.getMessage(), "DB_UPDATE_ERROR", e);
        }
    }

    public Optional<Film> findById(String id) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM films WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new AppException("Gagal mencari film berdasarkan ID: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    public List<Film> findAll() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM films ORDER BY status ASC, title ASC";
        List<Film> films = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                films.add(mapRow(rs));
            }
            return films;
        } catch (SQLException e) {
            throw new AppException("Gagal mengambil daftar film: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    public List<Film> findByStatus(FilmStatus status) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM films WHERE status = ? ORDER BY title ASC";
        List<Film> films = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    films.add(mapRow(rs));
                }
            }
            return films;
        } catch (SQLException e) {
            throw new AppException("Gagal memfilter film berdasarkan status: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    public List<Film> search(String keyword, FilmStatus status, String genre) {
        StringBuilder sql = new StringBuilder("SELECT " + SELECT_COLUMNS + " FROM films WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (LOWER(title) LIKE ? OR LOWER(genre) LIKE ? OR LOWER(synopsis) LIKE ?)");
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (status != null) {
            sql.append(" AND status = ?");
            params.add(status.name());
        }
        if (genre != null && !genre.trim().isEmpty() && !"all".equalsIgnoreCase(genre.trim())) {
            sql.append(" AND LOWER(genre) LIKE ?");
            params.add("%" + genre.trim().toLowerCase() + "%");
        }
        sql.append(" ORDER BY status ASC, title ASC");

        List<Film> films = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    films.add(mapRow(rs));
                }
            }
            return films;
        } catch (SQLException e) {
            throw new AppException("Gagal mencari film: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    public List<String> findAllGenres() {
        String sql = "SELECT DISTINCT genre FROM films ORDER BY genre ASC";
        List<String> genres = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String g = rs.getString("genre");
                if (g != null && !g.trim().isEmpty()) {
                    genres.add(g.trim());
                }
            }
            return genres;
        } catch (SQLException e) {
            throw new AppException("Gagal mengambil daftar genre: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    public boolean deleteById(String id) {
        String sql = "DELETE FROM films WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Gagal menghapus film: " + e.getMessage(), "DB_DELETE_ERROR", e);
        }
    }

    public boolean existsById(String id) {
        String sql = "SELECT 1 FROM films WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new AppException("Gagal memeriksa keberadaan film: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    private Film mapRow(ResultSet rs) throws SQLException {
        return new Film(
                rs.getString("id"),
                rs.getString("title"),
                rs.getString("genre"),
                rs.getInt("duration_minutes"),
                rs.getString("synopsis"),
                AgeRating.fromString(rs.getString("age_rating")),
                FilmStatus.fromString(rs.getString("status")),
                rs.getString("poster_url")
        );
    }
}
