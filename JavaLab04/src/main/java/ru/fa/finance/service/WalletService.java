
package ru.fa.finance.service;

import ru.fa.finance.exception.InsufficientFundsException;
import ru.fa.finance.exception.InvalidTransactionException;
import ru.fa.finance.model.Wallet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

public class WalletService {

    private final Map<String, Wallet> wallets = new LinkedHashMap<>();

    public void registerWallet(Wallet wallet) {
        if (wallet == null) {
            throw new InvalidTransactionException(
                    "Кошелёк не должен быть null"
            );
        }

        wallets.put(wallet.getName(), wallet);
    }

    public Wallet findWallet(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidTransactionException(
                    "Название кошелька не должно быть пустым"
            );
        }

        Wallet wallet = wallets.get(name);

        if (wallet == null) {
            throw new InvalidTransactionException(
                    "Кошелёк не найден: " + name
            );
        }

        return wallet;
    }

    public void transfer(
            String sourceName,
            String targetName,
            BigDecimal amount
    ) throws InsufficientFundsException {

        transfer(
                sourceName,
                targetName,
                amount,
                LocalDate.now().toString()
        );
    }

    public void transfer(
            String sourceName,
            String targetName,
            BigDecimal amount,
            String dateText
    ) throws InsufficientFundsException {

        if (dateText == null || dateText.isBlank()) {
            throw new InvalidTransactionException(
                    "Дата операции не указана"
            );
        }

        LocalDate date;

        try {
            date = LocalDate.parse(dateText);
        } catch (DateTimeParseException e) {
            throw new InvalidTransactionException(
                    "Некорректная дата операции: " + dateText,
                    e
            );
        }

        if (date.isAfter(LocalDate.now())) {
            throw new InvalidTransactionException(
                    "Дата операции не может быть в будущем"
            );
        }

        if (amount == null) {
            throw new InvalidTransactionException(
                    "Сумма перевода не должна быть null"
            );
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException(
                    "Сумма перевода должна быть больше нуля"
            );
        }

        if (sourceName == null || sourceName.isBlank()) {
            throw new InvalidTransactionException(
                    "Исходный кошелёк не указан"
            );
        }

        if (targetName == null || targetName.isBlank()) {
            throw new InvalidTransactionException(
                    "Целевой кошелёк не указан"
            );
        }

        if (sourceName.equals(targetName)) {
            throw new InvalidTransactionException(
                    "Нельзя выполнить перевод на тот же кошелёк"
            );
        }

        Wallet source = findWallet(sourceName);
        Wallet target = findWallet(targetName);

        if (source.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Недостаточно средств на кошельке "
                            + source.getName()
                            + ". Баланс: "
                            + source.getBalance()
                            + ", требуется: "
                            + amount
            );
        }

        source.withdraw(amount);
        target.deposit(amount);
    }

    public Map<String, Wallet> getWallets() {
        return Map.copyOf(wallets);
    }
}
