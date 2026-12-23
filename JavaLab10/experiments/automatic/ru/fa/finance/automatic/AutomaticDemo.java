package ru.fa.finance.automatic;

import java.math.BigDecimal;
import ru.fa.finance.legacy.MoneyLabel;

public class AutomaticDemo {
    public static void main(String[] args) {
        var module = MoneyLabel.class.getModule();
        System.out.println("Модуль библиотеки: " + module.getName());
        System.out.println("Автоматический: " + module.getDescriptor().isAutomatic());
        System.out.println("Формат суммы: " + MoneyLabel.format(new BigDecimal("1250.50")));
    }
}
