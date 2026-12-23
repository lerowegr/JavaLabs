package ru.fa.finance.app;

import ru.fa.finance.dto.TransactionReportDto;
import ru.fa.finance.dto.CategoryReportDto;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.model.Category;
import ru.fa.finance.service.AnnotationReportExporter;
import ru.fa.finance.service.TransactionSampleData;
import ru.fa.finance.service.StreamTransactionAnalytics;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReportExporterDemoApp {

    public static void main(String[] args) {
        List<Transaction> transactions = TransactionSampleData.createTransactions();

        List<TransactionReportDto> transactionData = new ArrayList<>();

        for (Transaction transaction : transactions) {
            transactionData.add(new TransactionReportDto(transaction));
        }

        StreamTransactionAnalytics analytics = new StreamTransactionAnalytics();

        Map<Category, BigDecimal> totals = analytics.totals(transactions);

        List<CategoryReportDto> categoryData = new ArrayList<>();

        for (Map.Entry<Category, BigDecimal> entry : totals.entrySet()) {
            categoryData.add(new CategoryReportDto(
                    entry.getKey(), entry.getValue()));
        }

        AnnotationReportExporter exporter = new AnnotationReportExporter();

        System.out.println("Отчёт по транзакциям:");
        System.out.print(exporter.export(transactionData));

        System.out.println("\nОтчёт по расходам:");
        System.out.print(exporter.export(categoryData));
    }
}