
package ru.fa.finance.app;

import ru.fa.finance.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CsvModelDemoApp {

    public static void main(String[] args) {

        System.out.println(
                "=== Подготовка модели к CSV ==="
        );

        Category incomeCategory = new Category("Доход");
        Category foodCategory = new Category("Еда");
        Category transferCategory = new Category("Переводы");
        Category bonusCategory = new Category("Бонусы");

        // 1. Создание транзакций с описанием

        Transaction income = new IncomeTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 9, 1),
                new BigDecimal("50000.00"),
                incomeCategory,
                "Зарплата за сентябрь"
        );

        Transaction expense = new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 9, 2),
                new BigDecimal("750.00"),
                foodCategory,
                "Обед"
        );

        TransferTransaction outgoingTransfer =
                new TransferTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 9, 3),
                        new BigDecimal("5000.00"),
                        transferCategory,
                        false,
                        "Перевод другу"
                );

        TransferTransaction incomingTransfer =
                new TransferTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 9, 4),
                        new BigDecimal("2000.00"),
                        transferCategory,
                        true,
                        "Возврат перевода"
                );

        Transaction cashback = new CashbackTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 9, 5),
                new BigDecimal("50.00"),
                bonusCategory,
                "Кэшбэк за покупку"
        );

        // 2. Создание списка

        List<Transaction> transactions = new ArrayList<>();

        transactions.add(income);
        transactions.add(expense);
        transactions.add(outgoingTransfer);
        transactions.add(incomingTransfer);
        transactions.add(cashback);

        System.out.println();
        System.out.println("=== 1. Проверка описаний ===");

        BigDecimal total = BigDecimal.ZERO;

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

            total = total.add(transaction.balanceImpact());
        }

        System.out.println();
        System.out.println(
                "Количество операций: " + transactions.size()
        );

        System.out.println(
                "Общее влияние на баланс: " + total
        );

        // 3. Проверка направления переводов

        System.out.println();
        System.out.println(
                "=== 2. Проверка направления переводов ==="
        );

        System.out.println(
                "Исходящий перевод: "
                        + !outgoingTransfer.isIncoming()
        );

        System.out.println(
                "Входящий перевод: "
                        + incomingTransfer.isIncoming()
        );

        // 4. Проверка старого конструктора

        System.out.println();
        System.out.println(
                "=== 3. Совместимость с ЛР №5 ==="
        );

        Transaction oldTransaction = new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 9, 6),
                new BigDecimal("100.00"),
                foodCategory
        );

        System.out.println(
                "Старый конструктор работает: "
                        + oldTransaction.getDescription().isEmpty()
        );

        // 5. Проверка ограничений CSV

        System.out.println();
        System.out.println(
                "=== 4. Проверка ограничений CSV ==="
        );

        boolean separatorRejected = false;

        try {

            new ExpenseTransaction(
                    UUID.randomUUID(),
                    LocalDate.of(2026, 9, 7),
                    new BigDecimal("200.00"),
                    foodCategory,
                    "Обед;кофе"
            );

        } catch (IllegalArgumentException e) {
            separatorRejected = true;
        }

        System.out.println(
                "Разделитель ; запрещён: "
                        + separatorRejected
        );

        System.out.println(
                "Русское описание сохранено: "
                        + expense.getDescription().equals("Обед")
        );

        // 6. Итоговая проверка

        boolean correct =
                transactions.size() == 5
                        && total.compareTo(
                        new BigDecimal("46300.00")
                ) == 0
                        && !outgoingTransfer.isIncoming()
                        && incomingTransfer.isIncoming()
                        && oldTransaction.getDescription().isEmpty()
                        && separatorRejected;

        if (!correct) {
            throw new AssertionError(
                    "Ошибка при проверке объектной модели"
            );
        }

        System.out.println();
        System.out.println(
                "Модель готова к файловому хранению."
        );
    }
}