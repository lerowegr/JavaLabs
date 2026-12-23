package ru.fa.finance.web.report;

import java.util.List;
import ru.fa.finance.model.Transaction;

public abstract class ReportGenerator {
    public final String generate(List<Transaction> transactions) {
        return createFormatter().format(transactions);
    }

    protected abstract ReportFormatter createFormatter();
}
