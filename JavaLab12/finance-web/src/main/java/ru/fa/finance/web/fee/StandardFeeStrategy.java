package ru.fa.finance.web.fee;

import java.math.BigDecimal;
import java.math.RoundingMode;
import ru.fa.finance.model.Transaction;

public class StandardFeeStrategy implements FeeStrategy {
    private static final BigDecimal RATE = new BigDecimal("0.01");

    @Override
    public BigDecimal calculate(Transaction transaction) {
        return transaction.getAmount().multiply(RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
