package ru.fa.finance.legacy;

import java.math.BigDecimal;

public class MoneyLabel {
    public static String format(BigDecimal amount) {
        return amount.toPlainString() + " RUB";
    }
}
