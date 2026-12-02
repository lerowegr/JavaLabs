public class CashTransaction extends Transaction {

    public CashTransaction(double amount) {
        super(amount);
    }

    @Override
    public double calculateCommission() {
        return 0;
    }
}