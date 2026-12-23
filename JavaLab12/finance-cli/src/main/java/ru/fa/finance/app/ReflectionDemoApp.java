package ru.fa.finance.app;

import ru.fa.finance.annotation.ReportColumn;
import ru.fa.finance.dto.CategoryReportDto;
import ru.fa.finance.dto.TransactionReportDto;
import ru.fa.finance.model.Category;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.TransactionSampleData;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.List;

public class ReflectionDemoApp {

    public static void main(String[] args) {
        List<Transaction> transactions = TransactionSampleData.createTransactions();

        TransactionReportDto transaction =
                new TransactionReportDto(transactions.get(1));

        CategoryReportDto category =
                new CategoryReportDto(new Category("Еда"), new BigDecimal("2900.00"));

        inspect(transaction);
        inspect(category);
    }

    private static void inspect(Object object) {
        Class<?> clazz = object.getClass();

        System.out.println("\nКласс: " + clazz.getName());

        for (Method method : clazz.getDeclaredMethods()) {
            System.out.println("\nМетод: " + method.getName());
            System.out.println("Возвращаемый тип: " + method.getReturnType().getSimpleName());
            System.out.println("Модификаторы: " + Modifier.toString(method.getModifiers()));

            boolean annotated = method.isAnnotationPresent(ReportColumn.class);

            System.out.println("Наличие ReportColumn: " + annotated);

            if (annotated) {
                ReportColumn column = method.getAnnotation(ReportColumn.class);

                System.out.println("Название столбца: " + column.name());
                System.out.println("Порядок столбца: " + column.order());
            }
        }
    }
}