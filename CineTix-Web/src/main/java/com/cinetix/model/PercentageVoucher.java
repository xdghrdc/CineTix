package main.java.com.cinetix.model;

public class PercentageVoucher extends Voucher {
    private double percent;
    private double maxDiscount;

    public PercentageVoucher(String code, double minSpend, double percent, double maxDiscount) {
        super(code, minSpend);
        this.percent = percent;
        this.maxDiscount = maxDiscount;
    }
    
    @Override
    public double calculateDiscount(double subtotal) {
        if (!isValidFor(subtotal)) {
            return 0;
        }
        double discount = subtotal * percent / 100;
        
        return Math.min(discount, maxDiscount);
    }
}
