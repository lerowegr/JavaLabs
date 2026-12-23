package ru.fa.finance.app;

import ru.fa.finance.model.*;
import ru.fa.finance.service.TransactionCalculator;
import ru.fa.finance.service.TransactionPrinter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class FinanceApp {

    public static void main(String[] args) {

        Category incomeCategory = new Category("Доход");
        Category expenseCategory = new Category("Покупки");
        Category transferCategory = new Category("Переводы");
        Category cashbackCategory = new Category("Бонусы");

        TransferTransaction outgoingTransfer =
                new TransferTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 3),
                        new BigDecimal("5000.00"),
                        transferCategory,
                        false
                );

        Transaction[] transactions = {

                new IncomeTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 1),
                        new BigDecimal("50000.00"),
                        incomeCategory
                ),

                new ExpenseTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 2),
                        new BigDecimal("12000.00"),
                        expenseCategory
                ),

                outgoingTransfer,

                new TransferTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 4),
                        new BigDecimal("2000.00"),
                        transferCategory,
                        true
                ),

                new CashbackTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 5),
                        new BigDecimal("500.00"),
                        cashbackCategory
                )
        };

        TransactionPrinter printer = new TransactionPrinter();
        TransactionCalculator calculator = new TransactionCalculator();

        System.out.println("=== Финансовые операции ===");

        printer.print(transactions);

        BigDecimal total =
                calculator.calculateTotalImpact(transactions);

        System.out.println();
        System.out.println("Общее влияние на баланс: " + total);

        System.out.println(
                "Комиссия исходящего перевода: "
                        + outgoingTransfer.commission()
        );

        System.out.println();
        System.out.println("=== Проверка equals и hashCode ===");

        UUID sharedId = UUID.randomUUID();

        Transaction first = new IncomeTransaction(
                sharedId,
                LocalDate.of(2026, 10, 1),
                new BigDecimal("1000.00"),
                incomeCategory
        );

        Transaction second = new IncomeTransaction(
                sharedId,
                LocalDate.of(2026, 10, 2),
                new BigDecimal("2000.00"),
                incomeCategory
        );

        System.out.println(
                "Объекты равны: " + first.equals(second)
        );

        System.out.println(
                "Хеш-коды совпадают: "
                        + (first.hashCode() == second.hashCode())
        );
    }
}