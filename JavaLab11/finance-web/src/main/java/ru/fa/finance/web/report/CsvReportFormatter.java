package ru.fa.finance.web.report;

import java.util.List;
import java.util.stream.Collectors;
import ru.fa.finance.model.Transaction;

public class CsvReportFormatter implements ReportFormatter {
    @Override
    public String format(List<Transaction> transactions) {
        return "date,amount,category,description\n" + transactions.stream()
                .map(transaction -> transaction.getDate() + "," + transaction.getAmount().toPlainString()
                        + "," + quote(transaction.getCategory().getName()) + "," + quote(transaction.getDescription()))
                .collect(Collectors.joining("\n"));
    }

    private String quote(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
