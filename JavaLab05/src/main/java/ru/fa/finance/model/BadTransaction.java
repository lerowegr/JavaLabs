package ru.fa.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class BadTransaction extends Transaction {

    public BadTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount
    ) {
        super(
                id,
                date,
                amount,
                new Category("Тестовая ошибка")
        );
    }

    @Override
    public BigDecimal balanceImpact() {
        throw new IllegalStateException(
                "Тестовая внутренняя ошибка транзакции"
        );
    }
}