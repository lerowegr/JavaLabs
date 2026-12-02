package ru.fa.finance.app;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.model.TransactionType;
import ru.fa.finance.model.Wallet;
import ru.fa.finance.service.TransactionCalculator;
import ru.fa.finance.service.TransactionPrinter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FinanceApp {

    public static void main(String[] args) {

        // Категории
        Category salary = new Category(1, "Зарплата");
        Category food = new Category(2, "Еда");
        Category transport = new Category(3, "Транспорт");
        Category entertainment = new Category(4, "Развлечения");

        // Два кошелька
        Wallet mainWallet = new Wallet(
                "Основной",
                new BigDecimal("50000.00")
        );

        Wallet savingsWallet = new Wallet(
                "Накопления",
                new BigDecimal("25000.00")
        );

        // Транзакции
        List<Transaction> transactions = new ArrayList<>();

        transactions.add(new Transaction(
                1,
                new BigDecimal("50000.00"),
                LocalDate.of(2026, 10, 1),
                TransactionType.INCOME,
                salary,
                "Зарплата"
        ));

        transactions.add(new Transaction(
                2,
                new BigDecimal("1200.00"),
                LocalDate.of(2026, 10, 2),
                TransactionType.EXPENSE,
                food,
                "Продукты"
        ));

        transactions.add(new Transaction(
                3,
                new BigDecimal("300.00"),
                LocalDate.of(2026, 10, 3),
                TransactionType.EXPENSE,
                transport,
                "Метро"
        ));

        // Использование второго конструктора без описания
        transactions.add(new Transaction(
                4,
                new BigDecimal("2500.00"),
                LocalDate.of(2026, 10, 4),
                TransactionType.EXPENSE,
                entertainment
        ));

        transactions.add(new Transaction(
                5,
                new BigDecimal("1000.00"),
                LocalDate.of(2026, 10, 5),
                TransactionType.INCOME,
                salary,
                "Подработка"
        ));

        TransactionPrinter printer = new TransactionPrinter();
        TransactionCalculator calculator = new TransactionCalculator();

        System.out.println("=== Транзакции ===");

        for (Transaction transaction : transactions) {
            printer.print(transaction);
        }

        System.out.println();
        System.out.println("=== Кошельки ===");

        System.out.printf(
                "%s: %s%n",
                mainWallet.getName(),
                mainWallet.getBalance()
        );

        System.out.printf(
                "%s: %s%n",
                savingsWallet.getName(),
                savingsWallet.getBalance()
        );

        System.out.println();
        System.out.println("=== Итоги ===");

        System.out.println(
                "Доходы: " +
                        calculator.totalByType(
                                transactions,
                                TransactionType.INCOME
                        )
        );

        System.out.println(
                "Расходы: " +
                        calculator.totalByType(
                                transactions,
                                TransactionType.EXPENSE
                        )
        );

        System.out.println(
                "Баланс по транзакциям: " +
                        calculator.balance(transactions)
        );

        System.out.println(
                "Средний расход: " +
                        calculator.averageExpense(transactions)
        );
    }
}