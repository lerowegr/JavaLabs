
package ru.fa.finance.app;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.ImperativeTransactionAnalytics;
import ru.fa.finance.service.TransactionSampleData;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ImperativeAnalyticsDemoApp {

    public static void main(String[] args) {

        System.out.println(
                "=== Императивная аналитика ==="
        );

        List<Transaction> transactions =
                TransactionSampleData.createTransactions();

        ImperativeTransactionAnalytics analytics =
                new ImperativeTransactionAnalytics();

        // 1. Поиск расходов за период

        System.out.println();
        System.out.println(
                "=== 1. Расходы за период ==="
        );

        LocalDate from = LocalDate.of(2026, 9, 2);
        LocalDate to = LocalDate.of(2026, 9, 9);

        List<Transaction> expenses =
                analytics.findExpenses(
                        transactions,
                        from,
                        to
                );

        System.out.println(
                "Период: " + from + " - " + to
        );

        System.out.println(
                "Найдено расходов: " + expenses.size()
        );

        BigDecimal periodTotal = BigDecimal.ZERO;

        for (Transaction transaction : expenses) {

            System.out.println(
                    transaction.getDate()
                            + " | "
                            + transaction.getCategory().getName()
                            + " | "
                            + transaction.getAmount()
                            + " | "
                            + transaction.getDescription()
            );

            periodTotal = periodTotal.add(
                    transaction.getAmount()
            );
        }

        System.out.println(
                "Сумма расходов за период: " + periodTotal
        );

        // 2. Расчёт расходов по категории

        System.out.println();
        System.out.println(
                "=== 2. Расходы по категории ==="
        );

        Category food = new Category("Еда");
        Category shopping = new Category("Покупки");

        BigDecimal foodTotal =
                analytics.totalByCategory(
                        transactions,
                        food
                );

        BigDecimal shoppingTotal =
                analytics.totalByCategory(
                        transactions,
                        shopping
                );

        System.out.println(
                "Еда: " + foodTotal
        );

        System.out.println(
                "Покупки: " + shoppingTotal
        );

        // 3. Группировка расходов по категориям

        System.out.println();
        System.out.println(
                "=== 3. Суммы расходов по категориям ==="
        );

        Map<Category, BigDecimal> totals =
                analytics.totals(transactions);

        BigDecimal totalExpenses = BigDecimal.ZERO;

        for (Map.Entry<Category, BigDecimal> entry
                : totals.entrySet()) {

            System.out.println(
                    entry.getKey().getName()
                            + " | "
                            + entry.getValue()
            );

            totalExpenses = totalExpenses.add(
                    entry.getValue()
            );
        }

        System.out.println(
                "Количество расходных категорий: "
                        + totals.size()
        );

        System.out.println(
                "Общая сумма расходов: " + totalExpenses
        );

        // 4. Проверка отсутствующей категории

        System.out.println();
        System.out.println(
                "=== 4. Проверка отсутствующих данных ==="
        );

        BigDecimal missingCategory =
                analytics.totalByCategory(
                        transactions,
                        new Category("Здоровье")
                );

        System.out.println(
                "Расходы на здоровье: " + missingCategory
        );

        List<Transaction> missingPeriod =
                analytics.findExpenses(
                        transactions,
                        LocalDate.of(2026, 10, 1),
                        LocalDate.of(2026, 10, 31)
                );

        System.out.println(
                "Расходов за октябрь: " + missingPeriod.size()
        );

        // 5. Автоматическая проверка результатов

        System.out.println();
        System.out.println(
                "=== 5. Проверка результатов ==="
        );

        check(
                expenses.size() == 6
                        && periodTotal.compareTo(
                        new BigDecimal("9700.00")
                ) == 0,
                "Поиск расходов за период"
        );

        check(
                foodTotal.compareTo(
                        new BigDecimal("2900.00")
                ) == 0,
                "Сумма расходов на питание"
        );

        check(
                shoppingTotal.compareTo(
                        new BigDecimal("6500.00")
                ) == 0,
                "Сумма расходов на покупки"
        );

        check(
                totals.size() == 4,
                "Группировка по категориям"
        );

        check(
                totalExpenses.compareTo(
                        new BigDecimal("11800.00")
                ) == 0,
                "Общая сумма расходов"
        );

        check(
                missingCategory.compareTo(
                        BigDecimal.ZERO
                ) == 0,
                "Обработка отсутствующей категории"
        );

        check(
                missingPeriod.isEmpty(),
                "Обработка периода без расходов"
        );

        check(
                transactions.size() == 12,
                "Исходная коллекция сохранена"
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