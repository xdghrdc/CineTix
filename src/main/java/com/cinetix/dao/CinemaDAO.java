package com.cinetix.dao;

import com.cinetix.config.DBConnection;
import com.cinetix.exception.AppException;
import com.cinetix.model.Cinema;
import com.cinetix.model.Studio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * DAO/Repository untuk operasi CRUD tabel cinemas pada MySQL (Shabrina/Sasa).
 * Kolom tabel sesuai ERD: id, name, city, address.
 * Memuat daftar Studio milik masing-masing Cinema melalui StudioDAO.
 */
public class CinemaDAO {

    private static final String SELECT_COLUMNS = "id, name, city, address";
    private final StudioDAO studioDAO;

    public CinemaDAO() {
        this(new StudioDAO());
    }

    public CinemaDAO(StudioDAO studioDAO) {
        this.studioDAO = studioDAO;
    }

    public void save(Cinema cinema) {
        if (existsById(cinema.getId())) {
            update(cinema);
        } else {
            insert(cinema);
        }
    }

    public boolean insert(Cinema cinema) {
        String sql = "INSERT INTO cinemas (" + SELECT_COLUMNS + ") VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cinema.getId());
            ps.setString(2, cinema.getName());
            ps.setString(3, cinema.getCity());
            ps.setString(4, cinema.getAddress());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Gagal menambahkan bioskop ke database: " + e.getMessage(), "DB_INSERT_ERROR", e);
        }
    }

    public boolean update(Cinema cinema) {
        String sql = "UPDATE cinemas SET name = ?, city = ?, address = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cinema.getName());
            ps.setString(2, cinema.getCity());
            ps.setString(3, cinema.getAddress());
            ps.setString(4, cinema.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Gagal memperbarui data bioskop: " + e.getMessage(), "DB_UPDATE_ERROR", e);
        }
    }

    public Optional<Cinema> findById(String id) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM cinemas WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cinema cinema = mapRowWithoutStudios(rs);
                    for (Studio studio : studioDAO.findByCinemaId(cinema.getId())) {
                        cinema.addStudio(studio);
                    }
                    return Optional.of(cinema);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new AppException("Gagal mencari bioskop berdasarkan ID: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    public List<Cinema> findAll() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM cinemas ORDER BY city ASC, name ASC";
        List<Cinema> cinemas = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cinemas.add(mapRowWithoutStudios(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Gagal mengambil daftar bioskop: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }

        attachStudios(cinemas);
        return cinemas;
    }

    public List<Cinema> findByCity(String city) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM cinemas WHERE LOWER(city) = LOWER(?) ORDER BY name ASC";
        List<Cinema> cinemas = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, city.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cinemas.add(mapRowWithoutStudios(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Gagal memfilter bioskop berdasarkan kota: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }

        attachStudios(cinemas);
        return cinemas;
    }

    public List<String> findAllCities() {
        String sql = "SELECT DISTINCT city FROM cinemas ORDER BY city ASC";
        List<String> cities = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cities.add(rs.getString("city"));
            }
            return cities;
        } catch (SQLException e) {
            throw new AppException("Gagal mengambil daftar kota bioskop: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    public boolean deleteById(String id) {
        String sql = "DELETE FROM cinemas WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Gagal menghapus bioskop: " + e.getMessage(), "DB_DELETE_ERROR", e);
        }
    }

    public boolean existsById(String id) {
        String sql = "SELECT 1 FROM cinemas WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new AppException("Gagal memeriksa keberadaan bioskop: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    private void attachStudios(List<Cinema> cinemas) {
        if (cinemas.isEmpty()) {
            return;
        }
        Map<String, Cinema> cinemaMap = new HashMap<>();
        for (Cinema cinema : cinemas) {
            cinemaMap.put(cinema.getId(), cinema);
        }
        for (Studio studio : studioDAO.findAll()) {
            Cinema owner = cinemaMap.get(studio.getCinemaId());
            if (owner != null) {
                owner.addStudio(studio);
            }
        }
    }

    private Cinema mapRowWithoutStudios(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String fullName = rs.getString("name");
        String city = rs.getString("city");
        String address = rs.getString("address");

        String chainName = fullName;
        String branchName = fullName;
        if (fullName != null) {
            int firstSpace = fullName.trim().indexOf(' ');
            if (firstSpace > 0 && firstSpace < fullName.trim().length() - 1) {
                chainName = fullName.trim().substring(0, firstSpace);
                branchName = fullName.trim().substring(firstSpace + 1).trim();
            }
        }
        return new Cinema(id, chainName, branchName, city, address);
    }
}
