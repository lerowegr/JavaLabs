
package ru.fa.finance.app;

import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.TransactionSampleData;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import java.util.function.Predicate;
import java.util.function.Function;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class FunctionalInterfacesDemoApp {

    public static void main(String[] args) {

        System.out.println(
                "=== Лямбды и функциональные интерфейсы ==="
        );

        // 1. Supplier - получение списка транзакций

        System.out.println();
        System.out.println("=== 1. Supplier ===");

        Supplier<List<Transaction>> transactionSupplier =
                () -> TransactionSampleData.createTransactions();

        List<Transaction> transactions =
                transactionSupplier.get();

        System.out.println(
                "Получено транзакций: " + transactions.size()
        );

        // 2. Predicate - проверка условий

        System.out.println();
        System.out.println("=== 2. Predicate ===");

        Predicate<Transaction> isExpense =
                t -> t instanceof ExpenseTransaction;

        Predicate<Transaction> isLarge =
                t -> t.getAmount().compareTo(
                        new BigDecimal("1000.00")
                ) > 0;

        List<Transaction> expenses = new ArrayList<>();

        List<Transaction> largeTransactions =
                new ArrayList<>();

        for (Transaction transaction : transactions) {

            if (isExpense.test(transaction)) {
                expenses.add(transaction);
            }

            if (isLarge.test(transaction)) {
                largeTransactions.add(transaction);
            }
        }

        System.out.println(
                "Количество расходов: " + expenses.size()
        );

        System.out.println(
                "Операций больше 1000: "
                        + largeTransactions.size()
        );

        // 3. Объединение условий Predicate

        System.out.println();
        System.out.println(
                "=== 3. Объединение условий Predicate ==="
        );

        Predicate<Transaction> isLargeExpense =
                isExpense.and(isLarge);

        List<Transaction> largeExpenses =
                new ArrayList<>();

        for (Transaction transaction : transactions) {

            if (isLargeExpense.test(transaction)) {

                largeExpenses.add(transaction);

                System.out.println(
                        transaction.getDescription()
                                + " | "
                                + transaction.getAmount()
                );
            }
        }

        System.out.println(
                "Расходов больше 1000: "
                        + largeExpenses.size()
        );

        // 4. Function - получение суммы операции

        System.out.println();
        System.out.println("=== 4. Function ===");

        Function<Transaction, BigDecimal> getAmount =
                t -> t.getAmount();

        BigDecimal firstAmount =
                getAmount.apply(transactions.get(0));

        System.out.println(
                "Сумма первой транзакции: "
                        + firstAmount
        );

        BigDecimal totalExpenses = BigDecimal.ZERO;

        for (Transaction expense : expenses) {

            totalExpenses = totalExpenses.add(
                    getAmount.apply(expense)
            );
        }

        System.out.println(
                "Общая сумма расходов: "
                        + totalExpenses
        );

        BigDecimal largeExpensesTotal = BigDecimal.ZERO;

        for (Transaction expense : largeExpenses) {

            largeExpensesTotal = largeExpensesTotal.add(
                    getAmount.apply(expense)
            );
        }

        System.out.println(
                "Сумма крупных расходов: "
                        + largeExpensesTotal
        );

        // 5. Consumer - выполнение действия

        System.out.println();
        System.out.println("=== 5. Consumer ===");

        Consumer<Transaction> printTransaction =
                t -> System.out.println(
                        t.getDate()
                                + " | "
                                + t.getCategory().getName()
                                + " | "
                                + t.getAmount()
                                + " | "
                                + t.getDescription()
                );

        for (Transaction transaction : largeExpenses) {
            printTransaction.accept(transaction);
        }

        // 6. Проверка повторного вызова Supplier

        System.out.println();
        System.out.println(
                "=== 6. Повторный вызов Supplier ==="
        );

        List<Transaction> secondList =
                transactionSupplier.get();

        boolean differentLists =
                transactions != secondList;

        System.out.println(
                "Получен новый список: " + differentLists
        );

        System.out.println(
                "Количество транзакций: "
                        + secondList.size()
        );

        // 7. Итоговые проверки

        System.out.println();
        System.out.println(
                "=== 7. Проверка результатов ==="
        );

        check(
                transactions.size() == 12,
                "Supplier предоставляет данные"
        );

        check(
                expenses.size() == 8,
                "Predicate определяет расходы"
        );

        check(
                largeTransactions.size() == 7,
                "Predicate проверяет сумму"
        );

        check(
                largeExpenses.size() == 4,
                "Объединение условий через and()"
        );

        check(
                firstAmount.compareTo(
                        new BigDecimal("50000.00")
                ) == 0,
                "Function получает сумму транзакции"
        );

        check(
                totalExpenses.compareTo(
                        new BigDecimal("11800.00")
                ) == 0,
                "Общая сумма расходов корректна"
        );

        check(
                largeExpensesTotal.compareTo(
                        new BigDecimal("9250.00")
                ) == 0,
                "Сумма крупных расходов корректна"
        );

        check(
                differentLists && secondList.size() == 12,
                "Supplier создаёт новый список"
        );

        System.out.println();
        System.out.println(
                "Все проверки завершены успешно."
        );
    }

    private static void check(
            boolean condition,
            String description
    ) {

        if (!condition) {

            throw new AssertionError(
                    "Ошибка: " + description
            );
        }

        System.out.println(
                "[OK] " + description
        );
    }
}