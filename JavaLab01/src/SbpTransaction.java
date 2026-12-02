public class SbpTransaction extends Transaction {

    public SbpTransaction(double amount) {
        super(amount);
    }

    @Override
    public double calculateCommission() {
        return getAmount() * 0.01;
    }
}