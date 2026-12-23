
package ru.fa.finance.app;

import ru.fa.finance.model.*;
import ru.fa.finance.service.TransactionSampleData;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class AnalyticsDataDemoApp {

    public static void main(String[] args) {

        System.out.println(
                "=== Подготовка данных для аналитики ==="
        );

        List<Transaction> transactions =
                TransactionSampleData.createTransactions();

        Set<Category> categories = new HashSet<>();

        Set<UUID> identifiers = new HashSet<>();

        BigDecimal totalExpenses = BigDecimal.ZERO;
        BigDecimal balance = BigDecimal.ZERO;

        int expenseCount = 0;
        int incomeCount = 0;
        int transferCount = 0;
        int cashbackCount = 0;

        // 1. Вывод исходных данных

        System.out.println();
        System.out.println("=== 1. Исходные транзакции ===");

        for (Transaction transaction : transactions) {

            System.out.println(
                    transaction.getClass().getSimpleName()
                            + " | "
                            + transaction.getDate()
                            + " | "
                            + transaction.getAmount()
                            + " | "
                            + transaction.getCategory().getName()
                            + " | "
                            + transaction.getDescription()
            );

            categories.add(transaction.getCategory());

            identifiers.add(transaction.getId());

            balance = balance.add(
                    transaction.balanceImpact()
            );

            if (transaction instanceof ExpenseTransaction) {

                expenseCount++;

                totalExpenses = totalExpenses.add(
                        transaction.getAmount()
                );

            } else if (transaction instanceof IncomeTransaction) {

                incomeCount++;

            } else if (transaction instanceof TransferTransaction) {

                transferCount++;

            } else if (transaction instanceof CashbackTransaction) {

                cashbackCount++;
            }
        }

        // 2. Общая характеристика данных

        System.out.println();
        System.out.println(
                "=== 2. Характеристика набора данных ==="
        );

        System.out.println(
                "Всего транзакций: " + transactions.size()
        );

        System.out.println(
                "Доходов: " + incomeCount
        );

        System.out.println(
                "Расходов: " + expenseCount
        );

        System.out.println(
                "Переводов: " + transferCount
        );

        System.out.println(
                "Операций кэшбэка: " + cashbackCount
        );

        System.out.println(
                "Уникальных категорий: " + categories.size()
        );

        System.out.println(
                "Уникальных UUID: " + identifiers.size()
        );

        // 3. Финансовые показатели

        System.out.println();
        System.out.println(
                "=== 3. Финансовые показатели ==="
        );

        System.out.println(
                "Общая сумма расходов: " + totalExpenses
        );

        System.out.println(
                "Общее влияние на баланс: " + balance
        );

        // 4. Проверка корректности исходных данных

        System.out.println();
        System.out.println(
                "=== 4. Проверка исходных данных ==="
        );

        boolean correct =
                transactions.size() == 12
                        && expenseCount == 8
                        && incomeCount == 1
                        && transferCount == 2
                        && cashbackCount == 1
                        && categories.size() == 7
                        && identifiers.size() == 12
                        && totalExpenses.compareTo(
                        new BigDecimal("11800.00")
                ) == 0
                        && balance.compareTo(
                        new BigDecimal("35350.00")
                ) == 0;

        System.out.println(
                "Исходные данные корректны: " + correct
        );

        if (!correct) {

            throw new AssertionError(
                    "Ошибка подготовки аналитических данных"
            );
        }

        System.out.println();
        System.out.println(
                "Данные готовы к аналитической обработке."
        );
    }
}