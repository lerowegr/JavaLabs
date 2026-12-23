package ru.fa.finance.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.web.domain.TransactionKind;

public record TransactionResponse(UUID id, LocalDate date, TransactionKind type, BigDecimal amount,
                                  String category, String description) {
    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(transaction.getId(), transaction.getDate(),
                TransactionKind.of(transaction), transaction.getAmount(),
                transaction.getCategory().getName(), transaction.getDescription());
    }
}
