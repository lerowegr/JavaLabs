package ru.fa.finance.web.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import ru.fa.finance.model.*;

public enum TransactionKind {
    INCOME, EXPENSE, TRANSFER_IN, TRANSFER_OUT, CASHBACK;

    public Transaction create(UUID id, LocalDate date, BigDecimal amount, Category category, String description) {
        return switch (this) {
            case INCOME -> new IncomeTransaction(id, date, amount, category, description);
            case EXPENSE -> new ExpenseTransaction(id, date, amount, category, description);
            case CASHBACK -> new CashbackTransaction(id, date, amount, category, description);
            case TRANSFER_IN -> new TransferTransaction(id, date, amount, category, true, description);
            case TRANSFER_OUT -> new TransferTransaction(id, date, amount, category, false, description);
        };
    }

    public static TransactionKind of(Transaction transaction) {
        return switch (transaction) {
            case IncomeTransaction ignored -> INCOME;
            case ExpenseTransaction ignored -> EXPENSE;
            case CashbackTransaction ignored -> CASHBACK;
            case TransferTransaction transfer -> transfer.isIncoming() ? TRANSFER_IN : TRANSFER_OUT;
            default -> throw new IllegalArgumentException("Unsupported transaction type");
        };
    }
}
