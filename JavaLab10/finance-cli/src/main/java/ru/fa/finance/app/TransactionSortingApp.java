
package ru.fa.finance.app;

import ru.fa.finance.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class TransactionSortingApp {

    public static void main(String[] args) {

        // 1. Создание категорий

        Category incomeCategory = new Category("Доход");
        Category shoppingCategory = new Category("Покупки");
        Category transferCategory = new Category("Переводы");
        Category bonusCategory = new Category("Бонусы");

        // 2. Создание списка транзакций

        List<Transaction> transactions = new ArrayList<>();

        transactions.add(new IncomeTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 5),
                new BigDecimal("50000.00"),
                incomeCategory
        ));

        transactions.add(new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 2),
                new BigDecimal("12000.00"),
                shoppingCategory
        ));

        transactions.add(new TransferTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 4),
                new BigDecimal("5000.00"),
                transferCategory,
                false
        ));

        transactions.add(new CashbackTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 1),
                new BigDecimal("500.00"),
                bonusCategory
        ));

        transactions.add(new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 3),
                new BigDecimal("2000.00"),
                shoppingCategory
        ));

        transactions.add(new IncomeTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 6),
                new BigDecimal("20000.00"),
                incomeCategory
        ));

        System.out.println("=== Сортировка финансовых транзакций ===");

        System.out.println();
        System.out.println("=== 1. Исходный список ===");

        printTransactions(transactions);

        // 3. Сортировка по дате

        Comparator<Transaction> dateComparator =
                Comparator.comparing(Transaction::getDate);

        List<Transaction> sortedByDate =
                new ArrayList<>(transactions);

        Collections.sort(sortedByDate, dateComparator);

        System.out.println();
        System.out.println("=== 2. Сортировка по дате ===");

        printTransactions(sortedByDate);

        // 4. Сортировка по сумме по убыванию

        Comparator<Transaction> amountComparator =
                Comparator.comparing(
                        Transaction::getAmount
                ).reversed();

        List<Transaction> sortedByAmount =
                new ArrayList<>(transactions);

        sortedByAmount.sort(amountComparator);

        System.out.println();
        System.out.println("=== 3. Сортировка по сумме ===");

        printTransactions(sortedByAmount);

        // 5. Сортировка по категории, затем по дате

        Comparator<Transaction> categoryDateComparator =
                Comparator.comparing(
                        (Transaction t) -> t.getCategory().getName(),
                        String.CASE_INSENSITIVE_ORDER
                ).thenComparing(Transaction::getDate);

        List<Transaction> sortedByCategory =
                new ArrayList<>(transactions);

        sortedByCategory.sort(categoryDateComparator);

        System.out.println();
        System.out.println(
                "=== 4. Сортировка по категории и дате ==="
        );

        printTransactions(sortedByCategory);

        // 6. Проверка корректности сортировок

        System.out.println();
        System.out.println("=== 5. Проверка сортировок ===");

        boolean dateCorrect = isSorted(
                sortedByDate,
                dateComparator
        );

        boolean amountCorrect = isSorted(
                sortedByAmount,
                amountComparator
        );

        boolean categoryCorrect = isSorted(
                sortedByCategory,
                categoryDateComparator
        );

        boolean sizeCorrect =
                transactions.size() == sortedByDate.size()
                        && transactions.size() == sortedByAmount.size()
                        && transactions.size() == sortedByCategory.size();

        boolean originalUnchanged =
                transactions.get(0).getAmount().compareTo(
                        new BigDecimal("50000.00")
                ) == 0
                        && transactions.get(1).getAmount().compareTo(
                        new BigDecimal("12000.00")
                ) == 0;

        System.out.println(
                "Сортировка по дате: " + dateCorrect
        );

        System.out.println(
                "Сортировка по сумме: " + amountCorrect
        );

        System.out.println(
                "Сортировка по категории и дате: "
                        + categoryCorrect
        );

        System.out.println(
                "Количество элементов сохранено: " + sizeCorrect
        );

        System.out.println(
                "Исходный порядок сохранён: " + originalUnchanged
        );

        if (!dateCorrect || !amountCorrect
                || !categoryCorrect || !sizeCorrect
                || !originalUnchanged) {

            throw new AssertionError(
                    "Ошибка при проверке сортировки"
            );
        }

        System.out.println();
        System.out.println(
                "Все проверки сортировки завершены успешно."
        );
    }

    private static void printTransactions(
            List<Transaction> transactions
    ) {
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
    }

    private static boolean isSorted(
            List<Transaction> transactions,
            Comparator<Transaction> comparator
    ) {
        for (int i = 1; i < transactions.size(); i++) {

            Transaction previous = transactions.get(i - 1);
            Transaction current = transactions.get(i);

            if (comparator.compare(previous, current) > 0) {
                return false;
            }
        }

        return true;
    }
}