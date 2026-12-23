
package ru.fa.finance.app;

import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.StreamTransactionAnalytics;
import ru.fa.finance.service.TransactionSampleData;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StreamAnalyticsDemoApp {

    public static void main(String[] args) {

        List<Transaction> transactions =
                TransactionSampleData.createTransactions();

        List<Transaction> originalOrder =
                new ArrayList<>(transactions);

        StreamTransactionAnalytics analytics =
                new StreamTransactionAnalytics();

        // 1. Расходы за период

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

        printTransactions(expenses);

        // 2. Операции больше заданной суммы

        System.out.println();
        System.out.println(
                "=== 2. Операции больше 1000 ==="
        );

        List<Transaction> largeTransactions =
                analytics.findAboveAmount(
                        transactions,
                        new BigDecimal("1000.00")
                );

        System.out.println(
                "Найдено операций: "
                        + largeTransactions.size()
        );

        printTransactions(largeTransactions);

        // 3. Сортировка по убыванию суммы

        System.out.println();
        System.out.println(
                "=== 3. Сортировка по убыванию суммы ==="
        );

        List<Transaction> sortedTransactions =
                analytics.sortByAmountDescending(
                        transactions
                );

        printTransactions(sortedTransactions);

        // 4. Получение описаний

        System.out.println();
        System.out.println(
                "=== 4. Список описаний ==="
        );

        List<String> descriptions =
                analytics.getDescriptions(transactions);

        for (String description : descriptions) {

            System.out.println(description);
        }

        System.out.println(
                "Количество описаний: " + descriptions.size()
        );

        // 5. Автоматическая проверка результатов

        System.out.println();
        System.out.println(
                "=== 5. Проверка результатов ==="
        );

        check(
                expenses.size() == 6,
                "Поиск расходов за период"
        );

        check(
                expenses.get(0).getDate().equals(from)
                        && expenses.get(expenses.size() - 1)
                        .getDate().equals(to),
                "Границы периода включены"
        );

        check(
                largeTransactions.size() == 7,
                "Количество операций больше 1000"
        );

        boolean thresholdCorrect = true;

        for (Transaction transaction : largeTransactions) {

            if (transaction.getAmount().compareTo(
                    new BigDecimal("1000.00")
            ) <= 0) {

                thresholdCorrect = false;
            }
        }

        check(
                thresholdCorrect,
                "Условие фильтрации по сумме выполнено"
        );

        check(
                isSortedDescending(sortedTransactions),
                "Сортировка по убыванию суммы"
        );

        check(
                sortedTransactions.get(0).getAmount()
                        .compareTo(
                                new BigDecimal("50000.00")
                        ) == 0,
                "Максимальная сумма находится первой"
        );

        check(
                sortedTransactions.get(
                        sortedTransactions.size() - 1
                ).getAmount().compareTo(
                        new BigDecimal("150.00")
                ) == 0,
                "Минимальная сумма находится последней"
        );

        check(
                descriptions.size() == 12
                        && descriptions.get(0).equals(
                        "Зарплата за сентябрь"
                )
                        && descriptions.get(11).equals(
                        "Кэшбэк за покупки"
                ),
                "Получение списка описаний"
        );

        check(
                transactions.equals(originalOrder),
                "Исходный список не изменён"
        );

        check(
                analytics.findAboveAmount(
                        transactions,
                        new BigDecimal("100000.00")
                ).isEmpty(),
                "Корректная обработка пустого результата"
        );

        System.out.println();
        System.out.println(
                "Все 10 проверок завершены успешно."
        );
    }

    // Вывод финансовых транзакций

    private static void printTransactions(
            List<Transaction> transactions
    ) {

        for (Transaction transaction : transactions) {

            System.out.println(
                    transaction.getClass().getSimpleName()
                            + " | "
                            + transaction.getDate()
                            + " | "
                            + transaction.getAmount()
                            + " | "
                            + transaction.getDescription()
            );
        }
    }

    // Проверка сортировки по убыванию суммы

    private static boolean isSortedDescending(
            List<Transaction> transactions
    ) {

        for (int i = 1; i < transactions.size(); i++) {

            BigDecimal previous =
                    transactions.get(i - 1).getAmount();

            BigDecimal current =
                    transactions.get(i).getAmount();

            if (previous.compareTo(current) < 0) {

                return false;
            }
        }

        return true;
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
