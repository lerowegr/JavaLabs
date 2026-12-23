
package ru.fa.finance.service;

import java.util.List;

public class GenericCollectionUtils {

    // Копирование элементов между коллекциями

    public static <T> void copy(
            List<? extends T> source,
            List<? super T> destination
    ) {
        if (source == null || destination == null) {
            throw new IllegalArgumentException(
                    "Коллекции не должны быть null"
            );
        }

        for (T item : source) {
            destination.add(item);
        }
    }

    // Добавление одного элемента

    public static <T> void addItem(
            List<? super T> destination,
            T item
    ) {
        if (destination == null) {
            throw new IllegalArgumentException(
                    "Коллекция не должна быть null"
            );
        }

        destination.add(item);
    }
}
