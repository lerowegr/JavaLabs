package ru.fa.finance.web.report;

import java.math.BigDecimal;

public enum ReportSettings {
    INSTANCE;

    private final BigDecimal largeExpenseThreshold = new BigDecimal("1000.00");

    public BigDecimal largeExpenseThreshold() {
        return largeExpenseThreshold;
    }
}
