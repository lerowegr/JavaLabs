package ru.fa.finance.web.repository.jpa;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import ru.fa.finance.model.Category;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.web.domain.TransactionKind;

@Entity
@Table(name = "finance_transactions")
public class TransactionEntity {
    @Id
    private UUID id;
    @Column(name = "transaction_date", nullable = false)
    private LocalDate date;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionKind type;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 100)
    private String category;
    @Column(nullable = false, length = 500)
    private String description;

    protected TransactionEntity() {}

    TransactionEntity(Transaction transaction) {
        id = transaction.getId();
        date = transaction.getDate();
        type = TransactionKind.of(transaction);
        amount = transaction.getAmount();
        category = transaction.getCategory().getName();
        description = transaction.getDescription();
    }

    Transaction toDomain() {
        return type.create(id, date, amount, new Category(category), description);
    }
}
