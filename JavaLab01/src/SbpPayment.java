public class SbpPayment extends Payment {

    public SbpPayment(double amount) {
        super(amount);
    }

    @Override
    public double calculateCommission() {
        return getAmount() * 0.01;
    }
}