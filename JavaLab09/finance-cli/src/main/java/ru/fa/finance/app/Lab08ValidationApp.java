package ru.fa.finance.app;

import ru.fa.finance.annotation.ReportColumn;
import ru.fa.finance.dto.TransactionReportDto;
import ru.fa.finance.dto.CategoryReportDto;
import ru.fa.finance.model.Category;
import ru.fa.finance.service.AnnotationReportExporter;
import ru.fa.finance.service.TransactionSampleData;

import java.math.BigDecimal;
import java.util.List;

public class Lab08ValidationApp {

    private static int passed = 0;

    public static void main(String[] args) {
        AnnotationReportExporter exporter = new AnnotationReportExporter();

        var transactions = TransactionSampleData.createTransactions();

        var transaction = new TransactionReportDto(transactions.get(1));

        var category = new CategoryReportDto(
                new Category("Еда"), new BigDecimal("2900.00"));

        String transactionReport = exporter.export(List.of(transaction));

        check(transactionReport.equals(
                        "Дата | Категория | Сумма | Описание\n"
                                + "2026-09-02 | Еда | 750.00 | Обед в кафе\n"),
                "Отчёт по транзакциям");

        String categoryReport = exporter.export(List.of(category));

        check(categoryReport.equals(
                        "Категория | Сумма расходов\n"
                                + "Еда | 2900.00\n"),
                "Отчёт по категориям");

        String orderReport = exporter.export(List.of(new OrderExample()));

        check(orderReport.equals("Первый | Второй\n1 | 2\n"),
                "Порядок столбцов и пропуск неаннотированных методов");

        check(exporter.export(List.of()).isEmpty(),
                "Пустой список");

        checkError(
                () -> exporter.export(List.of(transaction, category)),
                "Объекты разных классов");

        checkError(
                () -> exporter.export(List.of(new Object())),
                "Отсутствие аннотированных методов");

        checkError(
                () -> exporter.export(List.of(new InvalidExample())),
                "Некорректный аннотированный метод");

        System.out.println("\nПройдено проверок: " + passed);
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError(name);
        }

        passed++;
        System.out.println(name + ": OK");
    }

    private static void checkError(Runnable action, String name) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            check(true, name);
            return;
        }

        throw new AssertionError(name);
    }

    public static class OrderExample {

        @ReportColumn(name = "Второй", order = 2)
        public int getSecond() {
            return 2;
        }

        @ReportColumn(name = "Первый", order = 1)
        public int getFirst() {
            return 1;
        }

        public String getHidden() {
            return "Не выводится";
        }
    }

    public static class InvalidExample {

        @ReportColumn(name = "Ошибка", order = 1)
        public void print() {
            System.out.println("Тест");
        }
    }
}