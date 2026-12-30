package com.cinetix.model;

/**
 * Implementasi pembayaran menggunakan saldo E-Wallet Customer.
 */
public class EWalletPayment extends Payment {
    private final Customer customer;

    public EWalletPayment(String bookingId, double amount, Customer customer) {
        super(bookingId, amount);
        this.customer = customer;
    }

    @Override
    public boolean pay() {
        // Hindari memanggil pay() dua kali pada objek yang sama
        if (isAlreadyProcessed()) {
            return false;
        }
        if (customer == null || amount <= 0) {
            markFailed();
            return false;
        }
        if (customer.deductBalance(amount)) {
            markSuccess();
            return true;
        }
        markFailed();
        return false;
    }

    @Override
    public String getMethodName() {
        return Payment.METHOD_EWALLET;
    }

    public double getRemainingBalance() {
        if (customer == null) {
            return 0.0;
        }
        return customer.getWalletBalance();
    }

    public Customer getCustomer() {
        return customer;
    }
}
