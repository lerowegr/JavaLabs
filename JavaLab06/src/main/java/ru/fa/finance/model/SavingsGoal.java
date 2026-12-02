package ru.fa.finance.model;

import java.math.BigDecimal;

public class SavingsGoal implements Identifiable<String> {

    private final String id;
    private final String name;
    private final BigDecimal targetAmount;

    public SavingsGoal(
            String id,
            String name,
            BigDecimal targetAmount
    ) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "Идентификатор цели не должен быть пустым"
            );
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Название цели не должно быть пустым"
            );
        }

        if (targetAmount == null ||
                targetAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Целевая сумма должна быть больше нуля"
            );
        }

        this.id = id;
        this.name = name;
        this.targetAmount = targetAmount;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    @Override
    public String toString() {
        return name + " | " + targetAmount;
    }
}