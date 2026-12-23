package ru.fa.finance.internal;

import java.math.BigDecimal;

public final class InternalCalculator {
    public BigDecimal roundMoney(BigDecimal amount) {
        return amount.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
