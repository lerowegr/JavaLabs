
package ru.fa.finance.app;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class StreamsDemoApp {

    private static final Logger LOGGER =
            Logger.getLogger(StreamsDemoApp.class.getName());

    public static void main(String[] args) {

        try {
            runDemo();

        } catch (IOException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Ошибка при работе с потоками ввода-вывода",
                    e
            );

            System.err.println(
                    "Ошибка файловой операции: " + e.getMessage()
            );

            throw new IllegalStateException(
                    "Эксперимент с потоками не завершён",
                    e
            );
        }
    }

    private static void runDemo() throws IOException {

        // 1. Подготовка каталога

        Path dataDir = Path.of("data");
        Path demoDir = dataDir.resolve("streams-demo");

        Files.createDirectories(demoDir);

        Path textFile = demoDir.resolve("original.txt");
        Path textCopy = demoDir.resolve("text-copy.txt");

        Path imageFile = demoDir.resolve("original.png");
        Path imageCopy = demoDir.resolve("image-copy.png");

        System.out.println(
                "=== Эксперимент с потоками ввода-вывода ==="
        );

        System.out.println();
        System.out.println("=== 1. Подготовка файлов ===");

        // Создание текстового файла UTF-8

        String text =
                "Finance Tracker\n"
                        + "Доход: 50000.00\n"
                        + "Расход: 750.00\n"
                        + "Описание: Обед и кофе\n";

        Files.writeString(
                textFile,
                text,
                StandardCharsets.UTF_8
        );

        // Создание настоящего PNG-изображения

        BufferedImage image = new BufferedImage(
                2,
                2,
                BufferedImage.TYPE_INT_RGB
        );

        image.setRGB(0, 0, 0xFF0000);
        image.setRGB(1, 0, 0x00FF00);
        image.setRGB(0, 1, 0x0000FF);
        image.setRGB(1, 1, 0xFFFF00);

        try (OutputStream output =
                     Files.newOutputStream(imageFile)) {

            boolean created = ImageIO.write(
                    image,
                    "png",
                    output
            );

            if (!created) {
                throw new IOException(
                        "Не удалось создать PNG-файл"
                );
            }
        }

        System.out.println(
                "Каталог создан: "
                        + Files.isDirectory(demoDir)
        );

        System.out.println(
                "Текстовый файл существует: "
                        + Files.exists(textFile)
        );

        System.out.println(
                "PNG-файл существует: "
                        + Files.exists(imageFile)
        );

        // 2. Копирование текста через Reader/Writer

        System.out.println();
        System.out.println(
                "=== 2. Копирование через Reader/Writer ==="
        );

        try (
                Reader reader = Files.newBufferedReader(
                        textFile,
                        StandardCharsets.UTF_8
                );

                Writer writer = Files.newBufferedWriter(
                        textCopy,
                        StandardCharsets.UTF_8
                )
        ) {

            char[] buffer = new char[1024];

            int count;

            while ((count = reader.read(buffer)) != -1) {

                writer.write(buffer, 0, count);
            }
        }

        String originalText = Files.readString(
                textFile,
                StandardCharsets.UTF_8
        );

        String copiedText = Files.readString(
                textCopy,
                StandardCharsets.UTF_8
        );

        boolean textCorrect =
                originalText.equals(copiedText);

        System.out.println("Содержимое копии:");

        System.out.print(copiedText);

        System.out.println(
                "Текст полностью совпадает: " + textCorrect
        );

        // 3. Копирование PNG через InputStream/OutputStream

        System.out.println();
        System.out.println(
                "=== 3. Копирование через InputStream/OutputStream ==="
        );

        try (
                InputStream input = new BufferedInputStream(
                        Files.newInputStream(imageFile)
                );

                OutputStream output = new BufferedOutputStream(
                        Files.newOutputStream(imageCopy)
                )
        ) {

            byte[] buffer = new byte[4096];

            int count;

            while ((count = input.read(buffer)) != -1) {

                output.write(buffer, 0, count);
            }
        }

        // Проверка полного совпадения байтов

        boolean imageCorrect =
                Files.mismatch(imageFile, imageCopy) == -1;

        BufferedImage loadedImage =
                ImageIO.read(imageCopy.toFile());

        boolean imageReadable =
                loadedImage != null
                        && loadedImage.getWidth() == 2
                        && loadedImage.getHeight() == 2;

        System.out.println(
                "Копия PNG существует: "
                        + Files.exists(imageCopy)
        );

        System.out.println(
                "Байты PNG полностью совпадают: "
                        + imageCorrect
        );

        System.out.println(
                "Копия распознаётся как PNG: "
                        + imageReadable
        );

        // 4. Сравнение размеров

        System.out.println();
        System.out.println(
                "=== 4. Сравнение размеров файлов ==="
        );

        long textSize = Files.size(textFile);
        long textCopySize = Files.size(textCopy);

        long imageSize = Files.size(imageFile);
        long imageCopySize = Files.size(imageCopy);

        System.out.println(
                "Исходный текст: " + textSize + " байт"
        );

        System.out.println(
                "Копия текста: " + textCopySize + " байт"
        );

        System.out.println(
                "Исходный PNG: " + imageSize + " байт"
        );

        System.out.println(
                "Копия PNG: " + imageCopySize + " байт"
        );

        boolean sizesCorrect =
                textSize == textCopySize
                        && imageSize == imageCopySize;

        System.out.println(
                "Размеры соответствуют: " + sizesCorrect
        );

        // 5. Итоговая проверка

        System.out.println();
        System.out.println(
                "=== 5. Итоговая проверка ==="
        );

        boolean correct =
                textCorrect
                        && imageCorrect
                        && imageReadable
                        && sizesCorrect;

        System.out.println(
                "Символьные потоки работают: " + textCorrect
        );

        System.out.println(
                "Байтовые потоки работают: " + imageCorrect
        );

        System.out.println(
                "Все проверки успешны: " + correct
        );

        if (!correct) {
            throw new AssertionError(
                    "Проверка потоков не пройдена"
            );
        }

        System.out.println();
        System.out.println(
                "Эксперимент завершён успешно."
        );
    }
}