package ru.fa.finance.web.report;

import java.util.List;
import java.util.stream.Collectors;
import ru.fa.finance.model.Transaction;

public class TextReportFormatter implements ReportFormatter {
    @Override
    public String format(List<Transaction> transactions) {
        return transactions.stream()
                .map(transaction -> "%s %s %s".formatted(transaction.getDate(),
                        transaction.getAmount().toPlainString(), transaction.getDescription()))
                .collect(Collectors.joining("\n"));
    }
}
