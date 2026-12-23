package ru.fa.finance.web.report;

import java.util.List;
import ru.fa.finance.model.Transaction;

public interface ReportFormatter {
    String format(List<Transaction> transactions);
}
