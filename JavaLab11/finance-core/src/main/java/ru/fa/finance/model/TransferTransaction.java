
package ru.fa.finance.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

public class TransferTransaction extends Transaction
        implements Commissionable {

    private final boolean incoming;

    // Новый конструктор с описанием

    public TransferTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category,
            boolean incoming,
            String description
    ) {
        super(id, date, amount, category, description);
        this.incoming = incoming;
    }

    // Старый конструктор из ЛР №5

    public TransferTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category,
            boolean incoming
    ) {
        this(id, date, amount, category, incoming, "");
    }

    // Совместимость с предыдущими работами

    public TransferTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            boolean incoming
    ) {
        this(
                id,
                date,
                amount,
                new Category("Без категории"),
                incoming,
                ""
        );
    }

    public boolean isIncoming() {
        return incoming;
    }

    @Override
    public BigDecimal balanceImpact() {

        if (incoming) {
            return getAmount();
        }

        return getAmount().negate();
    }

    @Override
    public BigDecimal commission() {

        return getAmount()
                .multiply(new BigDecimal("0.01"))
                .setScale(2, RoundingMode.HALF_UP);
    }
}