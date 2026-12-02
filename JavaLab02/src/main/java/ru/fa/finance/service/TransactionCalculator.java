package ru.fa.finance.service;

import ru.fa.finance.model.Transaction;
import ru.fa.finance.model.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class TransactionCalculator {

    public BigDecimal totalByType(
            List<Transaction> transactions,
            TransactionType type
    ) {
        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if (transaction.getType() == type) {
                total = total.add(transaction.getAmount());
            }
        }

        return total;
    }

    public BigDecimal balance(List<Transaction> transactions) {
        BigDecimal balance = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            balance = balance.add(transaction.signedAmount());
        }

        return balance;
    }

    public BigDecimal averageExpense(List<Transaction> transactions) {
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;

        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE) {
                sum = sum.add(transaction.getAmount());
                count++;
            }
        }

        if (count == 0) {
            return BigDecimal.ZERO;
        }

        return sum.divide(
                BigDecimal.valueOf(count),
                2,
                RoundingMode.HALF_UP
        );
    }
}