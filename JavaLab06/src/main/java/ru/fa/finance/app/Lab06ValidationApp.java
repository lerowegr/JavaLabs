
package ru.fa.finance.app;

import ru.fa.finance.model.*;
import ru.fa.finance.repository.CsvTransactionFileRepository;
import ru.fa.finance.repository.TransactionFileRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Lab06ValidationApp {

    private static final Logger LOGGER =
            Logger.getLogger(Lab06ValidationApp.class.getName());

    private static final String HEADER =
            "id;date;type;amount;category;description";

    private static int passedTests = 0;

    public static void main(String[] args) {

        try {
            runTests();

        } catch (IOException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Ошибка итогового тестирования файлов",
                    e
            );

            System.err.println(
                    "Ошибка файловой операции: " + e.getMessage()
            );

            throw new IllegalStateException(
                    "Итоговое тестирование не завершено",
                    e
            );
        }
    }

    private static void runTests() throws IOException {

        System.out.println(
                "=== Итоговое тестирование ЛР №6 ==="
        );

        // Отдельный каталог для тестовых данных

        Path baseDir = Path.of("data", "lab06-validation");

        Files.createDirectories(baseDir);

        // Каждый запуск использует новую вложенную папку

        Path runDir = baseDir.resolve(
                "run-" + UUID.randomUUID()
        );

        Path nestedDir = runDir.resolve("nested");

        Path csv = nestedDir.resolve("transactions.csv");

        TransactionFileRepository repository =
                new CsvTransactionFileRepository();

        List<Transaction> original = createTransactions();

        testSaveAndLoad(
                repository,
                csv,
                nestedDir,
                original
        );

        testResourceClosing(
                repository,
                csv,
                original
        );

        testErrors(
                repository,
                runDir
        );

        testEmptyList(
                repository,
                runDir
        );

        testOverwrite(
                repository,
                runDir,
                original
        );

        System.out.println();
        System.out.println("=== ИТОГ ===");

        System.out.println(
                "Успешно пройдено проверок: "
                        + passedTests
        );

        if (passedTests != 17) {
            throw new AssertionError(
                    "Выполнены не все проверки"
            );
        }

        System.out.println(
                "Все проверки ЛР №6 завершены успешно."
        );

        System.out.println(
                "Проверенные файлы: " + runDir
        );
    }

    // 1. Проверка сохранения и загрузки CSV

    private static void testSaveAndLoad(
            TransactionFileRepository repository,
            Path csv,
            Path nestedDir,
            List<Transaction> original
    ) throws IOException {

        System.out.println();
        System.out.println(
                "=== 1. Сохранение и загрузка CSV ==="
        );

        // Каталог nested ещё не существует

        repository.save(csv, original);

        check(
                Files.isDirectory(nestedDir),
                "Каталог создан автоматически"
        );

        check(
                Files.isRegularFile(csv),
                "CSV-файл создан"
        );

        List<String> lines = Files.readAllLines(
                csv,
                StandardCharsets.UTF_8
        );

        check(
                !lines.isEmpty()
                        && lines.get(0).equals(HEADER),
                "Заголовок CSV корректен"
        );

        boolean structureCorrect =
                lines.size() == 6;

        for (String line : lines) {

            String[] fields = line.split(";", -1);

            if (fields.length != 6) {
                structureCorrect = false;
            }
        }

        check(
                structureCorrect,
                "Количество строк и полей корректно"
        );

        check(
                Files.size(csv) > 0,
                "Размер CSV-файла больше нуля"
        );

        // Загрузка транзакций

        List<Transaction> loaded =
                repository.load(csv);

        check(
                loaded.size() == 5,
                "Загружено пять транзакций"
        );

        check(
                compareTransactions(original, loaded),
                "Все поля транзакций совпадают"
        );

        // Проверка русских символов

        boolean russianCorrect =
                loaded.get(0).getDescription().equals(
                        "Зарплата за сентябрь"
                )
                        && loaded.get(1).getDescription()
                        .equals("Обед")
                        && loaded.get(1).getCategory()
                        .getName().equals("Еда");

        check(
                russianCorrect,
                "Русские символы UTF-8 сохранены"
        );

        // Проверка направления переводов

        TransferTransaction outgoing =
                (TransferTransaction) loaded.get(2);

        TransferTransaction incoming =
                (TransferTransaction) loaded.get(3);

        boolean transfersCorrect =
                !outgoing.isIncoming()
                        && incoming.isIncoming();

        check(
                transfersCorrect,
                "Направления переводов сохранены"
        );

        // Проверка баланса

        BigDecimal originalTotal =
                calculateTotal(original);

        BigDecimal loadedTotal =
                calculateTotal(loaded);

        check(
                originalTotal.compareTo(loadedTotal) == 0
                        && loadedTotal.compareTo(
                        new BigDecimal("46300.00")
                ) == 0,
                "Баланс после загрузки совпадает"
        );

        System.out.println(
                "Общее влияние на баланс: " + loadedTotal
        );
    }

    // 2. Проверка доступности файла после закрытия потоков

    private static void testResourceClosing(
            TransactionFileRepository repository,
            Path csv,
            List<Transaction> original
    ) throws IOException {

        System.out.println();
        System.out.println(
                "=== 2. Проверка файловых ресурсов ==="
        );

        // После save() и load() потоки должны быть закрыты

        Path renamed = csv.resolveSibling(
                "transactions-renamed.csv"
        );

        Files.move(
                csv,
                renamed,
                StandardCopyOption.REPLACE_EXISTING
        );

        boolean renamedSuccessfully =
                Files.isRegularFile(renamed);

        Files.move(
                renamed,
                csv,
                StandardCopyOption.REPLACE_EXISTING
        );

        check(
                renamedSuccessfully
                        && Files.isRegularFile(csv),
                "Файл доступен после завершения ввода-вывода"
        );

        // Повторное чтение файла

        List<Transaction> loadedAgain =
                repository.load(csv);

        check(
                compareTransactions(original, loadedAgain),
                "Повторное чтение выполняется корректно"
        );
    }

    // 3. Проверка обработки ошибок

    private static void testErrors(
            TransactionFileRepository repository,
            Path runDir
    ) throws IOException {

        System.out.println();
        System.out.println(
                "=== 3. Обработка ошибок ==="
        );

        // Несуществующий файл

        Path missing = runDir.resolve(
                "missing-" + UUID.randomUUID() + ".csv"
        );

        boolean missingHandled = false;

        try {

            repository.load(missing);

        } catch (NoSuchFileException e) {

            missingHandled = true;
        }

        check(
                missingHandled
                        && Files.notExists(missing),
                "Несуществующий файл обрабатывается предсказуемо"
        );

        // Некорректный заголовок

        Path invalidHeader = runDir.resolve(
                "invalid-header.csv"
        );

        Files.writeString(
                invalidHeader,
                "id,date,type,amount,category,description\n",
                StandardCharsets.UTF_8
        );

        boolean headerHandled = false;

        try {

            repository.load(invalidHeader);

        } catch (IOException e) {

            headerHandled =
                    e.getMessage().contains(
                            "Некорректный заголовок"
                    );
        }

        check(
                headerHandled,
                "Некорректный заголовок вызывает IOException"
        );

        // Некорректная сумма

        Path invalidAmount = runDir.resolve(
                "invalid-amount.csv"
        );

        String invalidContent =
                HEADER + "\n"
                        + "11111111-1111-1111-1111-111111111111;"
                        + "2026-09-01;"
                        + "EXPENSE;"
                        + "not-a-number;"
                        + "Еда;"
                        + "Обед\n";

        Files.writeString(
                invalidAmount,
                invalidContent,
                StandardCharsets.UTF_8
        );

        boolean amountHandled = false;

        try {

            repository.load(invalidAmount);

        } catch (IOException e) {

            amountHandled =
                    e.getMessage().contains("строке 2")
                            && e.getCause()
                            instanceof NumberFormatException;
        }

        check(
                amountHandled,
                "Некорректная сумма сохраняет причину ошибки"
        );
    }

    // 4. Проверка пустого списка

    private static void testEmptyList(
            TransactionFileRepository repository,
            Path runDir
    ) throws IOException {

        System.out.println();
        System.out.println(
                "=== 4. Проверка пустого списка ==="
        );

        Path emptyFile = runDir.resolve(
                "empty-transactions.csv"
        );

        List<Transaction> emptyList =
                new ArrayList<>();

        repository.save(emptyFile, emptyList);

        List<Transaction> loaded =
                repository.load(emptyFile);

        String content = Files.readString(
                emptyFile,
                StandardCharsets.UTF_8
        );

        check(
                loaded.isEmpty()
                        && content.trim().equals(HEADER),
                "Пустой список сохраняется и загружается"
        );
    }

    // 5. Проверка повторной записи

    private static void testOverwrite(
            TransactionFileRepository repository,
            Path runDir,
            List<Transaction> original
    ) throws IOException {

        System.out.println();
        System.out.println(
                "=== 5. Проверка повторной записи ==="
        );

        Path overwriteFile = runDir.resolve(
                "overwrite-transactions.csv"
        );

        // Первая запись

        repository.save(overwriteFile, original);

        // Вторая запись содержит только одну транзакцию

        List<Transaction> oneTransaction =
                new ArrayList<>();

        oneTransaction.add(original.get(0));

        repository.save(
                overwriteFile,
                oneTransaction
        );

        List<Transaction> loaded =
                repository.load(overwriteFile);

        List<String> lines = Files.readAllLines(
                overwriteFile,
                StandardCharsets.UTF_8
        );

        check(
                loaded.size() == 1
                        && loaded.get(0).getId()
                        .equals(original.get(0).getId())
                        && lines.size() == 2,
                "Повторная запись заменяет старые данные"
        );
    }

    // Создание пяти тестовых транзакций

    private static List<Transaction> createTransactions() {

        List<Transaction> transactions = new ArrayList<>();

        Category income = new Category("Доход");
        Category food = new Category("Еда");
        Category transfers = new Category("Переводы");
        Category bonuses = new Category("Бонусы");

        transactions.add(new IncomeTransaction(
                UUID.fromString(
                        "30000000-0000-0000-0000-000000000001"
                ),
                LocalDate.of(2026, 9, 1),
                new BigDecimal("50000.00"),
                income,
                "Зарплата за сентябрь"
        ));

        transactions.add(new ExpenseTransaction(
                UUID.fromString(
                        "30000000-0000-0000-0000-000000000002"
                ),
                LocalDate.of(2026, 9, 2),
                new BigDecimal("750.00"),
                food,
                "Обед"
        ));

        transactions.add(new TransferTransaction(
                UUID.fromString(
                        "30000000-0000-0000-0000-000000000003"
                ),
                LocalDate.of(2026, 9, 3),
                new BigDecimal("5000.00"),
                transfers,
                false,
                "Перевод другу"
        ));

        transactions.add(new TransferTransaction(
                UUID.fromString(
                        "30000000-0000-0000-0000-000000000004"
                ),
                LocalDate.of(2026, 9, 4),
                new BigDecimal("2000.00"),
                transfers,
                true,
                "Возврат перевода"
        ));

        transactions.add(new CashbackTransaction(
                UUID.fromString(
                        "30000000-0000-0000-0000-000000000005"
                ),
                LocalDate.of(2026, 9, 5),
                new BigDecimal("50.00"),
                bonuses,
                "Кэшбэк за покупку"
        ));

        return transactions;
    }

    // Сравнение всех полей транзакций

    private static boolean compareTransactions(
            List<Transaction> original,
            List<Transaction> loaded
    ) {

        if (original.size() != loaded.size()) {
            return false;
        }

        for (int i = 0; i < original.size(); i++) {

            Transaction first = original.get(i);
            Transaction second = loaded.get(i);

            if (!first.getClass().equals(second.getClass())) {
                return false;
            }

            if (!first.getId().equals(second.getId())) {
                return false;
            }

            if (!first.getDate().equals(second.getDate())) {
                return false;
            }

            if (!first.getAmount().equals(second.getAmount())) {
                return false;
            }

            if (!first.getCategory().getName().equals(
                    second.getCategory().getName()
            )) {
                return false;
            }

            if (!first.getDescription().equals(
                    second.getDescription()
            )) {
                return false;
            }

            if (first instanceof TransferTransaction) {

                TransferTransaction firstTransfer =
                        (TransferTransaction) first;

                TransferTransaction secondTransfer =
                        (TransferTransaction) second;

                if (firstTransfer.isIncoming()
                        != secondTransfer.isIncoming()) {
                    return false;
                }
            }
        }

        return true;
    }

    // Подсчёт общего влияния на баланс

    private static BigDecimal calculateTotal(
            List<Transaction> transactions
    ) {

        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            total = total.add(
                    transaction.balanceImpact()
            );
        }

        return total;
    }

    // Универсальная автоматическая проверка

    private static void check(
            boolean condition,
            String description
    ) {

        if (!condition) {

            System.out.println(
                    "[FAIL] " + description
            );

            throw new AssertionError(
                    "Проверка не пройдена: " + description
            );
        }

        passedTests++;

        System.out.println(
                "[OK] " + description
        );
    }
}