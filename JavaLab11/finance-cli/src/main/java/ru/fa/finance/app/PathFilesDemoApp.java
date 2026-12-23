
package ru.fa.finance.app;

import java.io.File;
import java.io.IOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.util.logging.Level;
import java.util.logging.Logger;

public class PathFilesDemoApp {

    private static final Logger LOGGER =
            Logger.getLogger(
                    PathFilesDemoApp.class.getName()
            );

    public static void main(String[] args) {

        try {
            runDemo();

        } catch (IOException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Ошибка при работе с файловой системой",
                    e
            );

            System.err.println(
                    "Не удалось выполнить файловую операцию: "
                            + e.getMessage()
            );

            throw new IllegalStateException(
                    "Демонстрация Path и Files не завершена",
                    e
            );
        }
    }

    private static void runDemo() throws IOException {

        // 1. Создание путей

        Path dataDir = Path.of("data");

        Path demoDir = dataDir.resolve("nio-demo");

        Path csv = dataDir.resolve("transactions.csv");

        Path textFile = demoDir.resolve("notes.txt");

        Path copyFile = demoDir.resolve("notes-copy.txt");

        System.out.println(
                "=== Работа с Path и Files ==="
        );

        // 2. Создание каталогов

        System.out.println();
        System.out.println(
                "=== 1. Создание каталогов ==="
        );

        Files.createDirectories(dataDir);

        Files.createDirectories(demoDir);

        System.out.println(
                "Каталог data существует: "
                        + Files.isDirectory(dataDir)
        );

        System.out.println(
                "Каталог nio-demo существует: "
                        + Files.isDirectory(demoDir)
        );

        System.out.println(
                "CSV из этапа 3 существует: "
                        + Files.exists(csv)
        );

        // 3. Запись текстового файла

        System.out.println();
        System.out.println(
                "=== 2. Запись текстового файла ==="
        );

        String content =
                "Finance Tracker: работа с файлами\n"
                        + "Доход: 50000.00\n"
                        + "Расход: 750.00\n"
                        + "Описание: Обед\n";

        Files.writeString(
                textFile,
                content,
                StandardCharsets.UTF_8
        );

        System.out.println(
                "Текстовый файл создан: "
                        + Files.exists(textFile)
        );

        System.out.println(
                "Это обычный файл: "
                        + Files.isRegularFile(textFile)
        );

        // 4. Чтение текстового файла

        System.out.println();
        System.out.println(
                "=== 3. Чтение текстового файла ==="
        );

        String loadedContent = Files.readString(
                textFile,
                StandardCharsets.UTF_8
        );

        System.out.println("Содержимое файла:");

        System.out.print(loadedContent);

        boolean readingCorrect =
                content.equals(loadedContent);

        System.out.println(
                "Содержимое прочитано корректно: "
                        + readingCorrect
        );

        // 5. Копирование файла

        System.out.println();
        System.out.println(
                "=== 4. Копирование файла ==="
        );

        Files.copy(
                textFile,
                copyFile,
                StandardCopyOption.REPLACE_EXISTING
        );

        System.out.println(
                "Копия существует: "
                        + Files.exists(copyFile)
        );

        String copiedContent = Files.readString(
                copyFile,
                StandardCharsets.UTF_8
        );

        boolean copyCorrect =
                content.equals(copiedContent);

        System.out.println(
                "Содержимое копии совпадает: "
                        + copyCorrect
        );

        // 6. Получение размера файлов

        System.out.println();
        System.out.println(
                "=== 5. Размер файлов ==="
        );

        long originalSize = Files.size(textFile);

        long copySize = Files.size(copyFile);

        System.out.println(
                "Размер исходного файла: "
                        + originalSize + " байт"
        );

        System.out.println(
                "Размер копии: "
                        + copySize + " байт"
        );

        System.out.println(
                "Размер больше нуля: "
                        + (originalSize > 0)
        );

        System.out.println(
                "Размеры совпадают: "
                        + (originalSize == copySize)
        );

        // 7. Сравнение File и Path

        System.out.println();
        System.out.println(
                "=== 6. Сравнение File и Path ==="
        );

        File classicFile = textFile.toFile();

        System.out.println(
                "File видит файл: "
                        + classicFile.exists()
        );

        System.out.println(
                "Path/Files видит файл: "
                        + Files.exists(textFile)
        );

        System.out.println(
                "Размер через File: "
                        + classicFile.length() + " байт"
        );

        System.out.println(
                "Размер через Files: "
                        + Files.size(textFile) + " байт"
        );

        boolean sameSize =
                classicFile.length() == Files.size(textFile);

        System.out.println(
                "Результаты совпадают: " + sameSize
        );

        // 8. Итоговая проверка

        System.out.println();
        System.out.println(
                "=== 7. Итоговая проверка ==="
        );

        boolean correct =
                Files.isDirectory(dataDir)
                        && Files.isDirectory(demoDir)
                        && Files.isRegularFile(textFile)
                        && Files.isRegularFile(copyFile)
                        && readingCorrect
                        && copyCorrect
                        && originalSize > 0
                        && originalSize == copySize
                        && sameSize;

        System.out.println(
                "Все проверки успешны: " + correct
        );

        if (!correct) {

            throw new AssertionError(
                    "Ошибка при проверке Path и Files"
            );
        }

        System.out.println();
        System.out.println(
                "Все операции с Path и Files завершены успешно."
        );
    }
}