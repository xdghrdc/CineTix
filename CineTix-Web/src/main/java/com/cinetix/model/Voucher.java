package main.java.com.cinetix.model;

public abstract class Voucher implements Identifiable, Discountable {
    private String code;
    private double minSpend;
    private boolean active;

    public Voucher(String code, double minSpend) {
        this.code = code;
        this.minSpend = minSpend;
        this.active = true;
    }

    public boolean isValidFor(double subtotal) {
        return active && subtotal >= minSpend;
    }

    @Override
    public String getId() {
        return code;
    }

    public double getMinSpend() {
        return minSpend;
    }
    
    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
    
    @Override
    public abstract double calculateDiscount(double subtotal);
}
