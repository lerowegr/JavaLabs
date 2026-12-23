
package ru.fa.finance.app;

import ru.fa.finance.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class CollectionTasksApp {

    public static void main(String[] args) {

        // 1. Создание категорий

        Category salary = new Category("Доход");
        Category shopping = new Category("Покупки");
        Category shoppingDuplicate = new Category("покупки");
        Category transfers = new Category("Переводы");
        Category bonuses = new Category("Бонусы");

        // 2. Создание транзакций

        List<Transaction> transactions = new ArrayList<>();

        transactions.add(new IncomeTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 1),
                new BigDecimal("50000.00"),
                salary
        ));

        transactions.add(new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 2),
                new BigDecimal("12000.00"),
                shopping
        ));

        transactions.add(new TransferTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 3),
                new BigDecimal("5000.00"),
                transfers,
                false
        ));

        transactions.add(new TransferTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 4),
                new BigDecimal("2000.00"),
                transfers,
                true
        ));

        transactions.add(new CashbackTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 5),
                new BigDecimal("500.00"),
                bonuses
        ));

        UUID deleteId = UUID.fromString(
                "22222222-2222-2222-2222-222222222222"
        );

        transactions.add(new ExpenseTransaction(
                deleteId,
                LocalDate.of(2026, 10, 2),
                new BigDecimal("3000.00"),
                shoppingDuplicate
        ));

        // 3. Создание коллекций

        Set<Category> uniqueCategories = new HashSet<>();

        Map<Category, Integer> categoryCounts =
                new LinkedHashMap<>();

        Map<UUID, Transaction> transactionsById =
                new HashMap<>();

        TreeMap<LocalDate, List<Transaction>> transactionsByDate =
                new TreeMap<>();

        TreeMap<LocalDate, BigDecimal> sumsByDate =
                new TreeMap<>();

        // 4. Заполнение коллекций без Stream API

        for (Transaction transaction : transactions) {

            Category category = transaction.getCategory();
            LocalDate date = transaction.getDate();

            uniqueCategories.add(category);

            transactionsById.put(
                    transaction.getId(),
                    transaction
            );

            // Подсчёт количества операций по категории

            int count = categoryCounts.getOrDefault(
                    category,
                    0
            );

            categoryCounts.put(category, count + 1);

            // Группировка транзакций по дате

            List<Transaction> dailyTransactions =
                    transactionsByDate.get(date);

            if (dailyTransactions == null) {
                dailyTransactions = new ArrayList<>();
                transactionsByDate.put(date, dailyTransactions);
            }

            dailyTransactions.add(transaction);

            // Суммирование влияния на баланс по дате

            BigDecimal currentSum = sumsByDate.getOrDefault(
                    date,
                    BigDecimal.ZERO
            );

            sumsByDate.put(
                    date,
                    currentSum.add(transaction.balanceImpact())
            );
        }

        // 5. Группировка сумм по датам

        System.out.println(
                "=== 1. Группировка сумм по датам ==="
        );

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<LocalDate, BigDecimal> entry
                : sumsByDate.entrySet()) {

            System.out.println(
                    entry.getKey() + " | "
                            + entry.getValue()
            );

            total = total.add(entry.getValue());
        }

        System.out.println(
                "Общее влияние на баланс: " + total
        );

        // 6. Поиск повторяющихся категорий

        System.out.println();
        System.out.println(
                "=== 2. Повторяющиеся категории ==="
        );

        System.out.println(
                "Количество уникальных категорий: "
                        + uniqueCategories.size()
        );

        for (Map.Entry<Category, Integer> entry
                : categoryCounts.entrySet()) {

            if (entry.getValue() > 1) {
                System.out.println(
                        entry.getKey().getName()
                                + " | повторений: "
                                + entry.getValue()
                );
            }
        }

        // 7. Удаление операции по UUID

        System.out.println();
        System.out.println(
                "=== 3. Удаление транзакции ==="
        );

        Transaction removed = transactionsById.remove(deleteId);

        if (removed != null) {

            transactions.remove(removed);

            LocalDate date = removed.getDate();
            Category category = removed.getCategory();

            // Обновление TreeMap с транзакциями

            List<Transaction> dailyTransactions =
                    transactionsByDate.get(date);

            dailyTransactions.remove(removed);

            if (dailyTransactions.isEmpty()) {
                transactionsByDate.remove(date);
            }

            // Обновление суммы за день

            BigDecimal newSum = sumsByDate.get(date)
                    .subtract(removed.balanceImpact());

            if (dailyTransactions.isEmpty()) {
                sumsByDate.remove(date);
            } else {
                sumsByDate.put(date, newSum);
            }

            // Обновление количества категорий

            int count = categoryCounts.get(category);

            if (count == 1) {
                categoryCounts.remove(category);
                uniqueCategories.remove(category);
            } else {
                categoryCounts.put(category, count - 1);
            }

            System.out.println(
                    "Удалена транзакция на сумму: "
                            + removed.getAmount()
            );
        }

        // 8. Проверка состояния коллекций

        System.out.println();
        System.out.println(
                "=== 4. Проверка после удаления ==="
        );

        System.out.println(
                "Транзакций в List: " + transactions.size()
        );

        System.out.println(
                "Транзакций в Map: " + transactionsById.size()
        );

        System.out.println(
                "Уникальных категорий: " + uniqueCategories.size()
        );

        System.out.println(
                "Количество дат: " + transactionsByDate.size()
        );

        System.out.println(
                "Удалённый UUID найден: "
                        + transactionsById.containsKey(deleteId)
        );

        System.out.println();
        System.out.println("Суммы по датам после удаления:");

        BigDecimal newTotal = BigDecimal.ZERO;

        for (Map.Entry<LocalDate, BigDecimal> entry
                : sumsByDate.entrySet()) {

            System.out.println(
                    entry.getKey() + " | "
                            + entry.getValue()
            );

            newTotal = newTotal.add(entry.getValue());
        }

        System.out.println(
                "Общее влияние на баланс: " + newTotal
        );

        System.out.println();
        System.out.println(
                "Повторяющиеся категории после удаления:"
        );

        for (Map.Entry<Category, Integer> entry
                : categoryCounts.entrySet()) {

            if (entry.getValue() > 1) {
                System.out.println(
                        entry.getKey().getName()
                                + " | повторений: "
                                + entry.getValue()
                );
            }
        }

        System.out.println();
        System.out.println(
                "Все операции с коллекциями завершены."
        );
    }
}
