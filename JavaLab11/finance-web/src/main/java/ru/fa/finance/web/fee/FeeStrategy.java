package ru.fa.finance.web.fee;

import java.math.BigDecimal;
import ru.fa.finance.model.Transaction;

public interface FeeStrategy {
    BigDecimal calculate(Transaction transaction);
}
