package ru.fa.finance.app;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.IncomeTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.repository.Repository;
import ru.fa.finance.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public class RepositoryDemoApp {

    public static void main(String[] args) {

        System.out.println("=== Работа с Repository ===");

        Repository<Transaction, UUID> repository =
                new TransactionRepository();

        Category salary = new Category("Доход");
        Category shopping = new Category("Покупки");

        UUID incomeId = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        UUID expenseId = UUID.fromString(
                "22222222-2222-2222-2222-222222222222"
        );

        Transaction income = new IncomeTransaction(
                incomeId,
                LocalDate.of(2026, 10, 1),
                new BigDecimal("50000.00"),
                salary
        );

        Transaction expense = new ExpenseTransaction(
                expenseId,
                LocalDate.of(2026, 10, 2),
                new BigDecimal("12000.00"),
                shopping
        );

        // 1. Сохранение транзакций

        repository.save(income);
        repository.save(expense);

        System.out.println();
        System.out.println("=== 1. Сохранение ===");

        System.out.println(
                "Количество транзакций: "
                        + repository.findAll().size()
        );

        // 2. Поиск существующей транзакции

        System.out.println();
        System.out.println("=== 2. Поиск по UUID ===");

        Optional<Transaction> found =
                repository.findById(incomeId);

        if (found.isPresent()) {

            Transaction transaction = found.get();

            System.out.println("Транзакция найдена: true");

            System.out.println(
                    "Тип: "
                            + transaction.getClass().getSimpleName()
            );

            System.out.println(
                    "Сумма: " + transaction.getAmount()
            );

        } else {
            System.out.println("Транзакция найдена: false");
        }

        // 3. Поиск отсутствующей транзакции

        System.out.println();
        System.out.println("=== 3. Optional.empty ===");

        UUID unknownId = UUID.fromString(
                "99999999-9999-9999-9999-999999999999"
        );

        Optional<Transaction> missing =
                repository.findById(unknownId);

        System.out.println(
                "Несуществующая транзакция найдена: "
                        + missing.isPresent()
        );

        System.out.println(
                "Результат поиска: " + missing
        );

        // 4. Получение всех транзакций

        System.out.println();
        System.out.println("=== 4. Получение всех записей ===");

        for (Transaction transaction : repository.findAll()) {

            System.out.println(
                    transaction.getClass().getSimpleName()
                            + " | "
                            + transaction.getAmount()
            );
        }

        // 5. Удаление транзакции

        System.out.println();
        System.out.println("=== 5. Удаление ===");

        boolean deleted = repository.deleteById(expenseId);

        System.out.println(
                "Расход удалён: " + deleted
        );

        System.out.println(
                "Количество после удаления: "
                        + repository.findAll().size()
        );

        System.out.println(
                "Удалённая транзакция существует: "
                        + repository.findById(expenseId).isPresent()
        );

        System.out.println();
        System.out.println("Работа репозитория завершена.");
    }
}