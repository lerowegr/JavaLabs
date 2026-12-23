package ru.fa.finance.web.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;
import ru.fa.finance.model.Category;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.web.domain.TransactionKind;

public record TransactionRequest(LocalDate date, TransactionKind type, BigDecimal amount,
                                 String category, String description) {
    public Transaction toTransaction() {
        if (type == null || amount == null || category == null || description == null) {
            throw new IllegalArgumentException("Type, amount, category and description are required");
        }
        BigDecimal money;
        try {
            money = amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Amount may have at most two decimal places", exception);
        }
        if (money.precision() > 19 || category.length() > 100 || description.length() > 500) {
            throw new IllegalArgumentException("Amount, category or description exceeds its allowed size");
        }
        return type.create(UUID.randomUUID(), date, money, new Category(category), description);
    }
}
