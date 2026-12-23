
package ru.fa.finance.service;

import ru.fa.finance.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TransactionSampleData {

    public static List<Transaction> createTransactions() {

        List<Transaction> transactions = new ArrayList<>();

        // Создание категорий

        Category salary = new Category("Доход");
        Category food = new Category("Еда");
        Category transport = new Category("Транспорт");
        Category shopping = new Category("Покупки");
        Category entertainment = new Category("Развлечения");
        Category transfers = new Category("Переводы");
        Category bonuses = new Category("Бонусы");

        // 1. Доход

        transactions.add(new IncomeTransaction(
                new UUID(0, 1),
                LocalDate.of(2026, 9, 1),
                new BigDecimal("50000.00"),
                salary,
                "Зарплата за сентябрь"
        ));

        // 2. Расход на питание

        transactions.add(new ExpenseTransaction(
                new UUID(0, 2),
                LocalDate.of(2026, 9, 2),
                new BigDecimal("750.00"),
                food,
                "Обед в кафе"
        ));

        // 3. Расход на питание

        transactions.add(new ExpenseTransaction(
                new UUID(0, 3),
                LocalDate.of(2026, 9, 3),
                new BigDecimal("1250.00"),
                food,
                "Покупка продуктов"
        ));

        // 4. Расход на транспорт

        transactions.add(new ExpenseTransaction(
                new UUID(0, 4),
                LocalDate.of(2026, 9, 4),
                new BigDecimal("300.00"),
                transport,
                "Поездка на метро"
        ));

        // 5. Расход на покупки

        transactions.add(new ExpenseTransaction(
                new UUID(0, 5),
                LocalDate.of(2026, 9, 5),
                new BigDecimal("2500.00"),
                shopping,
                "Покупка одежды"
        ));

        // 6. Расход на покупки

        transactions.add(new ExpenseTransaction(
                new UUID(0, 6),
                LocalDate.of(2026, 9, 7),
                new BigDecimal("4000.00"),
                shopping,
                "Покупка наушников"
        ));

        // 7. Расход на питание

        transactions.add(new ExpenseTransaction(
                new UUID(0, 7),
                LocalDate.of(2026, 9, 9),
                new BigDecimal("900.00"),
                food,
                "Ужин в ресторане"
        ));

        // 8. Расход на транспорт

        transactions.add(new ExpenseTransaction(
                new UUID(0, 8),
                LocalDate.of(2026, 9, 12),
                new BigDecimal("1500.00"),
                transport,
                "Поездка на такси"
        ));

        // 9. Расход на развлечения

        transactions.add(new ExpenseTransaction(
                new UUID(0, 9),
                LocalDate.of(2026, 9, 14),
                new BigDecimal("600.00"),
                entertainment,
                "Билет в кино"
        ));

        // 10. Исходящий перевод

        transactions.add(new TransferTransaction(
                new UUID(0, 10),
                LocalDate.of(2026, 9, 15),
                new BigDecimal("5000.00"),
                transfers,
                false,
                "Перевод другу"
        ));

        // 11. Входящий перевод

        transactions.add(new TransferTransaction(
                new UUID(0, 11),
                LocalDate.of(2026, 9, 16),
                new BigDecimal("2000.00"),
                transfers,
                true,
                "Возврат долга"
        ));

        // 12. Кэшбэк

        transactions.add(new CashbackTransaction(
                new UUID(0, 12),
                LocalDate.of(2026, 9, 17),
                new BigDecimal("150.00"),
                bonuses,
                "Кэшбэк за покупки"
        ));

        return transactions;
    }
}