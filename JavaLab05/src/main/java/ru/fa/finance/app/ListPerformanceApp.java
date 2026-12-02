
package ru.fa.finance.app;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Random;

public class ListPerformanceApp {

    private static final int SIZE = 50000;
    private static final int GET_COUNT = 2000;
    private static final int APPEND_COUNT = 50000;
    private static final int INSERT_COUNT = 2000;

    private static volatile long controlSum;

    public static void main(String[] args) {

        System.out.println(
                "=== Сравнение ArrayList и LinkedList ==="
        );

        System.out.println(
                "Размер исходных списков: " + SIZE
        );

        System.out.println();
        System.out.println("Прогрев JVM...");

        runExperiments(false);
        runExperiments(false);

        System.out.println("Прогрев завершён.");
        System.out.println();

        runExperiments(true);

        System.out.println();
        System.out.println(
                "Эксперимент завершён."
        );
    }

    private static void runExperiments(boolean showResults) {

        // Создание одинаковых списков

        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();

        for (int i = 0; i < SIZE; i++) {
            arrayList.add(i);
            linkedList.add(i);
        }

        // 1. Последовательный обход

        long arrayTraversal = measureTraversal(arrayList);
        long linkedTraversal = measureTraversal(linkedList);

        // 2. Случайный доступ по индексам

        int[] indexes = new int[GET_COUNT];
        Random random = new Random(42);

        for (int i = 0; i < GET_COUNT; i++) {
            indexes[i] = random.nextInt(SIZE);
        }

        long arrayRandom = measureRandomAccess(
                arrayList,
                indexes
        );

        long linkedRandom = measureRandomAccess(
                linkedList,
                indexes
        );

        // 3. Добавление элементов в конец

        List<Integer> arrayAppend = new ArrayList<>();
        List<Integer> linkedAppend = new LinkedList<>();

        long arrayAppendTime = measureAppend(arrayAppend);
        long linkedAppendTime = measureAppend(linkedAppend);

        // 4. Вставка через ListIterator

        List<Integer> arrayInsert =
                new ArrayList<>(arrayList);

        List<Integer> linkedInsert =
                new LinkedList<>(linkedList);

        long arrayInsertTime = measureIteratorInsert(
                arrayInsert
        );

        long linkedInsertTime = measureIteratorInsert(
                linkedInsert
        );

        // Проверка результатов

        boolean correct =
                arrayAppend.size() == APPEND_COUNT
                        && linkedAppend.size() == APPEND_COUNT
                        && arrayInsert.size() == SIZE + INSERT_COUNT
                        && linkedInsert.size() == SIZE + INSERT_COUNT;

        if (!correct) {
            throw new IllegalStateException(
                    "Ошибка при выполнении эксперимента"
            );
        }

        if (showResults) {

            System.out.println(
                    "=== 1. Последовательный обход ==="
            );

            printTimes(
                    arrayTraversal,
                    linkedTraversal
            );

            System.out.println();
            System.out.println(
                    "=== 2. Случайный доступ get(i) ==="
            );

            System.out.println(
                    "Количество обращений: " + GET_COUNT
            );

            printTimes(
                    arrayRandom,
                    linkedRandom
            );

            System.out.println();
            System.out.println(
                    "=== 3. Добавление в конец ==="
            );

            System.out.println(
                    "Количество добавлений: " + APPEND_COUNT
            );

            printTimes(
                    arrayAppendTime,
                    linkedAppendTime
            );

            System.out.println();
            System.out.println(
                    "=== 4. Вставка через ListIterator ==="
            );

            System.out.println(
                    "Количество вставок: " + INSERT_COUNT
            );

            printTimes(
                    arrayInsertTime,
                    linkedInsertTime
            );

            System.out.println();
            System.out.println(
                    "Проверка корректности: " + correct
            );
        }
    }

    // Измерение последовательного обхода

    private static long measureTraversal(
            List<Integer> list
    ) {
        long sum = 0;

        long start = System.nanoTime();

        for (Integer number : list) {
            sum += number;
        }

        long end = System.nanoTime();

        controlSum = sum;

        return end - start;
    }

    // Измерение случайного доступа

    private static long measureRandomAccess(
            List<Integer> list,
            int[] indexes
    ) {
        long sum = 0;

        long start = System.nanoTime();

        for (int index : indexes) {
            sum += list.get(index);
        }

        long end = System.nanoTime();

        controlSum = sum;

        return end - start;
    }

    // Измерение добавления в конец

    private static long measureAppend(
            List<Integer> list
    ) {
        long start = System.nanoTime();

        for (int i = 0; i < APPEND_COUNT; i++) {
            list.add(i);
        }

        long end = System.nanoTime();

        controlSum = list.size();

        return end - start;
    }

    // Измерение вставки через ListIterator

    private static long measureIteratorInsert(
            List<Integer> list
    ) {
        ListIterator<Integer> iterator =
                list.listIterator(list.size() / 2);

        long start = System.nanoTime();

        for (int i = 0; i < INSERT_COUNT; i++) {
            iterator.add(-i);
        }

        long end = System.nanoTime();

        controlSum = list.size();

        return end - start;
    }

    // Вывод времени в миллисекундах

    private static void printTimes(
            long arrayTime,
            long linkedTime
    ) {
        System.out.printf(
                Locale.US,
                "ArrayList: %.3f мс%n",
                arrayTime / 1_000_000.0
        );

        System.out.printf(
                Locale.US,
                "LinkedList: %.3f мс%n",
                linkedTime / 1_000_000.0
        );
    }
}
