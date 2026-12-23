
package ru.fa.finance.app;

import ru.fa.finance.model.*;
import ru.fa.finance.repository.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CsvRepositoryDemoApp {

    private static final Logger LOGGER =
            Logger.getLogger(
                    CsvRepositoryDemoApp.class.getName()
            );

    public static void main(String[] args) {

        Path csv = Path.of("data")
                .resolve("transactions.csv");

        TransactionFileRepository repository =
                new CsvTransactionFileRepository();

        try {

            System.out.println(
                    "=== Проверка CSV-репозитория ==="
            );

            // 1. Создание исходных транзакций

            List<Transaction> original = createTransactions();

            System.out.println();
            System.out.println("=== 1. Сохранение данных ===");

            repository.save(csv, original);

            System.out.println(
                    "Файл: " + csv
            );

            System.out.println(
                    "Каталог существует: "
                            + Files.isDirectory(
                            Path.of("data")
                    )
            );

            System.out.println(
                    "Файл существует: "
                            + Files.exists(csv)
            );

            System.out.println(
                    "Размер файла больше нуля: "
                            + (Files.size(csv) > 0)
            );

            System.out.println(
                    "Сохранено транзакций: "
                            + original.size()
            );

            // 2. Чтение данных из файла

            System.out.println();
            System.out.println("=== 2. Загрузка данных ===");

            List<Transaction> loaded =
                    repository.load(csv);

            System.out.println(
                    "Загружено транзакций: "
                            + loaded.size()
            );

            for (Transaction transaction : loaded) {

                System.out.println(
                        transaction.getClass().getSimpleName()
                                + " | "
                                + transaction.getDate()
                                + " | "
                                + transaction.getAmount()
                                + " | "
                                + transaction.getCategory().getName()
                                + " | "
                                + transaction.getDescription()
                );
            }

            // 3. Сравнение исходных и загруженных данных

            System.out.println();
            System.out.println(
                    "=== 3. Проверка сохранности данных ==="
            );

            boolean sameData = compareTransactions(
                    original,
                    loaded
            );

            boolean russianTextCorrect =
                    loaded.get(0).getDescription().equals(
                            "Зарплата за сентябрь"
                    )
                            && loaded.get(1).getDescription().equals(
                            "Обед"
                    );

            TransferTransaction outgoing =
                    (TransferTransaction) loaded.get(2);

            TransferTransaction incoming =
                    (TransferTransaction) loaded.get(3);

            boolean transfersCorrect =
                    !outgoing.isIncoming()
                            && incoming.isIncoming();

            BigDecimal total = BigDecimal.ZERO;

            for (Transaction transaction : loaded) {
                total = total.add(
                        transaction.balanceImpact()
                );
            }

            boolean totalCorrect =
                    total.compareTo(
                            new BigDecimal("46300.00")
                    ) == 0;

            System.out.println(
                    "Все поля совпадают: " + sameData
            );

            System.out.println(
                    "Русские символы сохранены: "
                            + russianTextCorrect
            );

            System.out.println(
                    "Направления переводов сохранены: "
                            + transfersCorrect
            );

            System.out.println(
                    "Общее влияние на баланс: " + total
            );

            System.out.println(
                    "Итоговая сумма корректна: "
                            + totalCorrect
            );

            // 4. Итоговая проверка

            if (!sameData
                    || !russianTextCorrect
                    || !transfersCorrect
                    || !totalCorrect
                    || loaded.size() != 5) {

                throw new AssertionError(
                        "Ошибка проверки CSV-репозитория"
                );
            }

            System.out.println();
            System.out.println(
                    "Все проверки CSV завершены успешно."
            );

        } catch (IOException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Ошибка файловой операции: "
                            + csv.toAbsolutePath(),
                    e
            );

            System.err.println(
                    "Не удалось выполнить файловую операцию: "
                            + e.getMessage()
            );

            throw new IllegalStateException(
                    "Проверка CSV-репозитория не завершена",
                    e
            );
        }
    }

    // Создание исходных транзакций

    private static List<Transaction> createTransactions() {

        List<Transaction> transactions = new ArrayList<>();

        Category incomeCategory = new Category("Доход");
        Category foodCategory = new Category("Еда");
        Category transferCategory = new Category("Переводы");
        Category bonusCategory = new Category("Бонусы");

        transactions.add(new IncomeTransaction(
                UUID.fromString(
                        "10000000-0000-0000-0000-000000000001"
                ),
                LocalDate.of(2026, 9, 1),
                new BigDecimal("50000.00"),
                incomeCategory,
                "Зарплата за сентябрь"
        ));

        transactions.add(new ExpenseTransaction(
                UUID.fromString(
                        "10000000-0000-0000-0000-000000000002"
                ),
                LocalDate.of(2026, 9, 2),
                new BigDecimal("750.00"),
                foodCategory,
                "Обед"
        ));

        transactions.add(new TransferTransaction(
                UUID.fromString(
                        "10000000-0000-0000-0000-000000000003"
                ),
                LocalDate.of(2026, 9, 3),
                new BigDecimal("5000.00"),
                transferCategory,
                false,
                "Перевод другу"
        ));

        transactions.add(new TransferTransaction(
                UUID.fromString(
                        "10000000-0000-0000-0000-000000000004"
                ),
                LocalDate.of(2026, 9, 4),
                new BigDecimal("2000.00"),
                transferCategory,
                true,
                "Возврат перевода"
        ));

        transactions.add(new CashbackTransaction(
                UUID.fromString(
                        "10000000-0000-0000-0000-000000000005"
                ),
                LocalDate.of(2026, 9, 5),
                new BigDecimal("50.00"),
                bonusCategory,
                "Кэшбэк за покупку"
        ));

        return transactions;
    }

    // Сравнение всех значимых полей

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
}