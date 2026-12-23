
package ru.fa.finance.app;

import ru.fa.finance.model.Category;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.repository.CsvTransactionFileRepository;
import ru.fa.finance.repository.TransactionFileRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileErrorDemoApp {

    private static final Logger LOGGER =
            Logger.getLogger(FileErrorDemoApp.class.getName());

    private static int passedChecks = 0;

    public static void main(String[] args) {

        try {
            runDemo();

        } catch (IOException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Непредвиденная ошибка файловой системы",
                    e
            );

            System.err.println(
                    "Не удалось завершить эксперимент: "
                            + e.getMessage()
            );

            throw new IllegalStateException(
                    "Эксперимент завершился с ошибкой",
                    e
            );
        }
    }

    private static void runDemo() throws IOException {

        Path demoDir = Path.of("data")
                .resolve("error-demo");

        Files.createDirectories(demoDir);

        TransactionFileRepository repository =
                new CsvTransactionFileRepository();

        System.out.println(
                "=== Обработка IOException ==="
        );

        // 1. Несуществующий файл

        System.out.println();
        System.out.println(
                "=== 1. Несуществующий CSV-файл ==="
        );

        Path missingFile = demoDir.resolve(
                "missing-" + UUID.randomUUID() + ".csv"
        );

        try {

            repository.load(missingFile);

            throw new AssertionError(
                    "Ожидалось исключение IOException"
            );

        } catch (IOException e) {

            logExpectedError(
                    "Файл не найден",
                    e
            );

            check(
                    Files.notExists(missingFile),
                    "Несуществующий файл обработан"
            );
        }

        // 2. Неправильный заголовок CSV

        System.out.println();
        System.out.println(
                "=== 2. Некорректный заголовок ==="
        );

        Path invalidHeaderFile = demoDir.resolve(
                "invalid-header.csv"
        );

        Files.writeString(
                invalidHeaderFile,
                "id,date,type,amount,category,description\n",
                StandardCharsets.UTF_8
        );

        try {

            repository.load(invalidHeaderFile);

            throw new AssertionError(
                    "Ожидалась ошибка заголовка"
            );

        } catch (IOException e) {

            logExpectedError(
                    "Некорректный заголовок",
                    e
            );

            check(
                    e.getMessage().contains(
                            "Некорректный заголовок"
                    ),
                    "Ошибка заголовка обнаружена"
            );
        }

        // 3. Некорректная сумма транзакции

        System.out.println();
        System.out.println(
                "=== 3. Некорректная сумма ==="
        );

        Path invalidAmountFile = demoDir.resolve(
                "invalid-amount.csv"
        );

        String header =
                "id;date;type;amount;category;description\n";

        String invalidRow =
                "11111111-1111-1111-1111-111111111111;"
                        + "2026-09-01;"
                        + "EXPENSE;"
                        + "not-a-number;"
                        + "Еда;"
                        + "Обед\n";

        Files.writeString(
                invalidAmountFile,
                header + invalidRow,
                StandardCharsets.UTF_8
        );

        try {

            repository.load(invalidAmountFile);

            throw new AssertionError(
                    "Ожидалась ошибка суммы"
            );

        } catch (IOException e) {

            logExpectedError(
                    "Некорректная сумма",
                    e
            );

            boolean correctCause =
                    e.getCause() instanceof NumberFormatException;

            boolean correctLine =
                    e.getMessage().contains("строке 2");

            check(
                    correctCause && correctLine,
                    "Причина и номер строки сохранены"
            );
        }

        // 4. Повторное использование файла после ошибки

        System.out.println();
        System.out.println(
                "=== 4. Повторное использование файла ==="
        );

        String correctedRow =
                "11111111-1111-1111-1111-111111111111;"
                        + "2026-09-01;"
                        + "EXPENSE;"
                        + "750.00;"
                        + "Еда;"
                        + "Обед\n";

        Files.writeString(
                invalidAmountFile,
                header + correctedRow,
                StandardCharsets.UTF_8
        );

        List<Transaction> restored =
                repository.load(invalidAmountFile);

        boolean restoredCorrectly =
                restored.size() == 1
                        && restored.get(0).getAmount()
                        .compareTo(
                                new BigDecimal("750.00")
                        ) == 0
                        && restored.get(0).getDescription()
                        .equals("Обед");

        check(
                restoredCorrectly,
                "Файл успешно прочитан после исправления"
        );

        // 5. Ошибка создания каталога

        System.out.println();
        System.out.println(
                "=== 5. Недопустимый путь сохранения ==="
        );

        Path blocker = demoDir.resolve("blocker.txt");

        Files.writeString(
                blocker,
                "Это файл, а не каталог",
                StandardCharsets.UTF_8
        );

        // Нельзя создать каталог внутри обычного файла

        Path impossiblePath = blocker.resolve(
                "transactions.csv"
        );

        List<Transaction> transactions =
                new ArrayList<>();

        transactions.add(new ExpenseTransaction(
                UUID.randomUUID(),
                LocalDate.of(2026, 9, 2),
                new BigDecimal("750.00"),
                new Category("Еда"),
                "Обед"
        ));

        try {

            repository.save(
                    impossiblePath,
                    transactions
            );

            throw new AssertionError(
                    "Ожидалась ошибка сохранения"
            );

        } catch (IOException e) {

            logExpectedError(
                    "Недопустимый путь",
                    e
            );

            check(
                    Files.isRegularFile(blocker)
                            && Files.notExists(impossiblePath),
                    "Ошибка сохранения передана вызывающему коду"
            );
        }

        // 6. Итог

        System.out.println();
        System.out.println("=== ИТОГ ===");

        System.out.println(
                "Успешно пройдено проверок: " + passedChecks
        );

        if (passedChecks != 5) {
            throw new AssertionError(
                    "Не все проверки выполнены"
            );
        }

        System.out.println(
                "Обработка IOException работает корректно."
        );
    }

    // Регистрация ожидаемой ошибки

    private static void logExpectedError(
            String operation,
            IOException e
    ) {

        LOGGER.log(
                Level.WARNING,
                "Ожидаемая ошибка: " + operation,
                e
        );

        System.out.println(
                "Тип исключения: "
                        + e.getClass().getSimpleName()
        );

        System.out.println(
                "Причина: " + e.getMessage()
        );

        if (e.getCause() != null) {

            System.out.println(
                    "Исходная причина: "
                            + e.getCause()
                            .getClass()
                            .getSimpleName()
            );
        }
    }

    // Автоматическая проверка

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

        passedChecks++;

        System.out.println(
                "[OK] " + description
        );
    }
}