package ru.fa.finance.cli;

import ru.fa.finance.service.StreamTransactionAnalytics;
import ru.fa.finance.service.TransactionSampleData;
import ru.fa.finance.service.TransactionCalculator;

public class Main {
    public static void main(String[] args) {
        var transactions = TransactionSampleData.createTransactions();
        var analytics = new StreamTransactionAnalytics();

        System.out.println("Finance Tracker");
        System.out.println("Модуль: " + Main.class.getModule().getName());
        System.out.println("Транзакций: " + transactions.size());
        System.out.println("Расходы: " + analytics.totalExpenses(transactions));
        System.out.println("Влияние на баланс: " + new TransactionCalculator().calculateTotalImpact(transactions));
    }
}
