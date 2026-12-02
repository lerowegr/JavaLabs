package edu.course.lab01.procedural;

public class DeliveryProcedural {

    public static void main(String[] args) {
        String[] orderNumbers = {
                "A-101", "B-205", "C-330", "D-410", "E-512"
        };

        String[] types = {
                "standard", "express", "drone", "standard", "express"
        };

        double[] distances = {
                3.5, 7.0, 2.0, 12.0, 4.5
        };

        double totalCost = 0.0;

        int standardCount = 0;
        int expressCount = 0;
        int droneCount = 0;

        for (int i = 0; i < orderNumbers.length; i++) {
            double cost = calculateCost(types[i], distances[i]);
            totalCost += cost;

            if ("standard".equals(types[i])) {
                standardCount++;
            } else if ("express".equals(types[i])) {
                expressCount++;
            } else if ("drone".equals(types[i])) {
                droneCount++;
            }

            System.out.printf(
                    "%s | %s | %.1f км | %.2f у.е.%n",
                    orderNumbers[i],
                    types[i],
                    distances[i],
                    cost
            );
        }

        System.out.printf("Итого: %.2f у.е.%n", totalCost);

        System.out.printf(
                "Стандартных: %d, Экспресс: %d, Дрон: %d%n",
                standardCount,
                expressCount,
                droneCount
        );
    }

    static double calculateCost(String type, double distanceKm) {
        if (distanceKm < 0) {
            throw new IllegalArgumentException(
                    "Расстояние не может быть отрицательным"
            );
        }

        if ("standard".equals(type)) {
            return 120 + 20 * distanceKm;
        }

        if ("express".equals(type)) {
            return 250 + 35 * distanceKm;
        }

        if ("drone".equals(type)) {
            return 300 + 50 * distanceKm;
        }

        throw new IllegalArgumentException(
                "Неизвестный вид доставки: " + type
        );
    }
}