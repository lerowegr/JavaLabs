package ru.fa.finance.service;

import ru.fa.finance.model.Transaction;

import java.util.List;

public class TransactionPrinter {

    public void print(Transaction transaction) {
        System.out.println(
                transaction.getClass().getSimpleName()
                        + " | " + transaction.getDate()
                        + " | " + transaction.getCategory().getName()
                        + " | сумма: " + transaction.getAmount()
                        + " | влияние: " + transaction.balanceImpact()
        );
    }

    public void print(Transaction[] transactions) {
        for (Transaction transaction : transactions) {
            print(transaction);
        }
    }

    public void print(List<? extends Transaction> transactions) {
        for (Transaction transaction : transactions) {
            print(transaction);
        }
    }
}