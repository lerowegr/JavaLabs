package ru.fa.finance.reflect;

import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.TransactionSampleData;

public class ReflectionDemo {
    public static void main(String[] args) throws ReflectiveOperationException {
        Transaction transaction = TransactionSampleData.createTransactions().getFirst();
        var getter = Transaction.class.getMethod("getAmount");
        var amountField = Transaction.class.getDeclaredField("amount");

        System.out.println("Публичный getAmount(): " + getter.invoke(transaction));
        System.out.println("Метаданные поля: " + amountField);
        boolean accessible = amountField.trySetAccessible();
        System.out.println("trySetAccessible(): " + accessible);
        if (accessible) {
            System.out.println("Приватное поле amount: " + amountField.get(transaction));
        }
    }
}
