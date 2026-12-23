package ru.fa.finance.app;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.IncomeTransaction;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.SavingsGoal;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.repository.InMemoryRepository;
import ru.fa.finance.repository.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class InMemoryRepositoryDemoApp {

    public static void main(String[] args) {

        // 1. Репозиторий транзакций

        Repository<Transaction, UUID> transactionRepository =
                new InMemoryRepository<>();

        Category incomeCategory = new Category("Доход");
        Category expenseCategory = new Category("Покупки");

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
                incomeCategory
        );

        Transaction expense = new ExpenseTransaction(
                expenseId,
                LocalDate.of(2026, 10, 2),
                new BigDecimal("12000.00"),
                expenseCategory
        );

        transactionRepository.save(income);
        transactionRepository.save(expense);

        System.out.println(
                "=== 1. Универсальный репозиторий транзакций ==="
        );

        System.out.println(
                "После сохранения: "
                        + transactionRepository.findAll().size()
        );

        Optional<Transaction> found =
                transactionRepository.findById(incomeId);

        System.out.println(
                "Доход найден: " + found.isPresent()
        );

        if (found.isPresent()) {
            System.out.println(
                    "Сумма дохода: " + found.get().getAmount()
            );
        }

        UUID unknownId = UUID.fromString(
                "99999999-9999-9999-9999-999999999999"
        );

        System.out.println(
                "Неизвестный UUID: "
                        + transactionRepository.findById(unknownId)
        );

        // 2. Обновление транзакции с существующим UUID

        Transaction updatedIncome = new IncomeTransaction(
                incomeId,
                LocalDate.of(2026, 10, 1),
                new BigDecimal("55000.00"),
                incomeCategory
        );

        transactionRepository.save(updatedIncome);

        Transaction savedIncome =
                transactionRepository.findById(incomeId).orElseThrow();

        System.out.println(
                "После изменения: " + savedIncome.getAmount()
        );

        System.out.println(
                "Количество после обновления: "
                        + transactionRepository.findAll().size()
        );

        // 3. Проверка защитного копирования списка

        List<Transaction> copiedList =
                transactionRepository.findAll();

        copiedList.clear();

        System.out.println(
                "После очистки копии в репозитории: "
                        + transactionRepository.findAll().size()
        );

        // 4. Удаление транзакции

        boolean deleted =
                transactionRepository.deleteById(expenseId);

        boolean deletedAgain =
                transactionRepository.deleteById(expenseId);

        System.out.println(
                "Удаление расхода: " + deleted
        );

        System.out.println(
                "Повторное удаление: " + deletedAgain
        );

        System.out.println(
                "После удаления: "
                        + transactionRepository.findAll().size()
        );

        // 5. Репозиторий накопительных целей

        System.out.println();
        System.out.println(
                "=== 2. Универсальный репозиторий накопительных целей ==="
        );

        Repository<SavingsGoal, String> goalRepository =
                new InMemoryRepository<>();

        SavingsGoal laptopGoal = new SavingsGoal(
                "goal-1",
                "Ноутбук",
                new BigDecimal("120000.00")
        );

        SavingsGoal vacationGoal = new SavingsGoal(
                "goal-2",
                "Отпуск",
                new BigDecimal("80000.00")
        );

        goalRepository.save(laptopGoal);
        goalRepository.save(vacationGoal);

        System.out.println(
                "Количество целей: "
                        + goalRepository.findAll().size()
        );

        Optional<SavingsGoal> foundGoal =
                goalRepository.findById("goal-1");

        if (foundGoal.isPresent()) {
            System.out.println(
                    "Найдена цель: " + foundGoal.get()
            );
        }

        System.out.println(
                "Неизвестный ID: "
                        + goalRepository.findById("goal-999")
        );

        System.out.println(
                "Удаление цели: "
                        + goalRepository.deleteById("goal-2")
        );

        System.out.println(
                "Осталось целей: "
                        + goalRepository.findAll().size()
        );

        // 6. Проверка обработки null

        System.out.println();
        System.out.println(
                "=== 3. Проверка ограничений ==="
        );

        boolean nullRejected = false;

        try {
            transactionRepository.save(null);

        } catch (IllegalArgumentException e) {
            nullRejected = true;
        }

        System.out.println(
                "save(null) отклонён: " + nullRejected
        );

        if (!nullRejected) {
            throw new AssertionError(
                    "Репозиторий должен отклонять null"
            );
        }

        System.out.println();
        System.out.println(
                "Все проверки завершены успешно."
        );
    }
}