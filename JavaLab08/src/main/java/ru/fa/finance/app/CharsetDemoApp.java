
package ru.fa.finance.app;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CharsetDemoApp {

    private static final Logger LOGGER =
            Logger.getLogger(CharsetDemoApp.class.getName());

    public static void main(String[] args) {

        try {
            runDemo();

        } catch (IOException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Ошибка при работе с кодировками",
                    e
            );

            System.err.println(
                    "Ошибка чтения или записи файла: "
                            + e.getMessage()
            );

            throw new IllegalStateException(
                    "Эксперимент с кодировками не завершён",
                    e
            );
        }
    }

    private static void runDemo() throws IOException {

        // 1. Подготовка путей и кодировок

        Path dataDir = Path.of("data");

        Path demoDir = dataDir.resolve("encoding-demo");

        Files.createDirectories(demoDir);

        Path textFile = demoDir.resolve(
                "encoding-test.txt"
        );

        Charset correctCharset = StandardCharsets.UTF_8;

        Charset wrongCharset = Charset.forName(
                "windows-1251"
        );

        String originalText = "Доход;Расход;Кофе;Счет";

        System.out.println(
                "=== Эксперимент с кодировками ==="
        );

        // 2. Создание UTF-8 файла

        System.out.println();
        System.out.println(
                "=== 1. Создание файла UTF-8 ==="
        );

        Files.writeString(
                textFile,
                originalText,
                correctCharset
        );

        byte[] originalBytes = Files.readAllBytes(textFile);

        System.out.println(
                "Файл создан: " + Files.exists(textFile)
        );

        System.out.println(
                "Исходный текст: " + originalText
        );

        System.out.println(
                "Кодировка записи: "
                        + correctCharset.name()
        );

        System.out.println(
                "Количество байтов: "
                        + originalBytes.length
        );

        // 3. Намеренно неправильное чтение

        System.out.println();
        System.out.println(
                "=== 2. Чтение в неправильной кодировке ==="
        );

        String wrongText = Files.readString(
                textFile,
                wrongCharset
        );

        System.out.println(
                "Кодировка чтения: "
                        + wrongCharset.name()
        );

        System.out.println(
                "Результат чтения: " + wrongText
        );

        boolean textDamaged =
                !originalText.equals(wrongText);

        System.out.println(
                "Текст искажён: " + textDamaged
        );

        // 4. Исправление кодировки чтения

        System.out.println();
        System.out.println(
                "=== 3. Правильное чтение UTF-8 ==="
        );

        String restoredText = Files.readString(
                textFile,
                StandardCharsets.UTF_8
        );

        System.out.println(
                "Кодировка чтения: UTF-8"
        );

        System.out.println(
                "Восстановленный текст: " + restoredText
        );

        boolean textCorrect =
                originalText.equals(restoredText);

        System.out.println(
                "Текст восстановлен корректно: "
                        + textCorrect
        );

        // 5. Проверка неизменности файла

        System.out.println();
        System.out.println(
                "=== 4. Проверка исходного файла ==="
        );

        byte[] bytesAfter = Files.readAllBytes(textFile);

        boolean bytesUnchanged =
                java.util.Arrays.equals(
                        originalBytes,
                        bytesAfter
                );

        System.out.println(
                "Байты файла не изменились: "
                        + bytesUnchanged
        );

        System.out.println(
                "Размер файла: "
                        + Files.size(textFile) + " байт"
        );

        // 6. Итоговая проверка

        System.out.println();
        System.out.println(
                "=== 5. Итоговая проверка ==="
        );

        boolean fileExists = Files.isRegularFile(textFile);

        boolean correct =
                fileExists
                        && textDamaged
                        && textCorrect
                        && bytesUnchanged;

        System.out.println(
                "Файл существует: " + fileExists
        );

        System.out.println(
                "Неправильная кодировка обнаружена: "
                        + textDamaged
        );

        System.out.println(
                "Правильная кодировка работает: "
                        + textCorrect
        );

        System.out.println(
                "Исходные данные сохранены: "
                        + bytesUnchanged
        );

        System.out.println(
                "Все проверки успешны: " + correct
        );

        if (!correct) {
            throw new AssertionError(
                    "Проверка кодировок не пройдена"
            );
        }

        System.out.println();
        System.out.println(
                "Эксперимент с кодировками завершён успешно."
        );
    }
}