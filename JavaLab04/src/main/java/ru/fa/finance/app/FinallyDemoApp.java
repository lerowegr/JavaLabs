package ru.fa.finance.app;

import ru.fa.finance.exception.InsufficientFundsException;
import ru.fa.finance.exception.InvalidTransactionException;
import ru.fa.finance.model.Wallet;
import ru.fa.finance.service.WalletService;

import java.math.BigDecimal;

public class FinallyDemoApp {

    public static void main(String[] args) {

        WalletService walletService = new WalletService();

        Wallet mainWallet = new Wallet(
                "Основной",
                new BigDecimal("10000.00")
        );

        Wallet savingsWallet = new Wallet(
                "Накопления",
                new BigDecimal("5000.00")
        );

        walletService.registerWallet(mainWallet);
        walletService.registerWallet(savingsWallet);

        System.out.println("=== Успешная операция ===");

        executeTransfer(
                walletService,
                "Основной",
                "Накопления",
                new BigDecimal("1000.00")
        );

        System.out.println();
        System.out.println("=== Неуспешная операция ===");

        executeTransfer(
                walletService,
                "Основной",
                "Накопления",
                new BigDecimal("50000.00")
        );
    }

    private static void executeTransfer(
            WalletService walletService,
            String source,
            String target,
            BigDecimal amount
    ) {
        try {
            walletService.transfer(
                    source,
                    target,
                    amount
            );

            System.out.println(
                    "Перевод успешно выполнен."
            );

        } catch (InsufficientFundsException e) {

            System.out.println(
                    "Ошибка: " + e.getMessage()
            );

        } catch (InvalidTransactionException e) {

            System.out.println(
                    "Ошибка операции: " + e.getMessage()
            );

        } finally {

            System.out.println(
                    "Блок finally выполнен."
            );
        }
    }
}