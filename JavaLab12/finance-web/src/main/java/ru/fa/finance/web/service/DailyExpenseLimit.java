package ru.fa.finance.web.service;

import java.math.BigDecimal;
import java.util.List;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;

final class DailyExpenseLimit {
    private final BigDecimal amount;

    DailyExpenseLimit(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Daily expense limit must be positive");
        }
        this.amount = amount;
    }

    void check(ExpenseTransaction expense, List<Transaction> existingTransactions) {
        BigDecimal spent = existingTransactions.stream()
                .filter(ExpenseTransaction.class::isInstance)
                .filter(existing -> existing.getDate().equals(expense.getDate()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (spent.add(expense.getAmount()).compareTo(amount) > 0) {
            throw new IllegalArgumentException("Daily expense limit exceeded");
        }
    }
}
