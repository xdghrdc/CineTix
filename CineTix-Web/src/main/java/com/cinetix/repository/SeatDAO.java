package com.cinetix.repository;

import com.cinetix.model.*;
import com.cinetix.util.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class SeatDAO {
    public List<Seat> findByStudio(String studioId) throws SQLException {
        String sql = "SELECT id, seat_code, seat_type FROM seats WHERE studio_id = ? "
                   + "ORDER BY LEFT(seat_code,1), CAST(SUBSTRING(seat_code,2) AS UNSIGNED)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studioId);
            try (ResultSet r = ps.executeQuery()) {
                List<Seat> list = new ArrayList<>();
                while (r.next()) {
                    list.add("SWEETBOX".equalsIgnoreCase(r.getString(3))
                        ? new SweetboxSeat(r.getString(1), r.getString(2))
                        : new RegularSeat(r.getString(1), r.getString(2)));
                }
                return list;
            }
        }
    }

    public Set<String> findBookedCodes(String scheduleId) throws SQLException {
        String sql = "SELECT se.seat_code FROM bookings b JOIN seats se ON se.id = b.seat_id "
                   + "WHERE b.schedule_id = ? AND b.status <> 'CANCELLED'";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, scheduleId);
            try (ResultSet r = ps.executeQuery()) {
                Set<String> codes = new HashSet<>();
                while (r.next()) codes.add(r.getString(1));
                return codes;
            }
        }
    }
}
