
package ru.fa.finance.app;

import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.TransactionSampleData;

import java.math.BigDecimal;
import java.util.List;

public class BadStreamDemoApp {

    public static void main(String[] args) {
        List<Transaction> transactions = TransactionSampleData.createTransactions();

        // Суммирование через обычный цикл
        BigDecimal loopTotal = BigDecimal.ZERO;

        for (Transaction t : transactions) {
            loopTotal = loopTotal.add(t.getAmount());
        }

        // Неудачный вариант Stream
        BigDecimal[] total = {BigDecimal.ZERO};

        transactions.stream() // Источник
                .forEach(t -> total[0] = total[0].add(t.getAmount()));
        // Терминальная операция

        // Суммирование через reduce
        BigDecimal result = transactions.stream() // Источник
                .map(Transaction::getAmount) // Промежуточная операция
                .reduce(BigDecimal.ZERO, BigDecimal::add); // Терминальная операция

        System.out.println("Обычный цикл: " + loopTotal);
        System.out.println("Stream с массивом: " + total[0]);
        System.out.println("Stream с reduce: " + result);

        boolean same = loopTotal.compareTo(result) == 0
                && total[0].compareTo(result) == 0;

        System.out.println("Результаты совпадают: " + same);

        if (!same) {
            throw new AssertionError("Ошибка суммирования");
        }
    }
}