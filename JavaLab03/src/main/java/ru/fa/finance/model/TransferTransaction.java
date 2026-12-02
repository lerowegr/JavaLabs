package ru.fa.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class TransferTransaction
        extends Transaction
        implements Commissionable {

    private static final BigDecimal COMMISSION_RATE =
            new BigDecimal("0.01");

    private final boolean incoming;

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
        return incoming
                ? getAmount()
                : getAmount().negate();
    }

    @Override
    public BigDecimal commission() {
        return getAmount().multiply(COMMISSION_RATE);
    }
}