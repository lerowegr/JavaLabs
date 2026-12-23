
package ru.fa.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class CashbackTransaction extends Transaction {

    // Новый конструктор

    public CashbackTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category,
            String description
    ) {
        super(id, date, amount, category, description);
    }

    // Старый конструктор

    public CashbackTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category
    ) {
        super(id, date, amount, category);
    }

    // Совместимость с предыдущими работами

    public CashbackTransaction(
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