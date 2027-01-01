package com.cinetix.repository;

import com.cinetix.exception.AppException;
import com.cinetix.model.Booking;
import com.cinetix.model.BookingStatus;
import com.cinetix.model.Customer;
import com.cinetix.model.Schedule;
import com.cinetix.model.Seat;
import com.cinetix.model.User;
import com.cinetix.model.Voucher;
import com.cinetix.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/*
 * Tabel yang dipakai:
 *   bookings      (id VARCHAR PK, user_id, schedule_id, voucher_code NULL,
 *                  total_price, status, booking_date)
 *   booking_seats (booking_id, seat_id)  -- PK gabungan (booking_id, seat_id)
 */

public class BookingDAO {
    private final UserDAO userDAO;
    private final ScheduleDAO scheduleDAO;
    private final SeatDAO seatDAO;
    private final VoucherDAO voucherDAO;

    public BookingDAO() {
        this(new UserDAO(), new ScheduleDAO(), new SeatDAO(), new VoucherDAO());
    }

    public BookingDAO(UserDAO userDAO, ScheduleDAO scheduleDAO, SeatDAO seatDAO, VoucherDAO voucherDAO) {
        this.userDAO = userDAO;
        this.scheduleDAO = scheduleDAO;
        this.seatDAO = seatDAO;
        this.voucherDAO = voucherDAO;
    }

    public boolean save(Booking booking) {
        String sqlBooking =
                "INSERT INTO bookings "
              + "(id, user_id, schedule_id, voucher_code, total_price, status, booking_date) "
              + "VALUES (?, ?, ?, ?, ?, ?, ?) "
              + "ON DUPLICATE KEY UPDATE "
              + "voucher_code = VALUES(voucher_code), "
              + "total_price = VALUES(total_price), "
              + "status = VALUES(status)";
        String sqlSeat = "INSERT IGNORE INTO booking_seats (booking_id, seat_id) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlBooking)) {
                    ps.setString(1, booking.getBookingID());
                    ps.setString(2, booking.getCustomer().getId());
                    ps.setString(3, booking.getSchedule().getId());
                    if (booking.getVoucher() != null) {
                        ps.setString(4, booking.getVoucher().getId());
                    } else {
                        ps.setNull(4, Types.VARCHAR);
                    }
                    ps.setDouble(5, booking.getTotal());
                    ps.setString(6, booking.getStatus().name());
                    ps.setTimestamp(7, Timestamp.valueOf(booking.getCreatedAt()));
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlSeat)) {
                    for (Seat seat : booking.getSeats()) {
                        ps.setString(1, booking.getBookingID());
                        ps.setString(2, seat.getId());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AppException("Gagal menyimpan booking: " + e.getMessage(), "DB_ERROR");
        }
    }

    public void updateCustomerWallet(Customer customer) {
        String sql = "UPDATE users SET wallet_balance = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, customer.getWalletBalance());
            ps.setString(2, customer.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Gagal memperbarui saldo: " + e.getMessage(), "DB_ERROR");
        }
    }

    public Optional<Booking> findById(String id) {
        String sql = "SELECT * FROM bookings WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapRow(conn, rs));
            }
        } catch (SQLException e) {
            throw new AppException("Gagal membaca booking: " + e.getMessage(), "DB_ERROR");
        }
    }

    public List<Booking> findByCustomerId(String customerId) {
        return findMany("SELECT * FROM bookings WHERE user_id = ? ORDER BY booking_date DESC", customerId);
    }

    public List<Booking> findAll() {
        return findMany("SELECT * FROM bookings ORDER BY booking_date DESC", null);
    }

    private List<Booking> findMany(String sql, String param) {
        List<Booking> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(conn, rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Gagal membaca daftar booking: " + e.getMessage(), "DB_ERROR");
        }
        return result;
    }

    private Booking mapRow(Connection conn, ResultSet rs) throws SQLException {
        String bookingId = rs.getString("id");

        Customer customer = null;
        Optional<User> user = userDAO.findById(rs.getString("user_id"));
        if (user.isPresent() && user.get() instanceof Customer) {
            customer = (Customer) user.get();
        }

        Schedule schedule = scheduleDAO.findById(rs.getString("schedule_id")).orElse(null);

        Voucher voucher = null;
        String voucherCode = rs.getString("voucher_code");
        if (voucherCode != null) {
            voucher = voucherDAO.findById(voucherCode).orElse(null);
        }

        Timestamp ts = rs.getTimestamp("booking_date");

        return new Booking(
                bookingId,
                customer,
                schedule,
                findSeats(conn, bookingId),
                voucher,
                BookingStatus.valueOf(rs.getString("status")),
                rs.getDouble("total_price"),
                ts != null ? ts.toLocalDateTime() : null
        );
    }

    private List<Seat> findSeats(Connection conn, String bookingId) throws SQLException {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT seat_id FROM booking_seats WHERE booking_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    seatDAO.findById(rs.getString("seat_id")).ifPresent(seats::add);
                }
            }
        }
        return seats;
    }
}
