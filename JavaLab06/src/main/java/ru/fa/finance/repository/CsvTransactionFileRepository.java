
package ru.fa.finance.repository;

import ru.fa.finance.model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CsvTransactionFileRepository
        implements TransactionFileRepository {

    private static final String HEADER =
            "id;date;type;amount;category;description";

    // 1. Сохранение транзакций в CSV

    @Override
    public void save(
            Path path,
            List<Transaction> transactions
    ) throws IOException {

        if (path == null || transactions == null) {
            throw new IllegalArgumentException(
                    "Путь и список транзакций не должны быть null"
            );
        }

        // Создание родительского каталога

        Path parent = path.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        // Открытие файла в кодировке UTF-8

        try (BufferedWriter writer =
                     Files.newBufferedWriter(
                             path,
                             StandardCharsets.UTF_8
                     )) {

            // Запись заголовка

            writer.write(HEADER);
            writer.newLine();

            // Запись транзакций

            for (Transaction transaction : transactions) {

                String line = toCsvRow(transaction);

                writer.write(line);
                writer.newLine();
            }
        }
    }

    // 2. Загрузка транзакций из CSV

    @Override
    public List<Transaction> load(
            Path path
    ) throws IOException {

        if (path == null) {
            throw new IllegalArgumentException(
                    "Путь не должен быть null"
            );
        }

        List<Transaction> transactions = new ArrayList<>();

        try (BufferedReader reader =
                     Files.newBufferedReader(
                             path,
                             StandardCharsets.UTF_8
                     )) {

            // Проверка заголовка файла

            String header = reader.readLine();

            if (!HEADER.equals(header)) {
                throw new IOException(
                        "Некорректный заголовок CSV-файла"
                );
            }

            // Чтение строк файла

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                Transaction transaction =
                        fromCsvRow(line, lineNumber);

                transactions.add(transaction);
            }
        }

        return transactions;
    }

    // 3. Преобразование Transaction в строку CSV

    private String toCsvRow(
            Transaction transaction
    ) throws IOException {

        if (transaction == null) {
            throw new IOException(
                    "Нельзя сохранить null вместо транзакции"
            );
        }

        String type = getTransactionType(transaction);

        String category =
                transaction.getCategory().getName();

        String description =
                transaction.getDescription();

        validateCsvField(category, "Категория");
        validateCsvField(description, "Описание");

        return transaction.getId()
                + ";" + transaction.getDate()
                + ";" + type
                + ";" + transaction.getAmount().toPlainString()
                + ";" + category
                + ";" + description;
    }

    // 4. Определение типа транзакции

    private String getTransactionType(
            Transaction transaction
    ) throws IOException {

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

        throw new IOException(
                "Неподдерживаемый тип транзакции: "
                        + transaction.getClass().getSimpleName()
        );
    }

    // 5. Преобразование строки CSV в Transaction

    private Transaction fromCsvRow(
            String line,
            int lineNumber
    ) throws IOException {

        String[] fields = line.split(";", -1);

        if (fields.length != 6) {
            throw new IOException(
                    "Некорректное количество полей в строке "
                            + lineNumber
            );
        }

        try {

            UUID id = UUID.fromString(fields[0]);

            LocalDate date = LocalDate.parse(fields[1]);

            String type = fields[2];

            BigDecimal amount =
                    new BigDecimal(fields[3]);

            Category category =
                    new Category(fields[4]);

            String description = fields[5];

            if (type.equals("INCOME")) {

                return new IncomeTransaction(
                        id,
                        date,
                        amount,
                        category,
                        description
                );
            }

            if (type.equals("EXPENSE")) {

                return new ExpenseTransaction(
                        id,
                        date,
                        amount,
                        category,
                        description
                );
            }

            if (type.equals("CASHBACK")) {

                return new CashbackTransaction(
                        id,
                        date,
                        amount,
                        category,
                        description
                );
            }

            if (type.equals("TRANSFER_IN")) {

                return new TransferTransaction(
                        id,
                        date,
                        amount,
                        category,
                        true,
                        description
                );
            }

            if (type.equals("TRANSFER_OUT")) {

                return new TransferTransaction(
                        id,
                        date,
                        amount,
                        category,
                        false,
                        description
                );
            }

            throw new IllegalArgumentException(
                    "Неизвестный тип транзакции: " + type
            );

        } catch (RuntimeException e) {

            throw new IOException(
                    "Ошибка чтения CSV в строке "
                            + lineNumber
                            + ": " + e.getMessage(),
                    e
            );
        }
    }

    // 6. Проверка ограничений упрощённого CSV

    private void validateCsvField(
            String value,
            String fieldName
    ) throws IOException {

        if (value == null) {
            throw new IOException(
                    fieldName + " не должно быть null"
            );
        }

        if (value.contains(";")
                || value.contains("\n")
                || value.contains("\r")) {

            throw new IOException(
                    fieldName
                            + " содержит недопустимый символ"
            );
        }
    }
}