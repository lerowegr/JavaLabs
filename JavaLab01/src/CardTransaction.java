public class CardTransaction extends Transaction {

    public CardTransaction(double amount) {
        super(amount);
    }

    @Override
    public double calculateCommission() {
        return getAmount() * 0.02;
    }
}