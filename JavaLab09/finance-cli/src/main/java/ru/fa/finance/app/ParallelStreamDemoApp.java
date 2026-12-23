
package ru.fa.finance.app;

import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.TransactionSampleData;

import java.math.BigDecimal;
import java.util.List;

public class ParallelStreamDemoApp {

    public static void main(String[] args) {
        List<Transaction> transactions = TransactionSampleData.createTransactions();

        System.out.println("Последовательный поток:");

        transactions.stream() // Источник
                .filter(t -> t instanceof ExpenseTransaction) // Промежуточная
                .forEach(t -> System.out.println(
                        t.getDescription() + " | "
                                + Thread.currentThread().getName()
                )); // Терминальная

        System.out.println("\nПараллельный поток:");

        transactions.parallelStream() // Источник
                .filter(t -> t instanceof ExpenseTransaction) // Промежуточная
                .forEach(t -> System.out.println(
                        t.getDescription() + " | "
                                + Thread.currentThread().getName()
                )); // Терминальная

        BigDecimal total1 = transactions.stream() // Источник
                .filter(t -> t instanceof ExpenseTransaction) // Промежуточная
                .map(Transaction::getAmount) // Промежуточная
                .reduce(BigDecimal.ZERO, BigDecimal::add); // Терминальная

        BigDecimal total2 = transactions.parallelStream() // Источник
                .filter(t -> t instanceof ExpenseTransaction) // Промежуточная
                .map(Transaction::getAmount) // Промежуточная
                .reduce(BigDecimal.ZERO, BigDecimal::add); // Терминальная

        System.out.println("\nСумма расходов:");
        System.out.println("stream: " + total1);
        System.out.println("parallelStream: " + total2);
        System.out.println("Результаты совпадают: " + (total1.compareTo(total2) == 0));
    }
}