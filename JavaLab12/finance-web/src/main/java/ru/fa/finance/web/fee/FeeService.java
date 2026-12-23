package ru.fa.finance.web.fee;

import java.math.BigDecimal;
import ru.fa.finance.model.Transaction;

public class FeeService {
    private final FeeStrategy strategy;

    public FeeService(FeeStrategy strategy) {
        this.strategy = strategy;
    }

    public BigDecimal calculate(Transaction transaction) {
        return strategy.calculate(transaction);
    }
}
