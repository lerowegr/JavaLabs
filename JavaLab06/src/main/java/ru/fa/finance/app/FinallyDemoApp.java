package ru.fa.finance.app;

import ru.fa.finance.exception.InsufficientFundsException;
import ru.fa.finance.exception.InvalidTransactionException;
import ru.fa.finance.model.Wallet;
import ru.fa.finance.service.WalletService;

import java.math.BigDecimal;

public class FinallyDemoApp {

    public static void main(String[] args) {

        WalletService service = new WalletService();

        service.registerWallet(
                new Wallet(
                        "Основной",
                        new BigDecimal("10000.00")
                )
        );

        service.registerWallet(
                new Wallet(
                        "Накопления",
                        new BigDecimal("5000.00")
                )
        );

        System.out.println("=== Успешный перевод ===");

        executeTransfer(
                service,
                new BigDecimal("1000.00")
        );

        System.out.println();
        System.out.println("=== Неуспешный перевод ===");

        executeTransfer(
                service,
                new BigDecimal("50000.00")
        );
    }

    private static void executeTransfer(
            WalletService service,
            BigDecimal amount
    ) {
        try {
            service.transfer(
                    "Основной",
                    "Накопления",
                    amount
            );

            System.out.println("Перевод выполнен.");

        } catch (InsufficientFundsException e) {
            System.out.println("Ошибка: " + e.getMessage());

        } catch (InvalidTransactionException e) {
            System.out.println("Ошибка: " + e.getMessage());

        } finally {
            System.out.println("Блок finally выполнен.");
        }
    }
}