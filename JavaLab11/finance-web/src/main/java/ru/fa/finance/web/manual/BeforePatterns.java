package ru.fa.finance.web.manual;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.web.report.CsvReportFormatter;
import ru.fa.finance.web.report.JsonReportFormatter;
import ru.fa.finance.web.report.TextReportFormatter;

public class BeforePatterns {
    public BigDecimal calculateFee(Transaction transaction, String plan) {
        if ("STANDARD".equals(plan)) {
            return transaction.getAmount().multiply(new BigDecimal("0.01")).setScale(2, RoundingMode.HALF_UP);
        } else if ("STUDENT".equals(plan)) {
            return transaction.getAmount().multiply(new BigDecimal("0.005")).setScale(2, RoundingMode.HALF_UP);
        } else if ("PREMIUM".equals(plan)) {
            return transaction.getAmount().multiply(new BigDecimal("0.0025")).setScale(2, RoundingMode.HALF_UP);
        }
        throw new IllegalArgumentException("Unknown fee plan: " + plan);
    }

    public String export(List<Transaction> transactions, String format) {
        if ("CSV".equals(format)) {
            return new CsvReportFormatter().format(transactions);
        } else if ("JSON".equals(format)) {
            return new JsonReportFormatter().format(transactions);
        } else if ("TEXT".equals(format)) {
            return new TextReportFormatter().format(transactions);
        }
        throw new IllegalArgumentException("Unknown format: " + format);
    }
}
