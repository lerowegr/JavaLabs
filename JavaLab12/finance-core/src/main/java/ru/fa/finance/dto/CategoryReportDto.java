
package ru.fa.finance.dto;

import ru.fa.finance.annotation.ReportColumn;
import ru.fa.finance.model.Category;

import java.math.BigDecimal;

public class CategoryReportDto {

    private final String category;
    private final BigDecimal total;

    public CategoryReportDto(Category category, BigDecimal total) {
        this.category = category.getName();
        this.total = total;
    }

    @ReportColumn(name = "Категория", order = 1)
    public String getCategory() {
        return category;
    }

    @ReportColumn(name = "Сумма расходов", order = 2)
    public BigDecimal getTotal() {
        return total;
    }
}