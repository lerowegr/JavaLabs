
package ru.fa.finance.app;

import ru.fa.finance.model.*;
import ru.fa.finance.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Lab07ValidationApp {

    private static int passed = 0;

    public static void main(String[] args) {
        List<Transaction> transactions = TransactionSampleData.createTransactions();
        List<Transaction> original = new ArrayList<>(transactions);

        StreamTransactionAnalytics stream = new StreamTransactionAnalytics();
        ImperativeTransactionAnalytics imperative = new ImperativeTransactionAnalytics();

        LocalDate from = LocalDate.of(2026, 9, 2);
        LocalDate to = LocalDate.of(2026, 9, 9);

        Category food = new Category("Еда");
        Category shopping = new Category("Покупки");

        List<Transaction> expenses = stream.findExpenses(transactions, from, to);

        check(expenses.equals(transactions.subList(1, 7)),
                "Расходы за период");

        List<Transaction> large = stream.findAboveAmount(
                transactions, new BigDecimal("1000"));

        check(large.equals(List.of(
                transactions.get(0),
                transactions.get(2),
                transactions.get(4),
                transactions.get(5),
                transactions.get(7),
                transactions.get(9),
                transactions.get(10)
        )), "Операции больше 1000");

        check(!stream.findAboveAmount(transactions, new BigDecimal("1250"))
                .contains(transactions.get(2)), "Строгое сравнение суммы");

        List<Transaction> sorted = stream.sortByAmountDescending(transactions);

        check(sorted.equals(List.of(
                transactions.get(0),
                transactions.get(9),
                transactions.get(5),
                transactions.get(4),
                transactions.get(10),
                transactions.get(7),
                transactions.get(2),
                transactions.get(6),
                transactions.get(1),
                transactions.get(8),
                transactions.get(3),
                transactions.get(11)
        )), "Сортировка по убыванию");

        List<String> descriptions = new ArrayList<>();

        for (Transaction t : transactions) {
            descriptions.add(t.getDescription());
        }

        check(stream.getDescriptions(transactions).equals(descriptions),
                "Список описаний");

        check(stream.totalExpenses(transactions)
                        .compareTo(new BigDecimal("11800")) == 0,
                "Общая сумма расходов");

        check(stream.totalByCategory(transactions, food)
                        .compareTo(new BigDecimal("2900")) == 0,
                "Расходы по категории");

        Map<Category, BigDecimal> expected = Map.of(
                food, new BigDecimal("2900.00"),
                shopping, new BigDecimal("6500.00"),
                new Category("Транспорт"), new BigDecimal("1800.00"),
                new Category("Развлечения"), new BigDecimal("600.00")
        );

        check(stream.totals(transactions).equals(expected),
                "Группировка по категориям");

        var max = stream.maxExpenseCategory(transactions);

        check(max.isPresent()
                        && max.get().getKey().equals(shopping)
                        && max.get().getValue()
                        .compareTo(new BigDecimal("6500")) == 0,
                "Максимальная категория");

        check(stream.topFiveExpenses(transactions).equals(List.of(
                transactions.get(5),
                transactions.get(4),
                transactions.get(7),
                transactions.get(2),
                transactions.get(6)
        )), "Пять крупнейших расходов");

        check(expenses.equals(imperative.findExpenses(transactions, from, to)),
                "Сравнение фильтрации");

        check(stream.totalByCategory(transactions, food)
                        .compareTo(imperative.totalByCategory(transactions, food)) == 0,
                "Сравнение суммы по категории");

        check(stream.totals(transactions).equals(imperative.totals(transactions)),
                "Сравнение группировки");

        List<Transaction> empty = List.of();

        check(stream.findExpenses(empty, from, to).isEmpty()
                        && stream.findAboveAmount(empty, BigDecimal.ZERO).isEmpty()
                        && stream.sortByAmountDescending(empty).isEmpty()
                        && stream.getDescriptions(empty).isEmpty()
                        && stream.totalExpenses(empty).compareTo(BigDecimal.ZERO) == 0
                        && stream.totalByCategory(empty, food)
                        .compareTo(BigDecimal.ZERO) == 0
                        && stream.totals(empty).isEmpty()
                        && stream.maxExpenseCategory(empty).isEmpty()
                        && stream.topFiveExpenses(empty).isEmpty(),
                "Пустая коллекция");

        List<Transaction> incomeOnly = List.of(transactions.get(0));

        check(stream.totalExpenses(incomeOnly).compareTo(BigDecimal.ZERO) == 0
                        && stream.maxExpenseCategory(incomeOnly).isEmpty()
                        && stream.topFiveExpenses(incomeOnly).isEmpty(),
                "Коллекция без расходов");

        check(stream.topFiveExpenses(transactions.subList(0, 3)).size() == 2,
                "Топ-5 при наличии двух расходов");

        boolean invalidPeriod = false;

        try {
            stream.findExpenses(transactions, to, from);
        } catch (IllegalArgumentException e) {
            invalidPeriod = true;
        }

        check(invalidPeriod, "Некорректный период");

        check(transactions.equals(original), "Исходный список не изменён");

        BigDecimal parallelTotal = transactions.parallelStream() // Источник
                .filter(t -> t instanceof ExpenseTransaction) // Промежуточная
                .map(Transaction::getAmount) // Промежуточная
                .reduce(BigDecimal.ZERO, BigDecimal::add); // Терминальная

        check(parallelTotal.compareTo(stream.totalExpenses(transactions)) == 0,
                "Параллельное суммирование");

        System.out.println("\nПройдено проверок: " + passed);
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError(name);
        }

        passed++;
        System.out.println(name + ": OK");
    }
}