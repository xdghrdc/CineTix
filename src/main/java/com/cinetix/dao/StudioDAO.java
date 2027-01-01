package com.cinetix.dao;

import com.cinetix.config.DBConnection;
import com.cinetix.exception.AppException;
import com.cinetix.model.PremiumStudio;
import com.cinetix.model.RegularStudio;
import com.cinetix.model.Studio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO/Repository untuk operasi CRUD tabel studios pada MySQL (Shabrina/Sasa).
 * Kolom tabel sesuai ERD: id, cinema_id, name, studio_type, capacity.
 * Mengembalikan subclass RegularStudio atau PremiumStudio secara polymorphic.
 */
public class StudioDAO {

    private static final String SELECT_COLUMNS =
            "id, cinema_id, name, studio_type, capacity";

    public void save(Studio studio) {
        if (existsById(studio.getId())) {
            update(studio);
        } else {
            insert(studio);
        }
    }

    public boolean insert(Studio studio) {
        if (studio.getCinemaId() == null || studio.getCinemaId().trim().isEmpty()) {
            throw new AppException("cinema_id wajib diisi sebelum menyimpan studio.", "INVALID_CINEMA_ID");
        }
        String sql = "INSERT INTO studios (" + SELECT_COLUMNS + ") VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studio.getId());
            ps.setString(2, studio.getCinemaId());
            ps.setString(3, studio.getName());
            ps.setString(4, studio.getStudioType());
            ps.setInt(5, studio.getCapacity());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Gagal menambahkan studio ke database: " + e.getMessage(), "DB_INSERT_ERROR", e);
        }
    }

    public boolean update(Studio studio) {
        String sql = "UPDATE studios SET cinema_id = ?, name = ?, studio_type = ?, capacity = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studio.getCinemaId());
            ps.setString(2, studio.getName());
            ps.setString(3, studio.getStudioType());
            ps.setInt(4, studio.getCapacity());
            ps.setString(5, studio.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Gagal memperbarui data studio: " + e.getMessage(), "DB_UPDATE_ERROR", e);
        }
    }

    public Optional<Studio> findById(String id) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM studios WHERE id = ?";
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
            throw new AppException("Gagal mencari studio berdasarkan ID: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    public List<Studio> findAll() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM studios ORDER BY cinema_id ASC, name ASC";
        List<Studio> studios = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                studios.add(mapRow(rs));
            }
            return studios;
        } catch (SQLException e) {
            throw new AppException("Gagal mengambil daftar studio: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    public List<Studio> findByCinemaId(String cinemaId) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM studios WHERE cinema_id = ? ORDER BY name ASC";
        List<Studio> studios = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cinemaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    studios.add(mapRow(rs));
                }
            }
            return studios;
        } catch (SQLException e) {
            throw new AppException("Gagal mengambil studio untuk bioskop " + cinemaId + ": " + e.getMessage(),
                    "DB_QUERY_ERROR", e);
        }
    }

    public boolean deleteById(String id) {
        String sql = "DELETE FROM studios WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Gagal menghapus studio: " + e.getMessage(), "DB_DELETE_ERROR", e);
        }
    }

    public boolean existsById(String id) {
        String sql = "SELECT 1 FROM studios WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new AppException("Gagal memeriksa keberadaan studio: " + e.getMessage(), "DB_QUERY_ERROR", e);
        }
    }

    private Studio mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String cinemaId = rs.getString("cinema_id");
        String name = rs.getString("name");
        String studioType = rs.getString("studio_type");
        int capacity = rs.getInt("capacity");
        int[] dims = Studio.deriveGridDimensions(capacity);

        if ("PREMIUM".equalsIgnoreCase(studioType)) {
            return new PremiumStudio(id, cinemaId, name, dims[0], dims[1]);
        }
        return new RegularStudio(id, cinemaId, name, dims[0], dims[1]);
    }
}
