public class CardPayment extends Payment {

    public CardPayment(double amount) {
        super(amount);
    }

    @Override
    public double calculateCommission() {
        return getAmount() * 0.02;
    }
}