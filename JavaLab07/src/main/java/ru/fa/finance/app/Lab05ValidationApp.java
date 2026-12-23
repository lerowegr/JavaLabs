
package ru.fa.finance.app;

import ru.fa.finance.model.*;
import ru.fa.finance.repository.*;
import ru.fa.finance.service.GenericCollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class Lab05ValidationApp {

    private static int passedTests = 0;

    public static void main(String[] args) {

        System.out.println("=== Итоговая проверка ЛР №5 ===");

        testModels();
        testCollections();
        testRepository();
        testGenerics();
        testSorting();

        System.out.println();
        System.out.println("=== ИТОГ ===");
        System.out.println(
                "Успешно пройдено проверок: " + passedTests
        );
        System.out.println(
                "Все проверки завершены успешно."
        );
    }

    // 1. Категории, equals и hashCode

    private static void testModels() {

        System.out.println();
        System.out.println("=== 1. Проверка модели ===");

        Category shopping = new Category("Покупки");
        Category duplicate = new Category("покупки");

        check(
                shopping.equals(duplicate)
                        && shopping.hashCode() == duplicate.hashCode(),
                "equals/hashCode для Category"
        );

        Set<Category> categories = new HashSet<>();

        categories.add(shopping);
        categories.add(duplicate);
        categories.add(new Category("Доход"));

        check(
                categories.size() == 2,
                "Уникальность Set<Category>"
        );

        UUID id = UUID.randomUUID();

        Transaction first = new IncomeTransaction(
                id,
                LocalDate.of(2026, 10, 1),
                new BigDecimal("1000.00"),
                new Category("Доход")
        );

        Transaction second = new ExpenseTransaction(
                id,
                LocalDate.of(2026, 10, 2),
                new BigDecimal("2000.00"),
                shopping
        );

        check(
                first.equals(second)
                        && second.equals(first)
                        && first.hashCode() == second.hashCode(),
                "equals/hashCode для Transaction по UUID"
        );
    }

    // 2. List, Set, Map и TreeMap

    private static void testCollections() {

        System.out.println();
        System.out.println("=== 2. Проверка коллекций ===");

        List<Transaction> transactions = createTransactions();

        check(
                transactions.size() == 6,
                "Хранение транзакций в List"
        );

        Map<UUID, Transaction> byId = new HashMap<>();

        Set<Category> categories = new HashSet<>();

        Map<Category, Integer> categoryCounts =
                new HashMap<>();

        TreeMap<LocalDate, List<Transaction>> byDate =
                new TreeMap<>();

        TreeMap<LocalDate, BigDecimal> sumsByDate =
                new TreeMap<>();

        for (Transaction transaction : transactions) {

            byId.put(transaction.getId(), transaction);

            Category category = transaction.getCategory();

            categories.add(category);

            int count = categoryCounts.getOrDefault(
                    category,
                    0
            );

            categoryCounts.put(category, count + 1);

            LocalDate date = transaction.getDate();

            List<Transaction> daily = byDate.get(date);

            if (daily == null) {
                daily = new ArrayList<>();
                byDate.put(date, daily);
            }

            daily.add(transaction);

            BigDecimal sum = sumsByDate.getOrDefault(
                    date,
                    BigDecimal.ZERO
            );

            sumsByDate.put(
                    date,
                    sum.add(transaction.balanceImpact())
            );
        }

        Transaction target = transactions.get(2);

        check(
                byId.get(target.getId()) == target,
                "Поиск транзакции по UUID через Map"
        );

        LocalDate octoberSecond = LocalDate.of(2026, 10, 2);

        check(
                byDate.size() == 5
                        && byDate.get(octoberSecond).size() == 2
                        && byDate.firstKey().equals(
                        LocalDate.of(2026, 10, 1)
                ),
                "Группировка по датам через TreeMap"
        );

        check(
                sumsByDate.get(octoberSecond).compareTo(
                        new BigDecimal("-15000.00")
                ) == 0,
                "Суммирование операций по дате"
        );

        check(
                categories.size() == 4
                        && categoryCounts.get(
                        new Category("ПОКУПКИ")
                ) == 2
                        && categoryCounts.get(
                        new Category("Переводы")
                ) == 2,
                "Определение повторяющихся категорий"
        );

        Transaction removed = byId.remove(target.getId());
        boolean removedFromList = transactions.remove(removed);

        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            total = total.add(transaction.balanceImpact());
        }

        check(
                removedFromList
                        && transactions.size() == 5
                        && byId.size() == 5
                        && total.compareTo(
                        new BigDecimal("35500.00")
                ) == 0,
                "Удаление транзакции и пересчёт суммы"
        );

        check(
                !byId.containsKey(target.getId()),
                "Отсутствие удалённого UUID"
        );
    }

    // 3. CRUD, Optional и универсальность репозитория

    private static void testRepository() {

        System.out.println();
        System.out.println("=== 3. Проверка Generic Repository ===");

        Repository<Transaction, UUID> repository =
                new InMemoryRepository<>();

        Category incomeCategory = new Category("Доход");
        Category expenseCategory = new Category("Покупки");

        UUID incomeId = UUID.randomUUID();
        UUID expenseId = UUID.randomUUID();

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

        repository.save(income);
        repository.save(expense);

        check(
                repository.findAll().size() == 2,
                "CRUD: сохранение двух записей"
        );

        Optional<Transaction> found =
                repository.findById(incomeId);

        check(
                found.isPresent() && found.get() == income,
                "CRUD: поиск существующей записи"
        );

        Optional<Transaction> missing =
                repository.findById(UUID.randomUUID());

        check(
                missing.isEmpty(),
                "Поиск отсутствующего ID: Optional.empty()"
        );

        Transaction updatedIncome = new IncomeTransaction(
                incomeId,
                LocalDate.of(2026, 10, 1),
                new BigDecimal("55000.00"),
                incomeCategory
        );

        repository.save(updatedIncome);

        Transaction savedIncome =
                repository.findById(incomeId).orElseThrow();

        check(
                savedIncome.getAmount().compareTo(
                        new BigDecimal("55000.00")
                ) == 0
                        && repository.findAll().size() == 2,
                "CRUD: обновление без дублирования UUID"
        );

        List<Transaction> copy = repository.findAll();
        copy.clear();

        check(
                repository.findAll().size() == 2,
                "Защита внутренней коллекции"
        );

        boolean deleted = repository.deleteById(expenseId);

        check(
                deleted
                        && repository.findById(expenseId).isEmpty()
                        && repository.findAll().size() == 1,
                "CRUD: удаление существующей записи"
        );

        check(
                !repository.deleteById(expenseId),
                "Повторное удаление возвращает false"
        );

        boolean nullRejected = false;

        try {
            repository.save(null);
        } catch (IllegalArgumentException e) {
            nullRejected = true;
        }

        check(
                nullRejected,
                "Отклонение null в репозитории"
        );

        Repository<SavingsGoal, String> goalRepository =
                new InMemoryRepository<>();

        SavingsGoal goal = new SavingsGoal(
                "goal-1",
                "Ноутбук",
                new BigDecimal("120000.00")
        );

        goalRepository.save(goal);

        check(
                goalRepository.findById("goal-1").isPresent(),
                "Generics: репозиторий с идентификатором String"
        );

        // Следующая строка не должна компилироваться:
        // repository.save(goal);
        // SavingsGoal нельзя сохранить в Repository<Transaction, UUID>
    }

    // 4. Wildcards, PECS и Type Erasure

    private static void testGenerics() {

        System.out.println();
        System.out.println("=== 4. Проверка Generics ===");

        List<IncomeTransaction> incomes = new ArrayList<>();

        IncomeTransaction income = new IncomeTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 1),
                new BigDecimal("50000.00"),
                new Category("Доход")
        );

        incomes.add(income);

        List<Transaction> transactions = new ArrayList<>();

        GenericCollectionUtils.copy(
                incomes,
                transactions
        );

        check(
                transactions.size() == 1
                        && transactions.get(0) == income,
                "Копирование через ? extends T"
        );

        ExpenseTransaction expense = new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 2),
                new BigDecimal("5000.00"),
                new Category("Покупки")
        );

        GenericCollectionUtils.addItem(
                transactions,
                expense
        );

        check(
                transactions.size() == 2
                        && transactions.contains(expense),
                "Добавление через ? super T"
        );

        List<Object> objects = new ArrayList<>();

        GenericCollectionUtils.copy(incomes, objects);

        check(
                objects.size() == 1
                        && objects.get(0) == income,
                "Копирование в List<Object>"
        );

        List<String> strings = new ArrayList<>();
        List<Integer> integers = new ArrayList<>();

        check(
                strings.getClass().equals(integers.getClass()),
                "Type Erasure"
        );
    }

    // 5. Проверка трёх сортировок

    private static void testSorting() {

        System.out.println();
        System.out.println("=== 5. Проверка Comparator ===");

        List<Transaction> transactions = createTransactions();

        Transaction firstOriginal = transactions.get(0);

        Comparator<Transaction> dateComparator =
                Comparator.comparing(Transaction::getDate);

        List<Transaction> sortedByDate =
                new ArrayList<>(transactions);

        sortedByDate.sort(dateComparator);

        check(
                isSorted(sortedByDate, dateComparator)
                        && sortedByDate.get(0).getDate().equals(
                        LocalDate.of(2026, 10, 1)
                ),
                "Сортировка по дате"
        );

        Comparator<Transaction> amountComparator =
                Comparator.comparing(
                        Transaction::getAmount
                ).reversed();

        List<Transaction> sortedByAmount =
                new ArrayList<>(transactions);

        sortedByAmount.sort(amountComparator);

        check(
                isSorted(sortedByAmount, amountComparator)
                        && sortedByAmount.get(0).getAmount()
                        .compareTo(
                                new BigDecimal("50000.00")
                        ) == 0,
                "Сортировка по сумме"
        );

        Comparator<Transaction> categoryDateComparator =
                Comparator.comparing(
                        (Transaction t) -> t.getCategory().getName(),
                        String.CASE_INSENSITIVE_ORDER
                ).thenComparing(Transaction::getDate);

        List<Transaction> sortedByCategory =
                new ArrayList<>(transactions);

        sortedByCategory.sort(categoryDateComparator);

        check(
                isSorted(sortedByCategory, categoryDateComparator)
                        && sortedByCategory.get(0)
                        .getCategory().getName().equals("Бонусы"),
                "Сортировка по категории, затем по дате"
        );

        check(
                transactions.size() == 6
                        && transactions.get(0) == firstOriginal
                        && sortedByDate.size() == 6
                        && sortedByAmount.size() == 6
                        && sortedByCategory.size() == 6,
                "Сохранение исходной коллекции"
        );
    }

    // Общие тестовые транзакции

    private static List<Transaction> createTransactions() {

        List<Transaction> transactions = new ArrayList<>();

        Category salary = new Category("Доход");
        Category shopping = new Category("Покупки");
        Category shoppingDuplicate = new Category("покупки");
        Category transfers = new Category("Переводы");
        Category bonuses = new Category("Бонусы");

        transactions.add(new IncomeTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 1),
                new BigDecimal("50000.00"),
                salary
        ));

        transactions.add(new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 2),
                new BigDecimal("12000.00"),
                shopping
        ));

        transactions.add(new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 2),
                new BigDecimal("3000.00"),
                shoppingDuplicate
        ));

        transactions.add(new TransferTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 3),
                new BigDecimal("5000.00"),
                transfers,
                false
        ));

        transactions.add(new TransferTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 4),
                new BigDecimal("2000.00"),
                transfers,
                true
        ));

        transactions.add(new CashbackTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 10, 5),
                new BigDecimal("500.00"),
                bonuses
        ));

        return transactions;
    }

    // Проверка порядка элементов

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

    // Универсальная проверка

    private static void check(
            boolean condition,
            String description
    ) {

        if (!condition) {
            System.out.println("[FAIL] " + description);

            throw new AssertionError(
                    "Проверка не пройдена: " + description
            );
        }

        passedTests++;

        System.out.println("[OK] " + description);
    }
}