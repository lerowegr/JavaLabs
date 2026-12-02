
package ru.fa.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class ExpenseTransaction extends Transaction {

    // Новый конструктор

    public ExpenseTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category,
            String description
    ) {
        super(id, date, amount, category, description);
    }

    // Старый конструктор

    public ExpenseTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category
    ) {
        super(id, date, amount, category);
    }

    // Совместимость с предыдущими работами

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