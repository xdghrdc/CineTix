package main.java.com.cinetix.model;

public class FixedVoucher {
    private double amount;

    public FixedVoucher(String code, double minSpend, double amount) {
        super(code, minSpend);
        this.amount = amount;
    }
    
    @Override
    public double calculateDiscount(double subtotal) {
        if (!isValidFor(subtotal)) {
            return 0;
        }
                
        return Math.min(amount, subtotal);
    }
}
