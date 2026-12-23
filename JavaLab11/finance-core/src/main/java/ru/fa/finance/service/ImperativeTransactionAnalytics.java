
package ru.fa.finance.service;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ImperativeTransactionAnalytics {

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

        List<Transaction> result = new ArrayList<>();

        for (Transaction transaction : transactions) {

            if (transaction instanceof ExpenseTransaction) {

                LocalDate date = transaction.getDate();

                if (!date.isBefore(from)
                        && !date.isAfter(to)) {

                    result.add(transaction);
                }
            }
        }

        return result;
    }

    // 2. Сумма расходов по заданной категории

    public BigDecimal totalByCategory(
            List<Transaction> transactions,
            Category category
    ) {

        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            if (transaction instanceof ExpenseTransaction
                    && transaction.getCategory().equals(category)) {

                total = total.add(
                        transaction.getAmount()
                );
            }
        }

        return total;
    }

    // 3. Группировка расходов по категориям

    public Map<Category, BigDecimal> totals(
            List<Transaction> transactions
    ) {

        Map<Category, BigDecimal> result =
                new LinkedHashMap<>();

        for (Transaction transaction : transactions) {

            if (transaction instanceof ExpenseTransaction) {

                Category category =
                        transaction.getCategory();

                BigDecimal currentTotal =
                        result.getOrDefault(
                                category,
                                BigDecimal.ZERO
                        );

                BigDecimal newTotal =
                        currentTotal.add(
                                transaction.getAmount()
                        );

                result.put(category, newTotal);
            }
        }

        return result;
    }
}