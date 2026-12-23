
package ru.fa.finance.app;

import ru.fa.finance.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class CollectionsDemoApp {

    public static void main(String[] args) {

        // 1. Создание категорий

        Category salary = new Category("Доход");
        Category shopping = new Category("Покупки");
        Category shoppingDuplicate = new Category("покупки");
        Category transfers = new Category("Переводы");
        Category bonuses = new Category("Бонусы");

        // 2. List - последовательность транзакций

        List<Transaction> transactions = new ArrayList<>();

        UUID incomeId = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        Transaction income = new IncomeTransaction(
                incomeId,
                LocalDate.of(2026, 10, 1),
                new BigDecimal("50000.00"),
                salary
        );

        transactions.add(income);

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

        transactions.add(new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 2),
                new BigDecimal("3000.00"),
                shoppingDuplicate
        ));

        // 3. Создание остальных коллекций

        Set<Category> categories = new HashSet<>();

        Map<UUID, Transaction> transactionsById =
                new HashMap<>();

        TreeMap<LocalDate, List<Transaction>> transactionsByDate =
                new TreeMap<>();

        // 4. Заполнение коллекций

        for (Transaction transaction : transactions) {

            categories.add(transaction.getCategory());

            transactionsById.put(
                    transaction.getId(),
                    transaction
            );

            LocalDate date = transaction.getDate();

            List<Transaction> dailyTransactions =
                    transactionsByDate.get(date);

            if (dailyTransactions == null) {
                dailyTransactions = new ArrayList<>();
                transactionsByDate.put(
                        date,
                        dailyTransactions
                );
            }

            dailyTransactions.add(transaction);
        }

        // 5. Проверка List

        System.out.println("=== 1. List<Transaction> ===");

        System.out.println(
                "Количество транзакций: " + transactions.size()
        );

        for (Transaction transaction : transactions) {
            System.out.println(
                    transaction.getClass().getSimpleName()
                            + " | "
                            + transaction.getDate()
                            + " | "
                            + transaction.getCategory().getName()
                            + " | "
                            + transaction.getAmount()
            );
        }

        // 6. Проверка Set

        System.out.println();
        System.out.println("=== 2. Set<Category> ===");

        System.out.println(
                "Количество уникальных категорий: "
                        + categories.size()
        );

        System.out.println(
                "Категория Покупки существует: "
                        + categories.contains(
                        new Category("ПОКУПКИ")
                )
        );

        System.out.println(
                "Покупки и покупки равны: "
                        + shopping.equals(shoppingDuplicate)
        );

        // 7. Проверка Map

        System.out.println();
        System.out.println("=== 3. Map<UUID, Transaction> ===");

        System.out.println(
                "Количество записей: "
                        + transactionsById.size()
        );

        Transaction found = transactionsById.get(incomeId);

        if (found != null) {
            System.out.println(
                    "Найдена транзакция: "
                            + found.getClass().getSimpleName()
            );

            System.out.println(
                    "Сумма найденной транзакции: "
                            + found.getAmount()
            );
        }

        System.out.println(
                "Неизвестный UUID найден: "
                        + transactionsById.containsKey(
                        UUID.fromString(
                                "99999999-9999-9999-9999-999999999999"
                        )
                )
        );

        // 8. Проверка TreeMap

        System.out.println();
        System.out.println(
                "=== 4. TreeMap<LocalDate, List<Transaction>> ==="
        );

        System.out.println(
                "Количество уникальных дат: "
                        + transactionsByDate.size()
        );

        System.out.println("Операции по датам:");

        for (Map.Entry<LocalDate, List<Transaction>> entry
                : transactionsByDate.entrySet()) {

            System.out.println(
                    "Дата: " + entry.getKey()
                            + " | операций: "
                            + entry.getValue().size()
            );
        }

        System.out.println();
        System.out.println(
                "Самая ранняя дата: "
                        + transactionsByDate.firstKey()
        );

        System.out.println(
                "Самая поздняя дата: "
                        + transactionsByDate.lastKey()
        );

        System.out.println();
        System.out.println("Работа с коллекциями завершена.");
    }
}
