public class CryptoPayment extends Payment {

    public CryptoPayment(double amount) {
        super(amount);
    }

    @Override
    public double calculateCommission() {
        return getAmount() * 0.015;
    }
}