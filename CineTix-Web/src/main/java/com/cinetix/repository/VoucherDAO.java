package com.cinetix.repository;

import com.cinetix.exception.AppException;
import com.cinetix.model.FixedVoucher;
import com.cinetix.model.PercentageVoucher;
import com.cinetix.model.Voucher;
import com.cinetix.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class VoucherDAO {
    public Optional<Voucher> findById(String code) {
        String sql = "SELECT * FROM vouchers WHERE code = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Voucher voucher;
                if ("PERCENTAGE".equalsIgnoreCase(rs.getString("voucher_type"))) {
                    voucher = new PercentageVoucher(rs.getString("code"), rs.getDouble("min_purchase"),
                            rs.getDouble("discount_value"), rs.getDouble("max_discount"));
                } else {
                    voucher = new FixedVoucher(rs.getString("code"), rs.getDouble("min_purchase"),
                            rs.getDouble("discount_value"));
                }
                voucher.setActive(rs.getBoolean("is_active"));
                return Optional.of(voucher);
            }
        } catch (SQLException e) {
            throw new AppException("Gagal membaca voucher: " + e.getMessage(), "DB_ERROR");
        }
    }
}
