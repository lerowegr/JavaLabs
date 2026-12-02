package edu.course.lab01;

public class JavaWarmup {

    public static void main(String[] args) {
        int[] distances = {3, 7, 2, 10, 5};

        int total = sum(distances);
        int maximum = max(distances);
        int minimum = min(distances);
        double average = (double) total / distances.length;
        int longTrips = countGreaterThan(distances, 5);

        System.out.printf("Сумма: %d%n", total);
        System.out.printf("Среднее: %.2f%n", average);
        System.out.printf("Максимум: %d%n", maximum);
        System.out.printf("Минимум: %d%n", minimum);
        System.out.printf("Расстояний больше 5 км: %d%n", longTrips);

        System.out.println();

        for (int distance : distances) {
            System.out.printf(
                    "%d км — %s%n",
                    distance,
                    category(distance)
            );
        }
    }

    static int sum(int[] values) {
        int result = 0;

        for (int value : values) {
            result += value;
        }

        return result;
    }

    static int max(int[] values) {
        int maximum = values[0];

        for (int i = 1; i < values.length; i++) {
            if (values[i] > maximum) {
                maximum = values[i];
            }
        }

        return maximum;
    }

    static int min(int[] values) {
        int minimum = values[0];

        for (int i = 1; i < values.length; i++) {
            if (values[i] < minimum) {
                minimum = values[i];
            }
        }

        return minimum;
    }

    static int countGreaterThan(int[] values, int limit) {
        int count = 0;

        for (int value : values) {
            if (value > limit) {
                count++;
            }
        }

        return count;
    }

    static String category(int distance) {
        if (distance <= 3) {
            return "короткое";
        } else if (distance <= 7) {
            return "среднее";
        } else {
            return "длинное";
        }
    }
}