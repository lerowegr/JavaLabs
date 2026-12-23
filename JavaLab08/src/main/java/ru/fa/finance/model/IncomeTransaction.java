
package ru.fa.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class IncomeTransaction extends Transaction {

    // Новый конструктор

    public IncomeTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category,
            String description
    ) {
        super(id, date, amount, category, description);
    }

    // Старый конструктор из ЛР №5

    public IncomeTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category
    ) {
        super(id, date, amount, category);
    }

    // Совместимость с предыдущими работами

    public IncomeTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount
    ) {
        super(id, date, amount);
    }

    @Override
    public BigDecimal balanceImpact() {
        return getAmount();
    }
}