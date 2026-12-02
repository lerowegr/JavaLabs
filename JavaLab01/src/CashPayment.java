public class CashPayment extends Payment {

    public CashPayment(double amount) {
        super(amount);
    }

    @Override
    public double calculateCommission() {
        return 0.0;
    }
}