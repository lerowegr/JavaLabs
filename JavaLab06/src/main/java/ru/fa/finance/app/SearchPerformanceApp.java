
package ru.fa.finance.app;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.IncomeTransaction;
import ru.fa.finance.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class SearchPerformanceApp {

    private static final int TRANSACTION_COUNT = 100000;
    private static final int SEARCH_COUNT = 2000;
    private static final int TEST_COUNT = 3;

    public static void main(String[] args) {

        System.out.println(
                "=== Сравнение поиска по UUID ==="
        );

        // 1. Создание 100 000 транзакций

        List<Transaction> transactions =
                new ArrayList<>();

        Map<UUID, Transaction> transactionsById =
                new HashMap<>();

        Category category = new Category("Доход");

        LocalDate date = LocalDate.of(2026, 10, 1);

        for (int i = 0; i < TRANSACTION_COUNT; i++) {

            UUID id = new UUID(0L, i + 1L);

            Transaction transaction = new IncomeTransaction(
                    id,
                    date,
                    new BigDecimal("100.00"),
                    category
            );

            transactions.add(transaction);
            transactionsById.put(id, transaction);
        }

        System.out.println(
                "Транзакций в List: " + transactions.size()
        );

        System.out.println(
                "Транзакций в Map: "
                        + transactionsById.size()
        );

        // 2. Подготовка одинаковых поисковых запросов

        List<UUID> searchIds = new ArrayList<>();

        Random random = new Random(42);

        int expectedFound = 0;
        int expectedMissing = 0;

        for (int i = 0; i < SEARCH_COUNT; i++) {

            if (i % 4 == 0) {

                // Несуществующий UUID

                searchIds.add(
                        new UUID(1L, i + 1L)
                );

                expectedMissing++;

            } else {

                // UUID существующей транзакции

                int index = random.nextInt(TRANSACTION_COUNT);

                searchIds.add(
                        transactions.get(index).getId()
                );

                expectedFound++;
            }
        }

        System.out.println();
        System.out.println(
                "=== Подготовка запросов ==="
        );

        System.out.println(
                "Всего поисковых запросов: "
                        + searchIds.size()
        );

        System.out.println(
                "Ожидается найденных: " + expectedFound
        );

        System.out.println(
                "Ожидается отсутствующих: " + expectedMissing
        );

        // 3. Прогрев JVM

        System.out.println();
        System.out.println("Прогрев JVM...");

        for (int i = 0; i < 2; i++) {

            int listFound = findInList(
                    transactions,
                    searchIds
            );

            int mapFound = findInMap(
                    transactionsById,
                    searchIds
            );

            if (listFound != expectedFound ||
                    mapFound != expectedFound) {

                throw new AssertionError(
                        "Ошибка при прогреве"
                );
            }
        }

        System.out.println("Прогрев завершён.");

        // 4. Измерение времени поиска

        System.out.println();
        System.out.println(
                "=== Результаты измерений ==="
        );

        long totalListTime = 0;
        long totalMapTime = 0;

        for (int test = 1; test <= TEST_COUNT; test++) {

            // Поиск в List

            long startList = System.nanoTime();

            int listFound = findInList(
                    transactions,
                    searchIds
            );

            long listTime =
                    System.nanoTime() - startList;

            // Поиск в Map

            long startMap = System.nanoTime();

            int mapFound = findInMap(
                    transactionsById,
                    searchIds
            );

            long mapTime =
                    System.nanoTime() - startMap;

            // Проверка корректности результатов

            if (listFound != expectedFound ||
                    mapFound != expectedFound) {

                throw new AssertionError(
                        "Результаты поиска не совпадают"
                );
            }

            totalListTime += listTime;
            totalMapTime += mapTime;

            System.out.println();
            System.out.println("Измерение № " + test);

            printTime("List", listTime);
            printTime("Map", mapTime);
        }

        // 5. Расчёт среднего времени

        double averageListTime =
                totalListTime / (double) TEST_COUNT;

        double averageMapTime =
                totalMapTime / (double) TEST_COUNT;

        System.out.println();
        System.out.println(
                "=== Среднее время поиска ==="
        );

        printTime(
                "List",
                (long) averageListTime
        );

        printTime(
                "Map",
                (long) averageMapTime
        );

        // 6. Итоговая проверка

        System.out.println();
        System.out.println(
                "=== Проверка корректности ==="
        );

        int finalListFound = findInList(
                transactions,
                searchIds
        );

        int finalMapFound = findInMap(
                transactionsById,
                searchIds
        );

        boolean sameResults =
                finalListFound == finalMapFound
                        && finalListFound == expectedFound;

        boolean sizesCorrect =
                transactions.size() == TRANSACTION_COUNT
                        && transactionsById.size()
                        == TRANSACTION_COUNT;

        System.out.println(
                "Количество найденных в List: "
                        + finalListFound
        );

        System.out.println(
                "Количество найденных в Map: "
                        + finalMapFound
        );

        System.out.println(
                "Результаты поиска совпадают: "
                        + sameResults
        );

        System.out.println(
                "Количество транзакций корректно: "
                        + sizesCorrect
        );

        if (!sameResults || !sizesCorrect) {
            throw new AssertionError(
                    "Итоговая проверка не пройдена"
            );
        }

        System.out.println();
        System.out.println(
                "Эксперимент успешно завершён."
        );
    }

    // Последовательный поиск по List

    private static int findInList(
            List<Transaction> transactions,
            List<UUID> searchIds
    ) {
        int found = 0;

        for (UUID searchId : searchIds) {

            for (Transaction transaction : transactions) {

                if (transaction.getId().equals(searchId)) {
                    found++;
                    break;
                }
            }
        }

        return found;
    }

    // Поиск по ключу HashMap

    private static int findInMap(
            Map<UUID, Transaction> transactionsById,
            List<UUID> searchIds
    ) {
        int found = 0;

        for (UUID searchId : searchIds) {

            Transaction transaction =
                    transactionsById.get(searchId);

            if (transaction != null) {
                found++;
            }
        }

        return found;
    }

    // Вывод времени выполнения

    private static void printTime(
            String name,
            long nanoseconds
    ) {
        double milliseconds =
                nanoseconds / 1_000_000.0;

        System.out.printf(
                Locale.US,
                "%s: %.3f мс%n",
                name,
                milliseconds
        );
    }
}