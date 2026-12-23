
package ru.fa.finance.app;

import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.TransactionSampleData;

import java.util.List;
import java.util.stream.Stream;

public class LazyStreamDemoApp {

    public static void main(String[] args) {
        List<Transaction> transactions = TransactionSampleData.createTransactions();

        System.out.println("Создание потока:");

        Stream<Transaction> stream = transactions.stream() // Источник
                .filter(t -> { // Промежуточная операция
                    System.out.println("filter: " + t.getId());
                    return t instanceof ExpenseTransaction;
                });

        System.out.println("Поток создан, фильтрация ещё не выполнялась.");

        System.out.println("\nВызов count():");

        long count = stream.count(); // Терминальная операция

        System.out.println("Количество расходов: " + count);

        System.out.println("\nПоиск первых двух расходов:");

        List<Transaction> firstExpenses = transactions.stream() // Источник
                .filter(t -> { // Промежуточная операция
                    System.out.println("Проверка: " + t.getDescription());
                    return t instanceof ExpenseTransaction;
                })
                .limit(2) // Промежуточная операция
                .toList(); // Терминальная операция

        System.out.println("\nНайденные расходы:");

        for (Transaction transaction : firstExpenses) {
            System.out.println(transaction.getDescription() + ": "
                    + transaction.getAmount());
        }

        if (count != 8 || firstExpenses.size() != 2) {
            throw new AssertionError("Ошибка обработки потока");
        }

        System.out.println("Проверка пройдена.");
    }
}