public class Main {
    public static void main(String[] args) {

        Payment[] payments = {
                new CardPayment(10000),
                new SbpPayment(2500),
                new CashPayment(5000),
                new CryptoPayment(8000)
        };

        for (Payment payment : payments) {
            System.out.println(payment.calculateCommission());
        }
    }
}