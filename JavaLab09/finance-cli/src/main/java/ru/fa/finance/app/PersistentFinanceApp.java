
package ru.fa.finance.app;

import ru.fa.finance.model.*;
import ru.fa.finance.repository.CsvTransactionFileRepository;
import ru.fa.finance.repository.TransactionFileRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PersistentFinanceApp {

    private static final Logger LOGGER =
            Logger.getLogger(
                    PersistentFinanceApp.class.getName()
            );

    public static void main(String[] args) {

        Path dataDir = Path.of("data");

        Path csv = dataDir.resolve(
                "persistent-transactions.csv"
        );

        TransactionFileRepository repository =
                new CsvTransactionFileRepository();

        try {

            System.out.println(
                    "=== Finance Tracker: сохранение данных ==="
            );

            // 1. Проверка существования файла

            System.out.println();
            System.out.println(
                    "=== 1. Проверка файлового хранилища ==="
            );

            if (Files.notExists(csv)) {

                // Первый запуск программы

                System.out.println(
                        "Файл отсутствует. Первый запуск."
                );

                List<Transaction> initialTransactions =
                        createInitialTransactions();

                repository.save(
                        csv,
                        initialTransactions
                );

                System.out.println(
                        "Первоначальные данные сохранены."
                );

            } else {

                // Повторный запуск программы

                System.out.println(
                        "Файл уже существует."
                );

                System.out.println(
                        "Сохранение не выполняется."
                );

                System.out.println(
                        "Будут загружены ранее сохранённые данные."
                );
            }

            // 2. Проверка файла

            if (!Files.isRegularFile(csv)) {
                throw new IOException(
                        "Путь не указывает на обычный файл: "
                                + csv
                );
            }

            System.out.println();
            System.out.println(
                    "Каталог существует: "
                            + Files.isDirectory(dataDir)
            );

            System.out.println(
                    "CSV существует: "
                            + Files.exists(csv)
            );

            // 3. Получение характеристик до чтения

            long sizeBefore = Files.size(csv);

            FileTime modifiedBefore =
                    Files.getLastModifiedTime(csv);

            // 4. Загрузка данных

            System.out.println();
            System.out.println(
                    "=== 2. Восстановление транзакций ==="
            );

            List<Transaction> transactions =
                    repository.load(csv);

            System.out.println(
                    "Загружено транзакций: "
                            + transactions.size()
            );

            BigDecimal total = BigDecimal.ZERO;

            for (Transaction transaction : transactions) {

                System.out.println(
                        getTransactionType(transaction)
                                + " | "
                                + transaction.getDate()
                                + " | "
                                + transaction.getAmount()
                                + " | "
                                + transaction.getCategory().getName()
                                + " | "
                                + transaction.getDescription()
                );

                total = total.add(
                        transaction.balanceImpact()
                );
            }

            System.out.println();
            System.out.println(
                    "Общее влияние на баланс: " + total
            );

            // 5. Проверка отсутствия изменений файла

            System.out.println();
            System.out.println(
                    "=== 3. Проверка сохранности файла ==="
            );

            long sizeAfter = Files.size(csv);

            FileTime modifiedAfter =
                    Files.getLastModifiedTime(csv);

            boolean fileUnchanged =
                    sizeBefore == sizeAfter
                            && modifiedBefore.equals(
                            modifiedAfter
                    );

            System.out.println(
                    "Размер файла не изменился: "
                            + (sizeBefore == sizeAfter)
            );

            System.out.println(
                    "Дата изменения не изменилась: "
                            + modifiedBefore.equals(modifiedAfter)
            );

            System.out.println(
                    "Файл не изменился при чтении: "
                            + fileUnchanged
            );

            System.out.println(
                    "Размер файла больше нуля: "
                            + (sizeAfter > 0)
            );

            if (!fileUnchanged || sizeAfter == 0) {
                throw new AssertionError(
                        "Ошибка проверки сохранности файла"
                );
            }

            System.out.println();
            System.out.println(
                    "Данные Finance Tracker успешно восстановлены."
            );

        } catch (IOException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Ошибка чтения или записи файла: "
                            + csv.toAbsolutePath(),
                    e
            );

            System.err.println(
                    "Не удалось восстановить финансовые данные: "
                            + e.getMessage()
            );

            throw new IllegalStateException(
                    "Не удалось завершить работу Finance Tracker",
                    e
            );
        }
    }

    // Создание данных только при первом запуске

    private static List<Transaction> createInitialTransactions() {

        List<Transaction> transactions = new ArrayList<>();

        Category incomeCategory = new Category("Доход");
        Category foodCategory = new Category("Еда");
        Category transferCategory = new Category("Переводы");
        Category bonusCategory = new Category("Бонусы");

        transactions.add(new IncomeTransaction(
                UUID.fromString(
                        "20000000-0000-0000-0000-000000000001"
                ),
                LocalDate.of(2026, 9, 1),
                new BigDecimal("50000.00"),
                incomeCategory,
                "Зарплата за сентябрь"
        ));

        transactions.add(new ExpenseTransaction(
                UUID.fromString(
                        "20000000-0000-0000-0000-000000000002"
                ),
                LocalDate.of(2026, 9, 2),
                new BigDecimal("750.00"),
                foodCategory,
                "Обед"
        ));

        transactions.add(new TransferTransaction(
                UUID.fromString(
                        "20000000-0000-0000-0000-000000000003"
                ),
                LocalDate.of(2026, 9, 3),
                new BigDecimal("5000.00"),
                transferCategory,
                false,
                "Перевод другу"
        ));

        transactions.add(new TransferTransaction(
                UUID.fromString(
                        "20000000-0000-0000-0000-000000000004"
                ),
                LocalDate.of(2026, 9, 4),
                new BigDecimal("2000.00"),
                transferCategory,
                true,
                "Возврат перевода"
        ));

        transactions.add(new CashbackTransaction(
                UUID.fromString(
                        "20000000-0000-0000-0000-000000000005"
                ),
                LocalDate.of(2026, 9, 5),
                new BigDecimal("50.00"),
                bonusCategory,
                "Кэшбэк за покупку"
        ));

        return transactions;
    }

    // Определение типа финансовой операции

    private static String getTransactionType(
            Transaction transaction
    ) {

        if (transaction instanceof IncomeTransaction) {
            return "INCOME";
        }

        if (transaction instanceof ExpenseTransaction) {
            return "EXPENSE";
        }

        if (transaction instanceof CashbackTransaction) {
            return "CASHBACK";
        }

        if (transaction instanceof TransferTransaction) {

            TransferTransaction transfer =
                    (TransferTransaction) transaction;

            if (transfer.isIncoming()) {
                return "TRANSFER_IN";
            }

            return "TRANSFER_OUT";
        }

        return "UNKNOWN";
    }
}