package main.java.com.cinetix.service;

import main.java.com.cinetix.exception.AppException;
import main.java.com.cinetix.model.Customer;
import main.java.com.cinetix.model.User;
import main.java.com.cinetix.repository.UserDAO;

import java.sql.SQLException;
import java.util.UUID;

public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public User login(String email, String password) throws AppException {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new AppException("Email dan password wajib diisi.");
        }

        try {
            User user = userDAO.findByEmail(email.trim());
            if (user == null || !user.getPassword().equals(password)) {
                throw new AppException("Email atau password salah.");
            }
            return user;
        } catch (SQLException e) {
            throw new AppException("Terjadi kesalahan database saat login: " + e.getMessage(), e);
        }
    }

    public Customer register(String name, String email, String password) throws AppException {
        if (name == null || name.trim().isEmpty()) {
            throw new AppException("Nama lengkap wajib diisi.");
        }
        if (email == null || !email.contains("@")) {
            throw new AppException("Format email tidak valid.");
        }
        if (password == null || password.length() < 6) {
            throw new AppException("Password minimal 6 karakter.");
        }

        try {
            if (userDAO.findByEmail(email.trim()) != null) {
                throw new AppException("Email sudah terdaftar. Silakan gunakan email lain.");
            }

            // Generate ID unik singkat, contoh: USR-A1B2C3
            String newId = "USR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            Customer newCustomer = new Customer(newId, name.trim(), email.trim(), password, 0.0);

            boolean saved = userDAO.save(newCustomer);
            if (!saved) {
                throw new AppException("Gagal menyimpan data pengguna baru.");
            }
            return newCustomer;
        } catch (SQLException e) {
            throw new AppException("Terjadi kesalahan database saat registrasi: " + e.getMessage(), e);
        }
    }

    public void topUpWallet(Customer customer, double amount) throws AppException {
        customer.topUp(amount);
        try {
            boolean updated = userDAO.updateWalletBalance(customer.getId(), customer.getWalletBalance());
            if (!updated) {
                throw new AppException("Gagal memperbarui saldo di database.");
            }
        } catch (SQLException e) {
            throw new AppException("Terjadi kesalahan database saat top-up: " + e.getMessage(), e);
        }
    }
}