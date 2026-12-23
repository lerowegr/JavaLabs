
package ru.fa.finance.app;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.IncomeTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.GenericCollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GenericsExperimentApp {

    public static void main(String[] args) {

        System.out.println("=== Эксперимент с Generics ===");

        // 1. Создание списков разных типов

        List<IncomeTransaction> incomes = new ArrayList<>();
        List<ExpenseTransaction> expenses = new ArrayList<>();

        Category incomeCategory = new Category("Доход");
        Category expenseCategory = new Category("Покупки");

        incomes.add(new IncomeTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 1),
                new BigDecimal("50000.00"),
                incomeCategory
        ));

        incomes.add(new IncomeTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 2),
                new BigDecimal("20000.00"),
                incomeCategory
        ));

        expenses.add(new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 3),
                new BigDecimal("12000.00"),
                expenseCategory
        ));

        // 2. Использование ? extends T и ? super T

        System.out.println();
        System.out.println("=== 1. Копирование коллекций ===");

        List<Transaction> transactions = new ArrayList<>();

        GenericCollectionUtils.copy(
                incomes,
                transactions
        );

        GenericCollectionUtils.copy(
                expenses,
                transactions
        );

        System.out.println(
                "Количество доходов: " + incomes.size()
        );

        System.out.println(
                "Количество расходов: " + expenses.size()
        );

        System.out.println(
                "Количество после копирования: "
                        + transactions.size()
        );

        for (Transaction transaction : transactions) {
            System.out.println(
                    transaction.getClass().getSimpleName()
                            + " | "
                            + transaction.getAmount()
            );
        }

        // 3. Добавление через ? super T

        System.out.println();
        System.out.println("=== 2. Добавление элемента ===");

        ExpenseTransaction additionalExpense =
                new ExpenseTransaction(
                        UUID.randomUUID(),
                        LocalDate.of(2026, 10, 4),
                        new BigDecimal("3000.00"),
                        expenseCategory
                );

        GenericCollectionUtils.addItem(
                transactions,
                additionalExpense
        );

        System.out.println(
                "Количество после добавления: "
                        + transactions.size()
        );

        // 4. Копирование в коллекцию Object

        System.out.println();
        System.out.println("=== 3. Копирование в List<Object> ===");

        List<Object> objects = new ArrayList<>();

        GenericCollectionUtils.copy(
                incomes,
                objects
        );

        System.out.println(
                "Количество объектов: " + objects.size()
        );

        System.out.println(
                "Тип первого объекта: "
                        + objects.get(0).getClass().getSimpleName()
        );

        // 5. Расчёт влияния на баланс

        System.out.println();
        System.out.println("=== 4. Проверка транзакций ===");

        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            total = total.add(transaction.balanceImpact());
        }

        System.out.println(
                "Общее влияние на баланс: " + total
        );

        // 6. Эксперимент с Type Erasure

        System.out.println();
        System.out.println("=== 5. Type Erasure ===");

        List<String> strings = new ArrayList<>();
        List<Integer> integers = new ArrayList<>();

        strings.add("Java");
        integers.add(100);

        boolean sameClass =
                strings.getClass() == integers.getClass();

        System.out.println(
                "Классы одинаковые: " + sameClass
        );

        System.out.println(
                "Класс List<String>: "
                        + strings.getClass().getName()
        );

        System.out.println(
                "Класс List<Integer>: "
                        + integers.getClass().getName()
        );

        // 7. Проверка безопасности типов

        System.out.println();
        System.out.println("=== 6. Безопасность типов ===");

        List<String> names = new ArrayList<>();

        names.add("Основной");
        names.add("Накопления");

        // names.add(100);
        // Ошибка компиляции: Integer нельзя добавить в List<String>

        System.out.println(
                "Количество строк: " + names.size()
        );

        System.out.println(
                "Первый элемент: " + names.get(0)
        );

        // 8. Автоматические проверки

        System.out.println();
        System.out.println("=== 7. Проверка результатов ===");

        boolean copyCorrect = transactions.size() == 4;
        boolean objectCopyCorrect = objects.size() == 2;

        boolean totalCorrect =
                total.compareTo(new BigDecimal("55000.00")) == 0;

        if (!copyCorrect || !objectCopyCorrect
                || !totalCorrect || !sameClass) {
            throw new AssertionError(
                    "Проверка Generics не пройдена"
            );
        }

        System.out.println(
                "Копирование выполнено корректно: " + copyCorrect
        );

        System.out.println(
                "Копирование в Object выполнено: "
                        + objectCopyCorrect
        );

        System.out.println(
                "Расчёт суммы корректен: " + totalCorrect
        );

        System.out.println(
                "Type Erasure подтверждён: " + sameClass
        );

        System.out.println();
        System.out.println(
                "Все проверки Generics завершены успешно."
        );
    }
}
