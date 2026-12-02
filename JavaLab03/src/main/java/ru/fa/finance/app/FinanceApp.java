package ru.fa.finance.app;

import ru.fa.finance.model.CashbackTransaction;
import ru.fa.finance.model.Commissionable;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.IncomeTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.model.TransferTransaction;
import ru.fa.finance.service.TransactionCalculator;
import ru.fa.finance.service.TransactionPrinter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class FinanceApp {

    public static void main(String[] args) {

        IncomeTransaction income = new IncomeTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 1),
                new BigDecimal("50000.00")
        );

        ExpenseTransaction expense = new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 2),
                new BigDecimal("12000.00")
        );

        TransferTransaction outgoingTransfer = new TransferTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 3),
                new BigDecimal("5000.00"),
                false
        );

        TransferTransaction incomingTransfer = new TransferTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 4),
                new BigDecimal("2000.00"),
                true
        );

        CashbackTransaction cashback = new CashbackTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 5),
                new BigDecimal("500.00")
        );

        Transaction[] transactions = {
                income,
                expense,
                outgoingTransfer,
                incomingTransfer,
                cashback
        };

        TransactionPrinter printer = new TransactionPrinter();
        TransactionCalculator calculator = new TransactionCalculator();

        System.out.println("=== Транзакции ===");

        printer.print(transactions);

        BigDecimal totalImpact =
                calculator.calculateTotalImpact(transactions);

        System.out.println();
        System.out.println(
                "Общее влияние на баланс: " + totalImpact
        );

        System.out.println();
        System.out.println("=== Комиссия ===");

        Commissionable commissionable = outgoingTransfer;

        System.out.println(
                "Комиссия исходящего перевода: "
                        + commissionable.commission()
        );

        System.out.println();
        System.out.println("=== Проверка методов Object ===");

        UUID sameId = UUID.randomUUID();

        Transaction t1 = new IncomeTransaction(
                sameId,
                LocalDate.of(2026, 10, 10),
                new BigDecimal("1000.00")
        );

        Transaction t2 = new IncomeTransaction(
                sameId,
                LocalDate.of(2026, 10, 11),
                new BigDecimal("2000.00")
        );

        System.out.println("t1: " + t1);
        System.out.println("t2: " + t2);

        System.out.println(
                "t1.equals(t2): " + t1.equals(t2)
        );

        System.out.println(
                "hashCode равны: "
                        + (t1.hashCode() == t2.hashCode())
        );
    }
}