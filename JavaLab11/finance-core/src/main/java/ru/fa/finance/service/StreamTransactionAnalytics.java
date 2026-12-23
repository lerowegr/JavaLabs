
package ru.fa.finance.service;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class StreamTransactionAnalytics {

    // 1. Поиск расходов за заданный период

    public List<Transaction> findExpenses(
            List<Transaction> transactions,
            LocalDate from,
            LocalDate to
    ) {

        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Начальная дата позже конечной"
            );
        }

        return transactions.stream() // Источник
                .filter(t -> t instanceof ExpenseTransaction)
                // Промежуточная операция: фильтрация по типу

                .filter(t -> !t.getDate().isBefore(from)
                        && !t.getDate().isAfter(to))
                // Промежуточная операция: фильтрация по дате

                .toList();
        // Терминальная операция
    }

    // 2. Поиск операций больше заданной суммы

    public List<Transaction> findAboveAmount(
            List<Transaction> transactions,
            BigDecimal minAmount
    ) {

        return transactions.stream() // Источник
                .filter(t -> t.getAmount()
                        .compareTo(minAmount) > 0)
                // Промежуточная операция: фильтрация

                .toList();
        // Терминальная операция
    }

    // 3. Сортировка операций по убыванию суммы

    public List<Transaction> sortByAmountDescending(
            List<Transaction> transactions
    ) {

        return transactions.stream() // Источник
                .sorted(
                        Comparator.comparing(
                                Transaction::getAmount
                        ).reversed()
                )
                // Промежуточная операция: сортировка

                .toList();
        // Терминальная операция
    }

    // 4. Получение списка описаний

    public List<String> getDescriptions(
            List<Transaction> transactions
    ) {

        return transactions.stream() // Источник
                .map(Transaction::getDescription)
                // Промежуточная операция: преобразование

                .toList();
        // Терминальная операция
    }

    // 5. Общая сумма расходов

    public BigDecimal totalExpenses(
            List<Transaction> transactions
    ) {

        return transactions.stream() // Источник
                .filter(t -> t instanceof ExpenseTransaction)
                // Промежуточная операция: отбор расходов

                .map(Transaction::getAmount)
                // Промежуточная операция: получение сумм

                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
        // Терминальная операция: суммирование
    }

    // 6. Сумма расходов по определённой категории

    public BigDecimal totalByCategory(
            List<Transaction> transactions,
            Category category
    ) {

        return transactions.stream() // Источник
                .filter(t -> t instanceof ExpenseTransaction)
                // Промежуточная операция: отбор расходов

                .filter(t -> t.getCategory().equals(category))
                // Промежуточная операция: отбор категории

                .map(Transaction::getAmount)
                // Промежуточная операция: получение сумм

                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
        // Терминальная операция: суммирование
    }

    // 7. Группировка расходов по категориям

    public Map<Category, BigDecimal> totals(
            List<Transaction> transactions
    ) {

        return transactions.stream() // Источник
                .filter(t -> t instanceof ExpenseTransaction)
                // Промежуточная операция: отбор расходов

                .collect(
                        Collectors.groupingBy(
                                Transaction::getCategory,
                                LinkedHashMap::new,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        Transaction::getAmount,
                                        BigDecimal::add
                                )
                        )
                );
        // Терминальная операция:
        // группировка и суммирование
    }

    // 8. Категория с максимальными расходами

    public Optional<Map.Entry<Category, BigDecimal>>
    maxExpenseCategory(
            List<Transaction> transactions
    ) {

        return totals(transactions).entrySet().stream()
                // Источник: записи Map<Category, BigDecimal>

                .max(Map.Entry.comparingByValue());
        // Терминальная операция: поиск максимума
        // Промежуточные операции отсутствуют
    }

    // 9. Пять крупнейших расходов

    public List<Transaction> topFiveExpenses(
            List<Transaction> transactions
    ) {

        return transactions.stream() // Источник
                .filter(t -> t instanceof ExpenseTransaction)
                // Промежуточная операция: отбор расходов

                .sorted(
                        Comparator.comparing(
                                Transaction::getAmount
                        ).reversed()
                )
                // Промежуточная операция: сортировка

                .limit(5)
                // Промежуточная операция: ограничение

                .toList();
        // Терминальная операция
    }
}
