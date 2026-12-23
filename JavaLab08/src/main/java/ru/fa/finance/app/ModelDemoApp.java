package ru.fa.finance.app;

import ru.fa.finance.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class ModelDemoApp {

    public static void main(String[] args) {

        Category salary = new Category("Доход");
        Category shopping = new Category("Покупки");
        Category transfers = new Category("Переводы");
        Category bonuses = new Category("Бонусы");

        Transaction[] transactions = {

                new IncomeTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 1),
                        new BigDecimal("50000.00"),
                        salary
                ),

                new ExpenseTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 2),
                        new BigDecimal("12000.00"),
                        shopping
                ),

                new TransferTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 3),
                        new BigDecimal("5000.00"),
                        transfers,
                        false
                ),

                new TransferTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 4),
                        new BigDecimal("2000.00"),
                        transfers,
                        true
                ),

                new CashbackTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 5),
                        new BigDecimal("500.00"),
                        bonuses
                )
        };

        System.out.println("=== Финансовые транзакции ===");

        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            System.out.println(
                    transaction.getClass().getSimpleName()
                            + " | "
                            + transaction.getDate()
                            + " | "
                            + transaction.getCategory().getName()
                            + " | "
                            + transaction.balanceImpact()
            );

            total = total.add(transaction.balanceImpact());
        }

        System.out.println();
        System.out.println(
                "Количество транзакций: " + transactions.length
        );

        System.out.println(
                "Общее влияние на баланс: " + total
        );

        System.out.println();
        System.out.println("=== Проверка категорий ===");

        Category duplicate = new Category("покупки");

        System.out.println(
                "Категории равны: "
                        + shopping.equals(duplicate)
        );

        System.out.println(
                "Хеш-коды совпадают: "
                        + (shopping.hashCode()
                        == duplicate.hashCode())
        );
    }
}