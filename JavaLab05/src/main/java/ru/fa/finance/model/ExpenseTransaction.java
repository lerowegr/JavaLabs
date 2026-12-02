package ru.fa.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class ExpenseTransaction extends Transaction {

    public ExpenseTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category
    ) {
        super(id, date, amount, category);
    }

    public ExpenseTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount
    ) {
        super(id, date, amount);
    }

    @Override
    public BigDecimal balanceImpact() {
        return getAmount().negate();
    }
}