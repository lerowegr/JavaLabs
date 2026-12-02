package ru.fa.finance.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

public class TransferTransaction
        extends Transaction
        implements Commissionable {

    private final boolean incoming;

    public TransferTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            Category category,
            boolean incoming
    ) {
        super(id, date, amount, category);
        this.incoming = incoming;
    }

    public TransferTransaction(
            UUID id,
            LocalDate date,
            BigDecimal amount,
            boolean incoming
    ) {
        super(id, date, amount);
        this.incoming = incoming;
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