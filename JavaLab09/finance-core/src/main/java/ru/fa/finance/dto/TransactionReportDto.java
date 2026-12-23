
package ru.fa.finance.dto;

import ru.fa.finance.annotation.ReportColumn;
import ru.fa.finance.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionReportDto {

    private final LocalDate date;
    private final String category;
    private final BigDecimal amount;
    private final String description;

    public TransactionReportDto(Transaction transaction) {
        this.date = transaction.getDate();
        this.category = transaction.getCategory().getName();
        this.amount = transaction.getAmount();
        this.description = transaction.getDescription();
    }

    @ReportColumn(name = "Дата", order = 1)
    public LocalDate getDate() {
        return date;
    }

    @ReportColumn(name = "Категория", order = 2)
    public String getCategory() {
        return category;
    }

    @ReportColumn(name = "Сумма", order = 3)
    public BigDecimal getAmount() {
        return amount;
    }

    @ReportColumn(name = "Описание", order = 4)
    public String getDescription() {
        return description;
    }
}