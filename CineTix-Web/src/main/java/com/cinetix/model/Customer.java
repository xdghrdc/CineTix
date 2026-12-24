package main.java.com.cinetix.model;

import main.java.com.cinetix.exception.AppException;

public class Customer extends User {
    private double walletBalance;

    public Customer(String id, String name, String email, String password, double walletBalance) {
        super(id, name, email, password);
        this.walletBalance = walletBalance;
    }

    public double getWalletBalance() {
        return walletBalance;
    }

    public void setWalletBalance(double walletBalance) {
        this.walletBalance = walletBalance;
    }

    public void topUp(double amount) throws AppException {
        if (amount <= 0) {
            throw new AppException("Nominal top-up harus lebih besar dari Rp0.");
        }
        this.walletBalance += amount;
    }

    public void deductBalance(double amount) throws AppException {
        if (amount <= 0) {
            throw new AppException("Nominal pembayaran tidak valid (Rp0 atau negatif).");
        }
        if(this.walletBalance < amount) {
            throw new AppException("Saldo tidak cukup untuk melakukan pembayaran. Saldo saat ini: Rp" + this.walletBalance);
        }
        this.walletBalance -= amount;
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}
