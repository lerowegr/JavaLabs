
package ru.fa.finance.app;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.ImperativeTransactionAnalytics;
import ru.fa.finance.service.StreamTransactionAnalytics;
import ru.fa.finance.service.TransactionSampleData;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class AnalyticsComparisonApp {

    public static void main(String[] args) {
        List<Transaction> transactions = TransactionSampleData.createTransactions();

        ImperativeTransactionAnalytics imperative = new ImperativeTransactionAnalytics();
        StreamTransactionAnalytics stream = new StreamTransactionAnalytics();

        LocalDate from = LocalDate.of(2026, 9, 2);
        LocalDate to = LocalDate.of(2026, 9, 9);

        List<Transaction> expenses1 = imperative.findExpenses(transactions, from, to);
        List<Transaction> expenses2 = stream.findExpenses(transactions, from, to);

        boolean sameExpenses = expenses1.equals(expenses2);

        System.out.println("Расходы за период:");
        System.out.println("Обычный цикл: " + expenses1.size());
        System.out.println("Stream: " + expenses2.size());
        System.out.println("Результаты совпадают: " + sameExpenses);

        Category food = new Category("Еда");

        BigDecimal total1 = imperative.totalByCategory(transactions, food);
        BigDecimal total2 = stream.totalByCategory(transactions, food);

        boolean sameTotal = total1.compareTo(total2) == 0;

        System.out.println("\nРасходы на питание:");
        System.out.println("Обычный цикл: " + total1);
        System.out.println("Stream: " + total2);
        System.out.println("Результаты совпадают: " + sameTotal);

        Map<Category, BigDecimal> totals1 = imperative.totals(transactions);
        Map<Category, BigDecimal> totals2 = stream.totals(transactions);

        System.out.println("\nРасходы по категориям:");

        for (Category category : totals1.keySet()) {
            System.out.println(category.getName() + ": "
                    + totals1.get(category) + " / " + totals2.get(category));
        }

        boolean sameTotals = totals1.equals(totals2);

        System.out.println("Результаты совпадают: " + sameTotals);

        List<Transaction> empty = List.of();

        boolean sameEmpty = imperative.totals(empty).equals(stream.totals(empty))
                && imperative.findExpenses(empty, from, to)
                .equals(stream.findExpenses(empty, from, to))
                && imperative.totalByCategory(empty, food)
                .compareTo(stream.totalByCategory(empty, food)) == 0;

        System.out.println("\nОбработка пустого списка: " + sameEmpty);

        if (!sameExpenses || !sameTotal || !sameTotals || !sameEmpty) {
            throw new AssertionError("Результаты методов не совпадают");
        }

        System.out.println("Все результаты совпадают.");
    }
}
