package ru.fa.finance.service;

import ru.fa.finance.model.Transaction;

import java.math.BigDecimal;
import java.util.List;

public class TransactionCalculator {

    public BigDecimal calculateTotalImpact(
            Transaction[] transactions
    ) {
        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            total = total.add(transaction.balanceImpact());
        }

        return total;
    }

    public BigDecimal calculateTotalImpact(
            List<? extends Transaction> transactions
    ) {
        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            total = total.add(transaction.balanceImpact());
        }

        return total;
    }
}