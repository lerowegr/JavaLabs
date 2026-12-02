package ru.fa.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public abstract class Transaction {

    private final UUID id;
    private final LocalDate date;
    private final BigDecimal amount;

    protected Transaction(
            UUID id,
            LocalDate date,
            BigDecimal amount
    ) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "Идентификатор не должен быть null"
            );
        }

        if (date == null) {
            throw new IllegalArgumentException(
                    "Дата не должна быть null"
            );
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Сумма должна быть больше нуля"
            );
        }

        this.id = id;
        this.date = date;
        this.amount = amount;
    }

    public final UUID getId() {
        return id;
    }

    public final LocalDate getDate() {
        return date;
    }

    public final BigDecimal getAmount() {
        return amount;
    }

    public abstract BigDecimal balanceImpact();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Transaction other)) {
            return false;
        }

        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "%s{id=%s, date=%s, amount=%s}"
                .formatted(
                        getClass().getSimpleName(),
                        id,
                        date,
                        amount
                );
    }
}