package com.cinetix.dao;

import com.cinetix.config.DatabaseConnection;
import com.cinetix.exception.AppException;
import com.cinetix.model.Booking;
import com.cinetix.model.BookingPaymentInfo;
import com.cinetix.model.Customer;
import com.cinetix.model.DashboardStats;
import com.cinetix.model.EWalletPayment;
import com.cinetix.model.Payment;
import com.cinetix.model.PaymentRecord;
import com.cinetix.model.QRISPayment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

public class PaymentDAO {

    protected Connection openConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    public Optional<BookingPaymentInfo> findBookingForPayment(String bookingId) throws AppException {
        String sql = "SELECT b.id, b.user_id, u.name AS customer_name, b.schedule_id, "
                + "b.seat_id, st.seat_code, st.seat_type, b.voucher_code, b.status, "
                + "b.total_price, sc.base_price, b.booking_date, u.wallet_balance "
                + "FROM bookings b "
                + "JOIN users u ON u.id = b.user_id "
                + "JOIN schedules sc ON sc.id = b.schedule_id "
                + "JOIN seats st ON st.id = b.seat_id "
                + "WHERE b.id = ?";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Timestamp ts = rs.getTimestamp("booking_date");
                return Optional.of(new BookingPaymentInfo(
                        rs.getString("id"),
                        rs.getString("user_id"),
                        rs.getString("customer_name"),
                        rs.getString("schedule_id"),
                        rs.getString("seat_id"),
                        rs.getString("seat_code"),
                        rs.getString("seat_type"),
                        rs.getString("voucher_code"),
                        rs.getString("status"),
                        toDouble(rs.getBigDecimal("total_price")),
                        toDouble(rs.getBigDecimal("base_price")),
                        ts != null ? ts.toLocalDateTime() : null,
                        toDouble(rs.getBigDecimal("wallet_balance"))
                ));
            }
        } catch (SQLException e) {
            throw new AppException("Gagal membaca data booking untuk pembayaran.", "DB_ERROR", e);
        }
    }

    public double findCustomerBalance(String userId) throws AppException {
        String sql = "SELECT wallet_balance FROM users WHERE id = ? AND role = 'CUSTOMER'";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AppException("Data customer tidak ditemukan.", "CUSTOMER_NOT_FOUND");
                }
                return toDouble(rs.getBigDecimal("wallet_balance"));
            }
        } catch (SQLException e) {
            throw new AppException("Gagal membaca saldo customer.", "DB_ERROR", e);
        }
    }

    public boolean updateCustomerBalance(Connection conn, String userId, double amountToDeduct)
            throws SQLException {
        String sql = "UPDATE users SET wallet_balance = wallet_balance - ? "
                + "WHERE id = ? AND role = 'CUSTOMER' AND wallet_balance >= ?";
        BigDecimal amount = toDecimal(amountToDeduct);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, amount);
            ps.setString(2, userId);
            ps.setBigDecimal(3, amount);
            return ps.executeUpdate() == 1;
        }
    }

    public void upsertPayment(Connection conn, Payment payment) throws SQLException, AppException {
        String checkSql = "SELECT id, status FROM payments WHERE booking_id = ? FOR UPDATE";
        String existingStatus = null;
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, payment.getBookingId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existingStatus = rs.getString("status");
                }
            }
        }

        if (existingStatus == null) {
            String insertSql = "INSERT INTO payments (id, booking_id, method, amount, payment_date, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, payment.getId());
                ps.setString(2, payment.getBookingId());
                ps.setString(3, payment.getMethodName());
                ps.setBigDecimal(4, toDecimal(payment.getAmount()));
                ps.setTimestamp(5, Timestamp.valueOf(resolvePaymentDate(payment)));
                ps.setString(6, payment.getStatus());
                ps.executeUpdate();
            }
        } else if (Payment.STATUS_FAILED.equalsIgnoreCase(existingStatus)) {
            String updateSql = "UPDATE payments SET id = ?, method = ?, amount = ?, payment_date = ?, status = ? "
                    + "WHERE booking_id = ? AND status = 'FAILED'";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, payment.getId());
                ps.setString(2, payment.getMethodName());
                ps.setBigDecimal(3, toDecimal(payment.getAmount()));
                ps.setTimestamp(4, Timestamp.valueOf(resolvePaymentDate(payment)));
                ps.setString(5, payment.getStatus());
                ps.setString(6, payment.getBookingId());
                if (ps.executeUpdate() != 1) {
                    throw new AppException("Gagal memperbarui data pembayaran sebelumnya.", "PAYMENT_CONFLICT");
                }
            }
        } else {
            throw new AppException("Sudah terdapat pembayaran SUCCESS untuk booking ini.", "ALREADY_PAID");
        }
    }

    public boolean updateBookingStatus(Connection conn, String bookingId, String newStatus)
            throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE id = ? AND status = 'PENDING'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, bookingId);
            return ps.executeUpdate() == 1;
        }
    }

    public Optional<PaymentRecord> findPaymentById(String paymentId) throws AppException {
        String sql = "SELECT id, booking_id, method, amount, payment_date, status "
                + "FROM payments WHERE id = ?";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapPaymentRecord(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Gagal membaca data pembayaran.", "DB_ERROR", e);
        }
    }

    public Optional<PaymentRecord> findPaymentByBookingId(String bookingId) throws AppException {
        String sql = "SELECT id, booking_id, method, amount, payment_date, status "
                + "FROM payments WHERE booking_id = ?";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapPaymentRecord(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Gagal memeriksa pembayaran booking.", "DB_ERROR", e);
        }
    }

    public double getTotalRevenue() throws AppException {
        try (Connection conn = openConnection()) {
            return queryTotalRevenue(conn);
        } catch (SQLException e) {
            throw new AppException("Gagal menghitung total revenue.", "DB_ERROR", e);
        }
    }

    public int getSuccessfulTransactionCount() throws AppException {
        try (Connection conn = openConnection()) {
            return querySuccessfulTransactionCount(conn);
        } catch (SQLException e) {
            throw new AppException("Gagal menghitung jumlah transaksi berhasil.", "DB_ERROR", e);
        }
    }

    public int getPaidBookingCount() throws AppException {
        try (Connection conn = openConnection()) {
            return queryPaidBookingCount(conn);
        } catch (SQLException e) {
            throw new AppException("Gagal menghitung jumlah booking PAID.", "DB_ERROR", e);
        }
    }

    public DashboardStats getDashboardStats() throws AppException {
        try (Connection conn = openConnection()) {
            return new DashboardStats(
                    queryTotalRevenue(conn),
                    querySuccessfulTransactionCount(conn),
                    queryPaidBookingCount(conn)
            );
        } catch (SQLException e) {
            throw new AppException("Gagal mengambil statistik dashboard penjualan.", "DB_ERROR", e);
        }
    }

    public Payment processEWalletTransaction(String bookingId, String loggedInUserId)
            throws AppException {
        Connection conn = null;
        try {
            conn = openConnection();
            conn.setAutoCommit(false);

            BookingRow booking = lockAndFindBooking(conn, bookingId);
            validateBookingEligibleForPayment(conn, booking, loggedInUserId);

            Customer freshCustomer = lockAndFindCustomer(conn, loggedInUserId);
            double dbAmount = booking.totalPrice;
            EWalletPayment payment = new EWalletPayment(bookingId, dbAmount, freshCustomer);

            if (!payment.pay()) {
                upsertPayment(conn, payment);
                conn.commit();
                return payment;
            }

            if (!updateCustomerBalance(conn, loggedInUserId, dbAmount)) {
                DatabaseConnection.rollbackQuietly(conn);
                throw new AppException("Saldo tidak mencukupi untuk menyelesaikan pembayaran.", "INSUFFICIENT_BALANCE");
            }

            finalizePaidBooking(conn, payment, bookingId);
            conn.commit();
            return payment;
        } catch (AppException e) {
            DatabaseConnection.rollbackQuietly(conn);
            throw e;
        } catch (SQLException e) {
            DatabaseConnection.rollbackQuietly(conn);
            throw new AppException("Terjadi kesalahan transaksi pembayaran E-Wallet.", "TRANSACTION_ERROR", e);
        } catch (RuntimeException e) {
            DatabaseConnection.rollbackQuietly(conn);
            throw new AppException("Kesalahan tidak terduga saat memproses pembayaran E-Wallet.", "TRANSACTION_ERROR", e);
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
    }

    public Payment processQRISTransaction(
            String bookingId,
            String loggedInUserId,
            QRISPayment qrisPayment) throws AppException {
        if (qrisPayment == null) {
            throw new AppException("Objek pembayaran QRIS tidak boleh null.", "INVALID_PAYMENT");
        }
        Connection conn = null;
        try {
            conn = openConnection();
            conn.setAutoCommit(false);

            BookingRow booking = lockAndFindBooking(conn, bookingId);
            validateBookingEligibleForPayment(conn, booking, loggedInUserId);

            if (!bookingId.equals(qrisPayment.getBookingId())
                    || Math.abs(qrisPayment.getAmount() - booking.totalPrice) > 0.001) {
                DatabaseConnection.rollbackQuietly(conn);
                throw new AppException("Nominal atau ID booking tidak sesuai dengan database.", "AMOUNT_MISMATCH");
            }

            if (!qrisPayment.isConfirmed()) {
                DatabaseConnection.rollbackQuietly(conn);
                throw new AppException("Pembayaran QRIS belum dikonfirmasi oleh customer.", "QRIS_NOT_CONFIRMED");
            }

            if (!qrisPayment.pay()) {
                upsertPayment(conn, qrisPayment);
                conn.commit();
                return qrisPayment;
            }

            finalizePaidBooking(conn, qrisPayment, bookingId);
            conn.commit();
            return qrisPayment;
        } catch (AppException e) {
            DatabaseConnection.rollbackQuietly(conn);
            throw e;
        } catch (SQLException e) {
            DatabaseConnection.rollbackQuietly(conn);
            throw new AppException("Terjadi kesalahan transaksi pembayaran QRIS.", "TRANSACTION_ERROR", e);
        } catch (RuntimeException e) {
            DatabaseConnection.rollbackQuietly(conn);
            throw new AppException("Kesalahan tidak terduga saat memproses pembayaran QRIS.", "TRANSACTION_ERROR", e);
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
    }

    private void finalizePaidBooking(Connection conn, Payment payment, String bookingId)
            throws SQLException, AppException {
        upsertPayment(conn, payment);
        if (!updateBookingStatus(conn, bookingId, Booking.STATUS_PAID)) {
            throw new AppException("Status booking gagal diubah menjadi PAID.", "BOOKING_UPDATE_FAILED");
        }
    }

    private double queryTotalRevenue(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total_revenue "
                + "FROM payments WHERE status = 'SUCCESS'";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? toDouble(rs.getBigDecimal("total_revenue")) : 0.0;
        }
    }

    private int querySuccessfulTransactionCount(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) AS trx_count FROM payments WHERE status = 'SUCCESS'";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("trx_count") : 0;
        }
    }

    private int queryPaidBookingCount(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) AS paid_count FROM bookings WHERE status = 'PAID'";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("paid_count") : 0;
        }
    }

    private BookingRow lockAndFindBooking(Connection conn, String bookingId)
            throws SQLException, AppException {
        String sql = "SELECT id, user_id, status, total_price FROM bookings WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AppException("Booking dengan ID " + bookingId + " tidak ditemukan.", "BOOKING_NOT_FOUND");
                }
                return new BookingRow(
                        rs.getString("id"),
                        rs.getString("user_id"),
                        rs.getString("status"),
                        toDouble(rs.getBigDecimal("total_price"))
                );
            }
        }
    }

    private void validateBookingEligibleForPayment(
            Connection conn,
            BookingRow booking,
            String loggedInUserId) throws SQLException, AppException {
        if (loggedInUserId == null || !loggedInUserId.equals(booking.userId)) {
            throw new AppException("Anda tidak berhak membayar booking milik customer lain.", "FORBIDDEN_BOOKING");
        }
        if (Booking.STATUS_PAID.equalsIgnoreCase(booking.status)) {
            throw new AppException("Booking ini sudah dibayar sebelumnya.", "ALREADY_PAID");
        }
        if (!Booking.STATUS_PENDING.equalsIgnoreCase(booking.status)) {
            throw new AppException("Booking tidak dapat dibayar karena berstatus " + booking.status + ".", "INVALID_STATUS");
        }
        if (existsSuccessfulPayment(conn, booking.id)) {
            throw new AppException("Sudah terdapat pembayaran SUCCESS untuk booking ini.", "ALREADY_PAID");
        }
    }

    private boolean existsSuccessfulPayment(Connection conn, String bookingId) throws SQLException {
        String sql = "SELECT 1 FROM payments WHERE booking_id = ? AND status = 'SUCCESS' LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Customer lockAndFindCustomer(Connection conn, String userId)
            throws SQLException, AppException {
        String sql = "SELECT id, name, email, password, wallet_balance "
                + "FROM users WHERE id = ? AND role = 'CUSTOMER' FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AppException("Customer tidak ditemukan.", "CUSTOMER_NOT_FOUND");
                }
                return new Customer(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        toDouble(rs.getBigDecimal("wallet_balance"))
                );
            }
        }
    }

    private PaymentRecord mapPaymentRecord(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("payment_date");
        LocalDateTime paymentDate = ts != null ? ts.toLocalDateTime() : null;
        return new PaymentRecord(
                rs.getString("id"),
                rs.getString("booking_id"),
                rs.getString("method"),
                toDouble(rs.getBigDecimal("amount")),
                paymentDate,
                rs.getString("status")
        );
    }

    private LocalDateTime resolvePaymentDate(Payment payment) {
        return payment.getPaymentDate() != null ? payment.getPaymentDate() : LocalDateTime.now();
    }

    private BigDecimal toDecimal(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    private double toDouble(BigDecimal value) {
        return value != null ? value.doubleValue() : 0.0;
    }

    private static final class BookingRow {
        private final String id;
        private final String userId;
        private final String status;
        private final double totalPrice;

        private BookingRow(String id, String userId, String status, double totalPrice) {
            this.id = id;
            this.userId = userId;
            this.status = status;
            this.totalPrice = totalPrice;
        }
    }
}
