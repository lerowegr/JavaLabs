package ru.fa.finance.web.dto;

import java.math.BigDecimal;

public record ReportSummary(int count, BigDecimal expenses, BigDecimal balance) {}
