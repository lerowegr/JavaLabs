package ru.fa.finance.service;

import ru.fa.finance.model.Transaction;

public class TransactionPrinter {

    public void print(Transaction transaction) {
        System.out.printf(
                "%s | %s | сумма: %s | влияние на баланс: %s%n",
                transaction.getClass().getSimpleName(),
                transaction.getDate(),
                transaction.getAmount(),
                transaction.balanceImpact()
        );
    }

    public void print(Transaction[] transactions) {
        for (Transaction transaction : transactions) {
            print(transaction);
        }
    }
}