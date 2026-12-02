package ru.fa.finance.service;

import ru.fa.finance.model.Transaction;

import java.time.format.DateTimeFormatter;

public class TransactionPrinter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public String format(Transaction transaction) {
        return String.format(
                "%d | %s | %s | %s | %s | %s",
                transaction.getId(),
                transaction.getDate().format(DATE_FORMAT),
                transaction.getType(),
                transaction.getCategory().getName(),
                transaction.getAmount().toPlainString(),
                transaction.getDescription()
        );
    }

    public void print(Transaction transaction) {
        System.out.println(format(transaction));
    }
}