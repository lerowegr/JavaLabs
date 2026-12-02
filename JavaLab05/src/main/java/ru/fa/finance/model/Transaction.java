package ru.fa.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public abstract class Transaction implements Identifiable<UUID> {

    private final UUID id;
    private final LocalDate date;
    private final BigDecimal amount;
    private final Category category;

    protected Transaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category
    ) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "UUID не должен быть null"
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

        if (category == null) {
            throw new IllegalArgumentException(
                    "Категория не должна быть null"
            );
        }

        this.id = id;
        this.date = date;
        this.amount = amount;
        this.category = category;
    }

    protected Transaction(
            UUID id,
            LocalDate date,
            BigDecimal amount
    ) {
        this(
                id,
                date,
                amount,
                new Category("Без категории")
        );
    }

    @Override
    public final UUID getId() {
        return id;
    }

    public final LocalDate getDate() {
        return date;
    }

    public final BigDecimal getAmount() {
        return amount;
    }

    public final Category getCategory() {
        return category;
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
        return getClass().getSimpleName()
                + "{id=" + id
                + ", date=" + date
                + ", amount=" + amount
                + ", category=" + category
                + "}";
    }
}