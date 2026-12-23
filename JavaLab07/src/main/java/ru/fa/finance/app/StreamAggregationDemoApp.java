
package ru.fa.finance.app;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.StreamTransactionAnalytics;
import ru.fa.finance.service.TransactionSampleData;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class StreamAggregationDemoApp {

    public static void main(String[] args) {

        System.out.println(
                "=== Агрегирование данных через Stream API ==="
        );

        List<Transaction> transactions =
                TransactionSampleData.createTransactions();

        List<Transaction> originalOrder =
                new ArrayList<>(transactions);

        StreamTransactionAnalytics analytics =
                new StreamTransactionAnalytics();

        // 1. Общая сумма расходов

        System.out.println();
        System.out.println(
                "=== 1. Общая сумма расходов ==="
        );

        BigDecimal totalExpenses =
                analytics.totalExpenses(transactions);

        System.out.println(
                "Общая сумма расходов: " + totalExpenses
        );

        // 2. Расходы по отдельным категориям

        System.out.println();
        System.out.println(
                "=== 2. Расходы по отдельным категориям ==="
        );

        BigDecimal foodTotal =
                analytics.totalByCategory(
                        transactions,
                        new Category("Еда")
                );

        BigDecimal shoppingTotal =
                analytics.totalByCategory(
                        transactions,
                        new Category("Покупки")
                );

        System.out.println(
                "Еда: " + foodTotal
        );

        System.out.println(
                "Покупки: " + shoppingTotal
        );

        // 3. Группировка расходов

        System.out.println();
        System.out.println(
                "=== 3. Группировка расходов по категориям ==="
        );

        Map<Category, BigDecimal> totals =
                analytics.totals(transactions);

        for (Map.Entry<Category, BigDecimal> entry
                : totals.entrySet()) {

            System.out.println(
                    entry.getKey().getName()
                            + " | "
                            + entry.getValue()
            );
        }

        System.out.println(
                "Количество расходных категорий: "
                        + totals.size()
        );

        // 4. Категория с максимальными расходами

        System.out.println();
        System.out.println(
                "=== 4. Категория с максимальными расходами ==="
        );

        Optional<Map.Entry<Category, BigDecimal>> maxCategory =
                analytics.maxExpenseCategory(transactions);

        if (maxCategory.isPresent()) {

            Map.Entry<Category, BigDecimal> entry =
                    maxCategory.get();

            System.out.println(
                    "Категория: " + entry.getKey().getName()
            );

            System.out.println(
                    "Сумма расходов: " + entry.getValue()
            );

        } else {

            System.out.println(
                    "Расходные операции отсутствуют."
            );
        }

        // 5. Пять крупнейших расходов

        System.out.println();
        System.out.println(
                "=== 5. Пять крупнейших расходов ==="
        );

        List<Transaction> topExpenses =
                analytics.topFiveExpenses(transactions);

        BigDecimal topTotal = BigDecimal.ZERO;

        int position = 1;

        for (Transaction transaction : topExpenses) {

            System.out.println(
                    position + ". "
                            + transaction.getDescription()
                            + " | "
                            + transaction.getCategory().getName()
                            + " | "
                            + transaction.getAmount()
            );

            topTotal = topTotal.add(
                    transaction.getAmount()
            );

            position++;
        }

        System.out.println(
                "Количество операций: " + topExpenses.size()
        );

        System.out.println(
                "Сумма пяти крупнейших расходов: "
                        + topTotal
        );

        // 6. Проверка отсутствующих данных

        System.out.println();
        System.out.println(
                "=== 6. Проверка отсутствующих данных ==="
        );

        BigDecimal missingCategory =
                analytics.totalByCategory(
                        transactions,
                        new Category("Здоровье")
                );

        System.out.println(
                "Расходы на здоровье: " + missingCategory
        );

        List<Transaction> emptyTransactions =
                new ArrayList<>();

        BigDecimal emptyTotal =
                analytics.totalExpenses(emptyTransactions);

        Map<Category, BigDecimal> emptyTotals =
                analytics.totals(emptyTransactions);

        Optional<Map.Entry<Category, BigDecimal>> emptyMax =
                analytics.maxExpenseCategory(emptyTransactions);

        List<Transaction> emptyTop =
                analytics.topFiveExpenses(emptyTransactions);

        System.out.println(
                "Сумма расходов пустого списка: "
                        + emptyTotal
        );

        System.out.println(
                "Группировка пустого списка: "
                        + emptyTotals
        );

        System.out.println(
                "Максимальная категория: " + emptyMax
        );

        System.out.println(
                "Количество крупнейших расходов: "
                        + emptyTop.size()
        );

        // 7. Автоматические проверки

        System.out.println();
        System.out.println(
                "=== 7. Проверка результатов ==="
        );

        check(
                totalExpenses.compareTo(
                        new BigDecimal("11800.00")
                ) == 0,
                "Общая сумма расходов"
        );

        check(
                foodTotal.compareTo(
                        new BigDecimal("2900.00")
                ) == 0,
                "Расходы на питание"
        );

        check(
                shoppingTotal.compareTo(
                        new BigDecimal("6500.00")
                ) == 0,
                "Расходы на покупки"
        );

        Map<Category, BigDecimal> expectedTotals = Map.of(
                new Category("Еда"),
                new BigDecimal("2900.00"),

                new Category("Транспорт"),
                new BigDecimal("1800.00"),

                new Category("Покупки"),
                new BigDecimal("6500.00"),

                new Category("Развлечения"),
                new BigDecimal("600.00")
        );

        check(
                totals.equals(expectedTotals),
                "Группировка расходов по категориям"
        );

        check(
                maxCategory.isPresent()
                        && maxCategory.get().getKey().equals(
                        new Category("Покупки")
                )
                        && maxCategory.get().getValue()
                        .compareTo(
                                new BigDecimal("6500.00")
                        ) == 0,
                "Категория с максимальными расходами"
        );

        check(
                topExpenses.size() == 5,
                "Получены пять крупнейших расходов"
        );

        List<BigDecimal> expectedTopAmounts = List.of(
                new BigDecimal("4000.00"),
                new BigDecimal("2500.00"),
                new BigDecimal("1500.00"),
                new BigDecimal("1250.00"),
                new BigDecimal("900.00")
        );

        List<BigDecimal> actualTopAmounts =
                new ArrayList<>();

        boolean onlyExpenses = true;

        for (Transaction transaction : topExpenses) {

            actualTopAmounts.add(
                    transaction.getAmount()
            );

            if (!(transaction instanceof ExpenseTransaction)) {

                onlyExpenses = false;
            }
        }

        check(
                actualTopAmounts.equals(expectedTopAmounts),
                "Порядок крупнейших расходов корректен"
        );

        check(
                onlyExpenses,
                "В топ-5 входят только расходные операции"
        );

        check(
                topTotal.compareTo(
                        new BigDecimal("10150.00")
                ) == 0,
                "Сумма пяти крупнейших расходов"
        );

        check(
                missingCategory.compareTo(
                        BigDecimal.ZERO
                ) == 0,
                "Обработка отсутствующей категории"
        );

        check(
                emptyTotal.compareTo(BigDecimal.ZERO) == 0
                        && emptyTotals.isEmpty()
                        && emptyMax.isEmpty()
                        && emptyTop.isEmpty(),
                "Корректная обработка пустого списка"
        );

        check(
                transactions.equals(originalOrder),
                "Исходная коллекция не изменена"
        );

        System.out.println();
        System.out.println(
                "Все 12 проверок завершены успешно."
        );
    }

    // Автоматическая проверка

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