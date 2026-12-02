package ru.fa.finance.model;

import java.math.BigDecimal;

public class Wallet {

    private final String name;
    private BigDecimal balance;

    public Wallet(String name, BigDecimal balance) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Название кошелька не должно быть пустым"
            );
        }

        if (balance == null ||
                balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Начальный баланс не может быть отрицательным"
            );
        }

        this.name = name;
        this.balance = balance;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void deposit(BigDecimal amount) {
        validateAmount(amount);
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        validateAmount(amount);

        if (balance.compareTo(amount) < 0) {
            throw new IllegalArgumentException(
                    "Недостаточно средств"
            );
        }

        balance = balance.subtract(amount);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Сумма должна быть больше нуля"
            );
        }
    }

    @Override
    public String toString() {
        return name + ": " + balance;
    }
}